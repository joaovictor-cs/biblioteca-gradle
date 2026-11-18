// Front-end da Biblioteca Escolar (HTML + JavaScript puro).
// Conversa com a API REST do Spring Boot usando fetch().

const $ = (seletor) => document.querySelector(seletor);

// ---------- utilitários ----------

// Escapa texto vindo do banco antes de colocar no HTML (evita injeção de código)
function esc(valor) {
  return String(valor ?? '').replace(/[&<>"']/g, (c) => (
    { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]
  ));
}

function dinheiro(valor) {
  return Number(valor || 0).toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' });
}

function data(d) {
  if (!d) return '—';
  if (Array.isArray(d)) d = `${d[0]}-${String(d[1]).padStart(2, '0')}-${String(d[2]).padStart(2, '0')}`;
  const [ano, mes, dia] = d.split('-');
  return `${dia}/${mes}/${ano}`;
}

const STATUS = { EM_ANDAMENTO: 'Em andamento', ATRASADO: 'Atrasado', DEVOLVIDO: 'Devolvido' };
const TIPOS = { ALUNO: 'Aluno', PROFESSOR: 'Professor' };

let temporizador;
function mostrarMensagem(texto, erro = false) {
  const caixa = $('#mensagem');
  caixa.textContent = texto;
  caixa.className = 'mensagem ' + (erro ? 'erro' : 'ok');
  caixa.hidden = false;
  clearTimeout(temporizador);
  temporizador = setTimeout(() => { caixa.hidden = true; }, 5000);
}

// Chama a API. Se vier erro, lança uma exceção com a mensagem do servidor.
async function api(url, opcoes = {}) {
  const resposta = await fetch(url, { headers: { 'Content-Type': 'application/json' }, ...opcoes });
  if (resposta.status === 204) return null;

  let corpo = null;
  try { corpo = await resposta.json(); } catch (e) { /* resposta sem corpo */ }

  if (!resposta.ok) {
    const mensagem = corpo ? (corpo.erro || Object.values(corpo).join(' | ')) : `Erro ${resposta.status}`;
    throw new Error(mensagem);
  }
  return corpo;
}

// Executa uma ação e mostra o erro (se houver) na tela
async function executar(acao, sucesso) {
  try {
    await acao();
    if (sucesso) mostrarMensagem(sucesso);
  } catch (e) {
    mostrarMensagem(e.message, true);
  }
}

function linhaVazia(colunas, texto) {
  return `<tr><td class="vazio" colspan="${colunas}">${texto}</td></tr>`;
}

// ---------- abas ----------

document.querySelectorAll('.tab').forEach((botao) => {
  botao.addEventListener('click', () => abrirAba(botao.dataset.tab));
});

function abrirAba(nome) {
  document.querySelectorAll('.tab').forEach((b) => b.classList.toggle('active', b.dataset.tab === nome));
  document.querySelectorAll('.painel').forEach((p) => { p.hidden = p.id !== 'tab-' + nome; });
  carregarAba(nome);
}

function carregarAba(nome) {
  if (nome === 'emprestimos') return carregarEmprestimos();
  if (nome === 'livros') return carregarLivros();
  if (nome === 'pessoas') return carregarPessoas();
  if (nome === 'categorias') return carregarCategorias();
}

// ---------- CATEGORIAS ----------

async function carregarCategorias() {
  await executar(async () => {
    const categorias = await api('/categorias');
    $('#lista-categorias').innerHTML = categorias.length
      ? categorias.map((c) => `
          <tr>
            <td>${c.id}</td><td>${esc(c.nome)}</td>
            <td><button class="acao perigo" data-acao="excluir-categoria" data-id="${c.id}">Excluir</button></td>
          </tr>`).join('')
      : linhaVazia(3, 'Nenhuma categoria cadastrada.');
  });
}

$('#form-categoria').addEventListener('submit', (e) => {
  e.preventDefault();
  executar(async () => {
    await api('/categorias', { method: 'POST', body: JSON.stringify({ nome: $('#categoria-nome').value.trim() }) });
    e.target.reset();
    await carregarCategorias();
  }, 'Categoria cadastrada!');
});

$('#lista-categorias').addEventListener('click', (e) => {
  const botao = e.target.closest('button[data-acao="excluir-categoria"]');
  if (!botao || !confirm('Excluir esta categoria?')) return;
  executar(async () => {
    await api(`/categorias/${botao.dataset.id}`, { method: 'DELETE' });
    await carregarCategorias();
  }, 'Categoria excluída.');
});

// ---------- LIVROS ----------

let livrosEmTela = [];

async function carregarSelectCategorias() {
  const categorias = await api('/categorias');
  $('#livro-categoria').innerHTML =
    '<option value="">Sem categoria</option>' +
    categorias.map((c) => `<option value="${c.id}">${esc(c.nome)}</option>`).join('');
}

async function carregarLivros() {
  await executar(async () => {
    await carregarSelectCategorias();
    const titulo = $('#busca-livro').value.trim();
    livrosEmTela = await api(titulo ? `/livros?titulo=${encodeURIComponent(titulo)}` : '/livros');
    $('#lista-livros').innerHTML = livrosEmTela.length
      ? livrosEmTela.map((l) => `
          <tr>
            <td>${l.id}</td>
            <td>${esc(l.titulo)}</td>
            <td>${esc(l.autor)}</td>
            <td>${esc(l.isbn || '—')}</td>
            <td>${esc(l.categoriaNome || '—')}</td>
            <td>${l.quantidadeDisponivel} / ${l.quantidadeTotal}</td>
            <td>
              <button class="acao" data-acao="editar-livro" data-id="${l.id}">Editar</button>
              <button class="acao perigo" data-acao="excluir-livro" data-id="${l.id}">Excluir</button>
            </td>
          </tr>`).join('')
      : linhaVazia(7, 'Nenhum livro encontrado.');
  });
}

function limparFormLivro() {
  $('#form-livro').reset();
  $('#livro-id').value = '';
  $('#titulo-form-livro').textContent = 'Cadastrar livro';
  $('#btn-livro').textContent = 'Cadastrar';
  $('#cancelar-livro').hidden = true;
}

$('#form-livro').addEventListener('submit', (e) => {
  e.preventDefault();
  const id = $('#livro-id').value;
  const livro = {
    titulo: $('#livro-titulo').value.trim(),
    autor: $('#livro-autor').value.trim(),
    isbn: $('#livro-isbn').value.trim(),
    quantidadeTotal: Number($('#livro-qtde').value),
    categoriaId: $('#livro-categoria').value ? Number($('#livro-categoria').value) : null,
  };
  executar(async () => {
    await api(id ? `/livros/${id}` : '/livros', { method: id ? 'PUT' : 'POST', body: JSON.stringify(livro) });
    limparFormLivro();
    await carregarLivros();
  }, id ? 'Livro atualizado!' : 'Livro cadastrado!');
});

$('#cancelar-livro').addEventListener('click', limparFormLivro);
$('#busca-livro').addEventListener('input', () => carregarLivros());

$('#lista-livros').addEventListener('click', (e) => {
  const botao = e.target.closest('button[data-acao]');
  if (!botao) return;
  const id = Number(botao.dataset.id);

  if (botao.dataset.acao === 'editar-livro') {
    const l = livrosEmTela.find((x) => x.id === id);
    $('#livro-id').value = l.id;
    $('#livro-titulo').value = l.titulo;
    $('#livro-autor').value = l.autor;
    $('#livro-isbn').value = l.isbn || '';
    $('#livro-qtde').value = l.quantidadeTotal;
    $('#livro-categoria').value = l.categoriaId ?? '';
    $('#titulo-form-livro').textContent = 'Editar livro';
    $('#btn-livro').textContent = 'Salvar alterações';
    $('#cancelar-livro').hidden = false;
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }

  if (botao.dataset.acao === 'excluir-livro' && confirm('Excluir este livro?')) {
    executar(async () => {
      await api(`/livros/${id}`, { method: 'DELETE' });
      await carregarLivros();
    }, 'Livro excluído.');
  }
});

// ---------- PESSOAS ----------

let pessoasEmTela = [];

async function carregarPessoas() {
  await executar(async () => {
    pessoasEmTela = await api('/pessoas');
    $('#lista-pessoas').innerHTML = pessoasEmTela.length
      ? pessoasEmTela.map((p) => `
          <tr>
            <td>${p.id}</td>
            <td>${esc(p.nome)}</td>
            <td>${esc(p.email || '—')}</td>
            <td>${esc(p.matricula)}</td>
            <td><span class="badge ${esc(p.tipo)}">${TIPOS[p.tipo] || esc(p.tipo)}</span></td>
            <td>
              <button class="acao" data-acao="editar-pessoa" data-id="${p.id}">Editar</button>
              <button class="acao perigo" data-acao="excluir-pessoa" data-id="${p.id}">Excluir</button>
            </td>
          </tr>`).join('')
      : linhaVazia(6, 'Nenhuma pessoa cadastrada.');
  });
}

function limparFormPessoa() {
  $('#form-pessoa').reset();
  $('#pessoa-id').value = '';
  $('#titulo-form-pessoa').textContent = 'Cadastrar aluno ou professor';
  $('#btn-pessoa').textContent = 'Cadastrar';
  $('#cancelar-pessoa').hidden = true;
}

$('#form-pessoa').addEventListener('submit', (e) => {
  e.preventDefault();
  const id = $('#pessoa-id').value;
  const pessoa = {
    nome: $('#pessoa-nome').value.trim(),
    email: $('#pessoa-email').value.trim(),
    matricula: $('#pessoa-matricula').value.trim(),
    tipo: $('#pessoa-tipo').value,
  };
  executar(async () => {
    await api(id ? `/pessoas/${id}` : '/pessoas', { method: id ? 'PUT' : 'POST', body: JSON.stringify(pessoa) });
    limparFormPessoa();
    await carregarPessoas();
  }, id ? 'Cadastro atualizado!' : 'Pessoa cadastrada!');
});

$('#cancelar-pessoa').addEventListener('click', limparFormPessoa);

$('#lista-pessoas').addEventListener('click', (e) => {
  const botao = e.target.closest('button[data-acao]');
  if (!botao) return;
  const id = Number(botao.dataset.id);

  if (botao.dataset.acao === 'editar-pessoa') {
    const p = pessoasEmTela.find((x) => x.id === id);
    $('#pessoa-id').value = p.id;
    $('#pessoa-nome').value = p.nome;
    $('#pessoa-email').value = p.email || '';
    $('#pessoa-matricula').value = p.matricula;
    $('#pessoa-tipo').value = p.tipo;
    $('#titulo-form-pessoa').textContent = 'Editar cadastro';
    $('#btn-pessoa').textContent = 'Salvar alterações';
    $('#cancelar-pessoa').hidden = false;
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }

  if (botao.dataset.acao === 'excluir-pessoa' && confirm('Excluir esta pessoa?')) {
    executar(async () => {
      await api(`/pessoas/${id}`, { method: 'DELETE' });
      await carregarPessoas();
    }, 'Pessoa excluída.');
  }
});

// ---------- EMPRÉSTIMOS ----------

async function carregarEmprestimos() {
  await executar(async () => {
    // selects do formulário: só livros disponíveis e todas as pessoas
    const [livros, pessoas] = await Promise.all([api('/livros?disponiveis=true'), api('/pessoas')]);
    $('#emp-livro').innerHTML = livros.length
      ? livros.map((l) => `<option value="${l.id}">${esc(l.titulo)} (${l.quantidadeDisponivel} disp.)</option>`).join('')
      : '<option value="">Nenhum livro disponível</option>';
    $('#emp-pessoa').innerHTML = pessoas.length
      ? pessoas.map((p) => `<option value="${p.id}">${esc(p.nome)} (${TIPOS[p.tipo] || esc(p.tipo)})</option>`).join('')
      : '<option value="">Nenhuma pessoa cadastrada</option>';

    const apenasAbertos = $('#emp-abertos').checked;
    const emprestimos = (await api(apenasAbertos ? '/emprestimos?abertos=true' : '/emprestimos'))
      .sort((a, b) => b.id - a.id); // mais recentes primeiro

    $('#lista-emprestimos').innerHTML = emprestimos.length
      ? emprestimos.map((e) => `
          <tr>
            <td>${e.id}</td>
            <td>${esc(e.livroTitulo)}</td>
            <td>${esc(e.pessoaNome)}</td>
            <td>${data(e.dataEmprestimo)}</td>
            <td>${data(e.dataPrevistaDevolucao)}</td>
            <td>${data(e.dataDevolucao)}</td>
            <td>${e.dataDevolucao ? dinheiro(e.multa) : '—'}</td>
            <td><span class="badge ${esc(e.status)}">${STATUS[e.status] || esc(e.status)}</span></td>
            <td>${e.dataDevolucao
              ? ''
              : `<button class="acao principal" data-acao="devolver" data-id="${e.id}">Devolver</button>`}</td>
          </tr>`).join('')
      : linhaVazia(9, 'Nenhum empréstimo encontrado.');
  });
}

$('#form-emprestimo').addEventListener('submit', (e) => {
  e.preventDefault();
  const livroId = Number($('#emp-livro').value);
  const pessoaId = Number($('#emp-pessoa').value);
  if (!livroId || !pessoaId) {
    mostrarMensagem('Escolha um livro e uma pessoa.', true);
    return;
  }
  executar(async () => {
    await api('/emprestimos', { method: 'POST', body: JSON.stringify({ livroId, pessoaId }) });
    await carregarEmprestimos();
  }, 'Empréstimo registrado!');
});

$('#emp-abertos').addEventListener('change', carregarEmprestimos);

$('#lista-emprestimos').addEventListener('click', (e) => {
  const botao = e.target.closest('button[data-acao="devolver"]');
  if (!botao) return;
  executar(async () => {
    const e2 = await api(`/emprestimos/${botao.dataset.id}/devolucao`, { method: 'POST' });
    await carregarEmprestimos();
    const multa = Number(e2.multa);
    mostrarMensagem(multa > 0
      ? `Livro devolvido com atraso. Multa: ${dinheiro(multa)}`
      : 'Livro devolvido no prazo. Sem multa!');
  });
});

// ---------- início ----------
abrirAba('emprestimos');
