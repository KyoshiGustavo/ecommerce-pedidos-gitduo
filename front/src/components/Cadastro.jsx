import { useState } from 'react';
import { api, useLista } from '../services/api';

export function Cadastro({ recurso, titulo, campos }) {
  const { items, error, refresh } = useLista(recurso);
  const [editando, editar] = useState(null);
  const [msg, aviso] = useState('');
  const [ocupado, ocupar] = useState(false);

  async function salvar(event) {
    event.preventDefault();
    const form = event.currentTarget;
    const body = Object.fromEntries(new FormData(form));
    campos.filter(c => c.tipo === 'number').forEach(c => { body[c.nome] = Number(body[c.nome]); });
    ocupar(true);
    try {
      await api(editando ? recurso + '/' + editando.id : recurso, editando ? 'PUT' : 'POST', body);
      form.reset(); editar(null); refresh(); aviso('Cadastro salvo.');
    } catch (e) { aviso(e.message); } finally { ocupar(false); }
  }
  async function excluir(id) {
    if (!window.confirm('Confirmar exclusão do cadastro?')) return;
    ocupar(true);
    try { await api(recurso + '/' + id, 'DELETE'); editar(null); refresh(); aviso('Cadastro removido.'); }
    catch (e) { aviso(e.message); } finally { ocupar(false); }
  }
  return <><h1>{titulo}</h1><form key={editando?.id || 'novo'} onSubmit={salvar}>
    {campos.map(c => <label key={c.nome}>{c.rotulo}<input name={c.nome} type={c.tipo || 'text'} required={c.obrigatorio}
      min={c.min} step={c.step} defaultValue={editando?.[c.nome] ?? ''} /></label>)}
    <button disabled={ocupado}>{editando ? 'Salvar alterações' : 'Cadastrar'}</button>
    {editando && <button type="button" onClick={() => editar(null)}>Cancelar</button>}</form>
    <p role="status">{error || msg}</p><div className="cards">{items.map(item => <article key={item.id}>
      <h2>{item.nome}</h2>{campos.slice(1).map(c => <p key={c.nome}>{c.rotulo}: {item[c.nome] || (item[c.nome] === 0 ? 0 : '—')}</p>)}
      <button disabled={ocupado} onClick={() => editar(item)}>Editar</button>
      <button disabled={ocupado} onClick={() => excluir(item.id)}>Excluir</button>
    </article>)}</div></>;
}
