import { Cadastro } from '../components/Cadastro';
const campos = [
  { nome: 'nome', rotulo: 'Nome completo', obrigatorio: true },
  { nome: 'documento', rotulo: 'Documento', obrigatorio: true },
  { nome: 'email', rotulo: 'E-mail', tipo: 'email', obrigatorio: true },
  { nome: 'telefone', rotulo: 'Telefone' }, { nome: 'endereco', rotulo: 'Endereço' }
];
export function CustomerManagement() { return <Cadastro recurso="clientes" titulo="Clientes" campos={campos} />; }
