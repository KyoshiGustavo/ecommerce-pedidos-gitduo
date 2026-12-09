import { useState } from 'react';
import { Link } from 'react-router-dom';
import { useCart } from '../contexts/CartContext';
import { useLista, moeda } from '../services/api';

export function Catalog() {
  const { items, error } = useLista('produtos');
  const { addToCart } = useCart();
  const [busca, setBusca] = useState('');
  const [mensagem, setMensagem] = useState('');
  const produtos = items.filter(p => p.nome.toLowerCase().includes(busca.toLowerCase()));
  return <><h1>Catálogo</h1><input aria-label="Buscar produto" placeholder="Buscar produto por nome" value={busca} onChange={e => setBusca(e.target.value)} />
    <p role="status">{error || mensagem}</p>
    {!error && produtos.length === 0 && <p>Nenhum produto encontrado. <Link to="/produtos">Cadastrar produto</Link></p>}
    <section className="cards">{produtos.map(p => <article key={p.id}><h2>{p.nome}</h2><p>{p.descricao}</p>
      <p>{p.quantidadeEmEstoque} em estoque</p><strong>{moeda(p.preco)}</strong>
      <button disabled={!p.quantidadeEmEstoque} onClick={() => { addToCart(p); setMensagem(p.nome + ' adicionado ao carrinho.'); }}>Adicionar ao carrinho</button>
    </article>)}</section></>;
}
