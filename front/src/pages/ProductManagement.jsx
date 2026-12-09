import { Cadastro } from '../components/Cadastro';
const campos = [
  { nome: 'nome', rotulo: 'Nome do produto', obrigatorio: true },
  { nome: 'descricao', rotulo: 'Descrição' },
  { nome: 'preco', rotulo: 'Preço (R$)', tipo: 'number', min: 0.01, step: 0.01, obrigatorio: true },
  { nome: 'quantidadeEmEstoque', rotulo: 'Quantidade em estoque', tipo: 'number', min: 0, step: 1, obrigatorio: true }
];
export function ProductManagement() { return <Cadastro recurso="produtos" titulo="Produtos" campos={campos} />; }
