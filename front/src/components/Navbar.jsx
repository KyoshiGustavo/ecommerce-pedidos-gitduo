import { NavLink } from 'react-router-dom';
import { useCart } from '../contexts/CartContext';
export function Navbar() {
  const { totalItems } = useCart();
  return <header><nav><b>TechStore</b><NavLink to="/">Catálogo</NavLink><NavLink to="/produtos">Produtos</NavLink>
    <NavLink to="/clientes">Clientes</NavLink><NavLink to="/carrinho">Carrinho ({totalItems})</NavLink><NavLink to="/pedidos">Pedidos</NavLink></nav></header>;
}
