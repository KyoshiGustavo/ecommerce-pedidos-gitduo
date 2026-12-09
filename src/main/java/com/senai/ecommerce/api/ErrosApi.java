package com.senai.ecommerce.api;

import com.senai.ecommerce.excecao.EstoqueInsuficienteException;
import com.senai.ecommerce.excecao.PagamentoRecusadoException;
import com.senai.ecommerce.excecao.RecursoNaoEncontradoException;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.transaction.CannotCreateTransactionException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.List;

@RestControllerAdvice
public class ErrosApi {
    private static final Logger LOG = LoggerFactory.getLogger(ErrosApi.class);

    public record CampoInvalido(String campo, String mensagem) {}
    public record Erro(int status, String mensagem, String caminho, List<CampoInvalido> campos) {}

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<Erro> validarCorpo(MethodArgumentNotValidException erro, HttpServletRequest req) {
        var campos = erro.getBindingResult().getFieldErrors().stream()
            .map(campo -> new CampoInvalido(campo.getField(), campo.getDefaultMessage())).toList();
        return responder(HttpStatus.BAD_REQUEST, "Revise os campos enviados.", req, campos);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, HandlerMethodValidationException.class,
        MethodArgumentTypeMismatchException.class})
    ResponseEntity<Erro> formatoInvalido(HttpServletRequest req) {
        return responder(HttpStatus.BAD_REQUEST, "Confira o identificador e o formato dos dados enviados.", req, List.of());
    }

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    ResponseEntity<Erro> naoEncontrado(RecursoNaoEncontradoException erro, HttpServletRequest req) {
        return responder(HttpStatus.NOT_FOUND, erro.getMessage(), req, List.of());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    ResponseEntity<Erro> entradaInvalida(IllegalArgumentException erro, HttpServletRequest req) {
        return responder(HttpStatus.BAD_REQUEST, erro.getMessage(), req, List.of());
    }

    @ExceptionHandler({IllegalStateException.class, EstoqueInsuficienteException.class, PagamentoRecusadoException.class})
    ResponseEntity<Erro> conflito(Exception erro, HttpServletRequest req) {
        return responder(HttpStatus.CONFLICT, erro.getMessage(), req, List.of());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<Erro> integridade(HttpServletRequest req) {
        return responder(HttpStatus.CONFLICT, "Já existe um registro com esses dados ou há um vínculo que impede a alteração.",
            req, List.of());
    }

    @ExceptionHandler(PessimisticLockingFailureException.class)
    ResponseEntity<Erro> concorrencia(HttpServletRequest req) {
        return responder(HttpStatus.CONFLICT, "O registro está em uso. Tente a operação novamente.", req, List.of());
    }

    @ExceptionHandler({DataAccessResourceFailureException.class, CannotCreateTransactionException.class})
    ResponseEntity<Erro> bancoIndisponivel(Exception erro, HttpServletRequest req) {
        LOG.error("Falha de acesso ao banco", erro);
        return responder(HttpStatus.SERVICE_UNAVAILABLE, "Banco temporariamente indisponível.", req, List.of());
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<Erro> inesperado(Exception erro, HttpServletRequest req) {
        if (erro instanceof ErrorResponse resposta && resposta.getStatusCode().is4xxClientError()) {
            int codigo = resposta.getStatusCode().value();
            return ResponseEntity.status(codigo).headers(resposta.getHeaders())
                .body(new Erro(codigo, "Confira o caminho, o método e os dados da requisição.",
                    req.getRequestURI(), List.of()));
        }
        LOG.error("Falha inesperada ao atender a requisição", erro);
        return responder(HttpStatus.INTERNAL_SERVER_ERROR, "Não foi possível concluir a operação.", req, List.of());
    }

    private ResponseEntity<Erro> responder(HttpStatus status, String mensagem, HttpServletRequest req,
                                           List<CampoInvalido> campos) {
        return ResponseEntity.status(status).body(new Erro(status.value(), mensagem, req.getRequestURI(), campos));
    }
}
