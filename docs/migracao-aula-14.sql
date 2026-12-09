-- Executar uma vez sobre as tabelas criadas na aula 13, após fazer backup.
-- Selecionar o banco ecommerce no cliente MySQL antes de executar.
ALTER TABLE produto
    ADD COLUMN codigo VARCHAR(36),
    ADD COLUMN descricao VARCHAR(255);
ALTER TABLE cliente
    ADD COLUMN telefone VARCHAR(40),
    ADD COLUMN endereco VARCHAR(255);
ALTER TABLE pedido
    ADD COLUMN data DATE;
