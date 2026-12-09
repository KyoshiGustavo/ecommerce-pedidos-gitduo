import { useEffect, useState } from 'react';

export async function api(path, method = 'GET', body) {
  const response = await fetch('/api/' + path, {
    method,
    headers: body ? { 'Content-Type': 'application/json' } : {},
    body: body ? JSON.stringify(body) : undefined
  });
  if (response.status === 204) return;
  const data = await response.json().catch(() => null);
  if (!response.ok || data === null) {
    const fields = data?.campos?.map(f => f.campo + ': ' + f.mensagem).join(', ');
    throw new Error(fields || data?.mensagem || 'A API não respondeu. Confira se a aplicação está rodando.');
  }
  return data;
}

export function useLista(path) {
  const [items, setItems] = useState([]);
  const [error, setError] = useState('');
  const [version, setVersion] = useState(0);
  useEffect(() => {
    let active = true;
    api(path).then(data => {
      if (active) { setItems(data); setError(''); }
    }).catch(e => { if (active) setError(e.message); });
    return () => { active = false; };
  }, [path, version]);
  return { items, error, refresh: () => setVersion(v => v + 1) };
}
export const moeda = value => Number(value).toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' });
