-- Consultas úteis para demonstrar o banco

-- 1) Livros disponíveis para empréstimo
SELECT titulo, autor, quantidade_disponivel
FROM livro
WHERE quantidade_disponivel > 0
ORDER BY titulo;

-- 2) Empréstimos em aberto, com quem está com o livro
SELECT p.nome, l.titulo, e.data_prevista_devolucao
FROM emprestimo e
JOIN pessoa p ON p.id = e.pessoa_id
JOIN livro  l ON l.id = e.livro_id
WHERE e.data_devolucao IS NULL;

-- 3) Empréstimos em atraso e multa estimada (R$ 1,00 por dia)
SELECT p.nome, l.titulo,
       CURRENT_DATE - e.data_prevista_devolucao        AS dias_atraso,
       (CURRENT_DATE - e.data_prevista_devolucao) * 1.00 AS multa_estimada
FROM emprestimo e
JOIN pessoa p ON p.id = e.pessoa_id
JOIN livro  l ON l.id = e.livro_id
WHERE e.data_devolucao IS NULL
  AND e.data_prevista_devolucao < CURRENT_DATE;

-- 4) Livros mais emprestados
SELECT l.titulo, COUNT(*) AS total_emprestimos
FROM emprestimo e
JOIN livro l ON l.id = e.livro_id
GROUP BY l.titulo
ORDER BY total_emprestimos DESC;

-- 5) Total de multas cobradas por pessoa
SELECT p.nome, SUM(e.multa) AS total_multas
FROM emprestimo e
JOIN pessoa p ON p.id = e.pessoa_id
GROUP BY p.nome
HAVING SUM(e.multa) > 0;
