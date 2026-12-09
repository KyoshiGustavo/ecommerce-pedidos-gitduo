import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useCart } from '../contexts/CartContext';
import { api, moeda, useLista } from '../services/api';

export function Cart() {
  const { cart, updateQuantity, totalValue, clearCart } = useCart();
  const { items: clientes, error } = useLista('clientes');
  const [msg, aviso] = useState('');
  const [ocupado, ocupar] = useState(false);
  const navegar = useNavigate();
  async function criar(event) {
    event.preventDefault();
    const dados = new FormData(event.currentTarget);
    ocupar(true);
    try {
      await api('pedidos', 'POST', { numero: Number(dados.get('numero')), clienteId: Number(dados.get('cliente')),
        itens: cart.map(item => ({ produtoId: item.id, quantidade: item.quantidade })) });
      clearCart(); navegar('/pedidos');
    } catch (e) { aviso(e.message); } finally { ocupar(false); }
  }
  return <><h1>Carrinho</h1>{cart.length === 0 ? <p>Seu carrinho está vazio. <Link to="/">Ver catálogo</Link></p> : <>
    {cart.map(item => <article key={item.id}><h2>{item.nome}</h2><p>{moeda(item.preco)} × {item.quantidade}</p>
      <button disabled={ocupado} onClick={() => updateQuantity(item.id, -1)}>− 1</button>
      <button disabled={ocupado} onClick={() => updateQuantity(item.id, 1)}>+ 1</button></article>)}
    <p>Subtotal estimado <strong>{moeda(totalValue)}</strong></p>
    <form onSubmit={criar}><label>Número do pedido<input type="number" name="numero" min="1" max="2147483647" required /></label>
      <label>Cliente<select name="cliente" defaultValue="" required><option value="" disabled>Selecione</option>
      {clientes.map(c => <option key={c.id} value={c.id}>{c.nome} — {c.documento}</option>)}</select></label>
      <button disabled={ocupado || !clientes.length}>Criar pedido</button></form>
    {clientes.length === 0 && <Link to="/clientes">Cadastrar cliente</Link>}</>}
    <p role="status">{error || msg}</p></>;
}
