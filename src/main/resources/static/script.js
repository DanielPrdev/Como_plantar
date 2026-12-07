/* ==========================================================
   script.js — utilitários compartilhados do O Que Planta
   Uso: <script src="script.js"></script>  → objeto global App
   ========================================================== */
const App = (() => {
  // MOCK = true usa dados de exemplo; troque para false quando o back-end existir.
  const CFG = { API: '/api', MOCK: false };

  const $  = (s, r = document) => r.querySelector(s);
  const $$ = (s, r = document) => [...r.querySelectorAll(s)];
  const esc = s => String(s ?? '').replace(/[&<>"']/g, c => ({ '&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;' }[c]));
  const fotoConfiavel = url => {
    try {
      const foto = new URL(url);
      return foto.protocol === 'https:' && ['upload.wikimedia.org', 'inaturalist-open-data.s3.amazonaws.com'].includes(foto.hostname);
    } catch { return false; }
  };
  const fmtDate = d => new Date(d + 'T00:00:00').toLocaleDateString('pt-BR');

  const store = {
    get(k) { try { return JSON.parse(localStorage.getItem(k)); } catch { return null; } },
    set(k, v) { try { localStorage.setItem(k, JSON.stringify(v)); } catch {} },
    del(k) { try { localStorage.removeItem(k); } catch {} }
  };

  // Chamada ao back-end: App.api('/plantas'), App.api('/plantios', {method:'POST', body:{...}})
  async function api(path, { method = 'GET', body } = {}) {
    const token = store.get('oqp_token');
    const r = await fetch(CFG.API + path, {
      method,
      credentials: 'same-origin',
      headers: { 'Content-Type': 'application/json', ...(token ? { Authorization: 'Bearer ' + token } : {}) },
      body: body ? JSON.stringify(body) : undefined
    });
    const data = await r.json().catch(() => ({}));
    if (!r.ok) throw new Error(data.message || 'Erro ' + r.status);
    return data;
  }

  const auth = {
    user: () => store.get('oqp_user'),
    login(user, token) { store.set('oqp_user', user); if (token) store.set('oqp_token', token); },
    logout() { store.del('oqp_user'); store.del('oqp_token'); location.href = '/index.html'; },
    // Chame no topo de páginas protegidas. Em modo MOCK cria um usuário de demonstração
    // (dá para abrir o dashboard direto); com MOCK=false volta a exigir login.
    require() {
      if (auth.user()) return;
      if (CFG.MOCK) auth.login({ id: 1, nome: 'Visitante', email: 'visitante@exemplo.com', localizacao: 'Águas Lindas de Goiás, GO' }, 'mock');
      else location.href = 'index.html';
    }
  };

  function toast(msg, type = 'ok') {
    let box = $('.toasts');
    if (!box) { box = document.createElement('div'); box.className = 'toasts'; box.setAttribute('role', 'status'); document.body.append(box); }
    const t = document.createElement('div');
    t.className = 'toast ' + (type === 'error' ? 'error' : '');
    t.textContent = msg;
    box.append(t);
    setTimeout(() => t.remove(), type === 'error' ? 8000 : 3500);
  }

  // Modais: <div class="modal" id="x">…</div> → App.modal.open('x')
  const modal = {
    open(id) { $('#' + id).classList.add('open'); },
    close(id) { $('#' + id).classList.remove('open'); }
  };
  document.addEventListener('click', e => {
    if (e.target.classList?.contains('modal') && !e.target.hasAttribute('data-required')) e.target.classList.remove('open');
    const c = e.target.closest?.('[data-close]');
    if (c && !c.closest('.modal')?.hasAttribute('data-required')) c.closest('.modal').classList.remove('open');
  });
  document.addEventListener('keydown', e => {
    if (e.key === 'Escape') $$('.modal.open:not([data-required])').forEach(m => m.classList.remove('open'));
  });

  // Geolocalização para preencher latitude/longitude do usuário
  const geo = () => new Promise((res, rej) =>
    navigator.geolocation ? navigator.geolocation.getCurrentPosition(p => res(p.coords), rej, { timeout: 8000 }) : rej(new Error('Sem suporte')));

  // Busca com sugestões: o usuário digita, mas só pode escolher um item da lista.
  // App.autocomplete(input, { items: () => [...], label: i => '...', match: i => '...', onSelect, onClear })
  function autocomplete(input, { items, label, match = label, onSelect, onClear }) {
    const box = document.createElement('ul');
    box.className = 'suggest'; box.hidden = true; box.setAttribute('role', 'listbox');
    input.parentElement.style.position = 'relative'; input.parentElement.append(box);
    input.setAttribute('role', 'combobox'); input.setAttribute('autocomplete', 'off');
    const norm = s => String(s ?? '').normalize('NFD').replace(/[\u0300-\u036f]/g, '').toLowerCase();
    let shown = [], active = -1, chosen = null;
    const close = () => { box.hidden = true; active = -1; };
    const render = () => {
      const q = norm(input.value);
      shown = items().filter(i => !q || norm(match(i)).includes(q)).slice(0, 8);
      box.innerHTML = shown.length
        ? shown.map((i, n) => `<li role="option" data-n="${n}" class="${n === active ? 'on' : ''}">${esc(label(i))}</li>`).join('')
        : '<li class="none">Nenhuma planta encontrada</li>';
      box.hidden = false;
    };
    const pick = i => { chosen = i; input.value = label(i); close(); onSelect?.(i); };
    input.addEventListener('focus', render);
    input.addEventListener('input', () => { if (chosen) { chosen = null; onClear?.(); } active = -1; render(); });
    input.addEventListener('keydown', e => {
      if (e.key === 'ArrowDown' || e.key === 'ArrowUp') {
        e.preventDefault(); if (box.hidden) render(); if (!shown.length) return;
        active = (active + (e.key === 'ArrowDown' ? 1 : -1) + shown.length) % shown.length; render();
      } else if (e.key === 'Enter') {
        e.preventDefault(); const t = shown[active] ?? (shown.length === 1 ? shown[0] : null); if (t && !box.hidden) pick(t);
      } else if (e.key === 'Escape') close();
    });
    box.addEventListener('mousedown', e => { const li = e.target.closest('li[data-n]'); if (li) { e.preventDefault(); pick(shown[+li.dataset.n]); } });
    input.addEventListener('blur', () => { close(); if (!chosen) input.value = ''; });   // texto solto não vale
  }

  return { autocomplete, CFG, $, $$, esc, fotoConfiavel, fmtDate, store, api, auth, toast, modal, geo };
})();

/* ---------- Fotos das plantas: o navegador busca a foto da espécie certa ----------
   O servidor pode estar sem acesso à internet; o navegador do usuário normalmente tem.
   Ordem: iNaturalist (nome científico exato) → Wikipédia pt → Wikipédia en. Guarda em localStorage. */
(() => {
  const CHAVE = 'fotoPlanta4:';
  const norm = s => (s || '').toLowerCase().replace(/×/g, 'x').replace(/\s+/g, ' ').trim();
  const semFotoNaSessao = new Set(), emVoo = new Map(), fila = [];
  const fotosPimentas = new Map();
  let ativas = 0;
  const isPimenta = nome => /^(pimenta|pimentão)\b/i.test(String(nome || ''));
  const chaveDaFoto = pic => (isPimenta(pic.dataset.nome) || pic.dataset.dup) && pic.dataset.nome
    ? pic.dataset.sci + '|' + pic.dataset.nome
    : pic.dataset.sci;
  const urlDaFoto = url => String(url || '').split('?')[0]
    .replace(/\/thumb\/(.+?)\/\d+px-[^/]+$/, '/$1')
    .replace(/\/(square|small|medium|large|original)\.(jpe?g|png)$/i, '.$2');
  const observer = 'IntersectionObserver' in window
    ? new IntersectionObserver(entries => entries.forEach(entry => {
      if (!entry.isIntersecting) return;
      observer.unobserve(entry.target);
      const pic = entry.target;
      foto(pic).then(url => url && mostrar(pic, url));
    }), { rootMargin: '300px' })
    : null;
  const reservarFotoPimenta = (url, pic) => {
    const chave = urlDaFoto(url), atual = fotosPimentas.get(chave);
    if (atual && atual !== pic && atual.isConnected) return false;
    fotosPimentas.set(chave, pic);
    return true;
  };
  const liberarFotoPimenta = (url, pic) => {
    const chave = urlDaFoto(url);
    if (fotosPimentas.get(chave) === pic) fotosPimentas.delete(chave);
  };
  const andar = () => {
    while (ativas < 3 && fila.length) {
      const t = fila.shift(); ativas++;
      t.fn().then(t.ok, t.err).finally(() => { ativas--; andar(); });
    }
  };
  const limitar = fn => new Promise((ok, err) => { fila.push({ fn, ok, err }); andar(); });
  const getJson = async url => {
    const c = new AbortController(), t = setTimeout(() => c.abort(), 10000);
    try { const r = await fetch(url, { signal: c.signal }); if (!r.ok) throw new Error('HTTP ' + r.status); return await r.json(); }
    finally { clearTimeout(t); }
  };
  const candidatos = sci => {
    const t = String(sci || '').replace(/×/g, 'x').trim().split(/\s+/);
    if (!t[0]) return [];
    if (t.length >= 3 && t[1] === 'x') return [t[0] + ' x ' + t[2]];
    if (t.length >= 2 && !/^spp?\.?$/.test(t[1])) return t.length > 2 ? [t.join(' '), t[0] + ' ' + t[1]] : [t[0] + ' ' + t[1]];
    return [t[0]];
  };
  async function inat(sci) {
    for (const c of candidatos(sci)) {
      const d = await getJson('https://api.inaturalist.org/v1/taxa?per_page=10&is_active=true&q=' + encodeURIComponent(c.replace(' x ', ' × ')));
      const r = (d.results || []).find(x => norm(x.name) === norm(c) && x.default_photo);
      const u = r && (r.default_photo.medium_url || r.default_photo.url);
      if (u) return u;
    }
    return null;
  }
  async function wiki(nome, idioma) {
    const d = await getJson('https://' + idioma + '.wikipedia.org/api/rest_v1/page/summary/' + encodeURIComponent(nome.trim().replace(/ /g, '_')));
    const pagina = String(d.title || '').normalize('NFD').replace(/[\u0300-\u036f]/g, '').replace(/[^\p{L}\p{N}]/gu, '').toLowerCase();
    const esperado = String(nome || '').normalize('NFD').replace(/[\u0300-\u036f]/g, '').replace(/[^\p{L}\p{N}]/gu, '').toLowerCase();
    if (!pagina || pagina !== esperado) return null;
    const src = d.type === 'standard' && d.thumbnail && d.thumbnail.source;
    if (!src || !src.startsWith('https://upload.wikimedia.org/')) return null;
    const w = d.originalimage ? d.originalimage.width : 0;
    return (!w || w >= 640) ? src.replace(/\/\d+px-/, '/640px-') : src;
  }
  async function buscar(sci, nome, pic) {
    const fontes = [];
    if (isPimenta(nome)) fontes.push(() => wiki(nome, 'pt'), () => wiki(nome, 'en'));
    fontes.push(() => inat(sci), () => wiki(sci, 'pt'), () => wiki(sci, 'en'));
    for (const f of fontes) {
      try {
        const u = await f();
        if (u && (!isPimenta(nome) || reservarFotoPimenta(u, pic))) return u;
      } catch (e) { /* tenta a próxima fonte */ }
    }
    return null;
  }
  function foto(pic) {
    const sci = pic.dataset.sci, chave = chaveDaFoto(pic);
    if (!sci) return Promise.resolve(null);
    try {
      const c = localStorage.getItem(CHAVE + chave);
      if (c && App.fotoConfiavel(c) && (!isPimenta(pic.dataset.nome) || reservarFotoPimenta(c, pic))) return Promise.resolve(c);
      if (c) localStorage.removeItem(CHAVE + chave);
    } catch (e) { /* sem storage */ }
    if (semFotoNaSessao.has(chave)) return Promise.resolve(null);
    if (!emVoo.has(chave)) {
      emVoo.set(chave, limitar(() => buscar(sci, pic.dataset.nome, pic)).then(u => {
        if (u) { try { localStorage.setItem(CHAVE + chave, u); } catch (e) { /* ok */ } } else semFotoNaSessao.add(chave);
        emVoo.delete(chave);
        return u;
      }));
    }
    return emVoo.get(chave);
  }
  function mostrar(pic, url) {
    if (isPimenta(pic.dataset.nome) && !reservarFotoPimenta(url, pic)) return;
    if (!App.fotoConfiavel(url)) return;
    const img = new Image();
    img.alt = pic.dataset.nome || '';
    img.referrerPolicy = 'no-referrer';
    img.loading = 'lazy';
    img.decoding = 'async';
    img.onload = () => { pic.textContent = ''; pic.append(img); };
    img.onerror = () => {
      try { localStorage.removeItem(CHAVE + chaveDaFoto(pic)); } catch (e) { /* ok */ }
      if (isPimenta(pic.dataset.nome)) liberarFotoPimenta(url, pic);
    };
    img.src = url;
  }
  function hidratar() {
    document.querySelectorAll('.pic[data-sci]:not([data-foto])').forEach(pic => {
      const img = pic.querySelector('img');
      if (img && App.fotoConfiavel(img.currentSrc || img.src)) {
        if (!isPimenta(pic.dataset.nome) || reservarFotoPimenta(img.src, pic)) {
          pic.dataset.foto = '1';
          return;
        }
      }
      if (img) {
        img.remove();
        pic.textContent = '🌱';
      }
      pic.dataset.foto = '1';
      if (observer) observer.observe(pic);
      else foto(pic).then(u => u && mostrar(pic, u));
    });
  }
  App.fotoFalhou = img => {
    const pic = img.parentNode;
    if (!pic) return;
    const src = img.currentSrc || img.src;
    if (isPimenta(pic.dataset.nome)) liberarFotoPimenta(src, pic);
    const chave = chaveDaFoto(pic);
    try { localStorage.removeItem(CHAVE + chave); } catch (e) { /* sem storage */ }
    pic.textContent = '🌱'; pic.dataset.foto = '1';
    foto(pic).then(u => u && mostrar(pic, u));
  };
  const iniciar = () => { hidratar(); new MutationObserver(hidratar).observe(document.body, { childList: true, subtree: true }); };
  if (document.body) iniciar(); else document.addEventListener('DOMContentLoaded', iniciar);
})();
