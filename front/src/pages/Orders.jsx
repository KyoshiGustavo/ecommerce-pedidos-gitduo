import { useState } from 'react';
import { api, moeda, useLista } from '../services/api';
export function Orders() {
  const { items, error, refresh } = useLista('pedidos');
  const [msg, aviso] = useState('');
  const [ocupado, ocupar] = useState(false);
  async function pagar(event, id) {
    event.preventDefault();
    const tipo = new FormData(event.currentTarget).get('tipo');
    ocupar(true);
    try {
      const pedido = await api('pedidos/' + id + '/pagamentos', 'POST', { tipo });
      aviso('Pagamento registrado para o pedido ' + pedido.numero + '.');
    } catch (e) { aviso(e.message); } finally { refresh(); ocupar(false); }
  }
  return <><h1>Pedidos</h1><p role="status">{error || msg}</p>{items.length === 0 && !error && <p>Nenhum pedido cadastrado.</p>}
    {items.slice().reverse().map(p => <article key={p.id}><h2>Pedido {p.numero}</h2><p>{p.situacao} · {p.data} · Cliente #{p.clienteId}</p>
      <ul>{p.itens.map(i => <li key={i.id}>{i.quantidade} × {i.produto} — {moeda(i.subtotal)}</li>)}</ul>
      <strong>Total {moeda(p.total)}</strong>{p.situacao === 'PAGO' ? <p>Comprovante: {p.comprovante}</p> :
        <form onSubmit={e => pagar(e, p.id)}><label>Forma de pagamento<select name="tipo">
          <option value="PIX">Pix</option><option value="BOLETO">Boleto</option><option value="CARTAO_CREDITO">Cartão de crédito</option><option value="DINHEIRO">Dinheiro</option>
        </select></label><button disabled={ocupado}>Registrar pagamento</button></form>}</article>)}</>;
}
