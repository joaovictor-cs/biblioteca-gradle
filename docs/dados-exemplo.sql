-- Dados de exemplo (rode DEPOIS que as tabelas existirem)

INSERT INTO categoria (nome) VALUES ('Romance'), ('Ciências'), ('História');

INSERT INTO livro (titulo, autor, isbn, quantidade_total, quantidade_disponivel, categoria_id) VALUES
 ('Dom Casmurro',       'Machado de Assis', '9788535911664', 3, 2, 1),
 ('Uma Breve História do Tempo', 'Stephen Hawking', '9788580573541', 2, 2, 2),
 ('Sapiens',            'Yuval Noah Harari', '9788525432186', 2, 1, 3);

INSERT INTO pessoa (nome, email, matricula, tipo) VALUES
 ('Ana Souza',    'ana@escola.com',   '2024001', 'ALUNO'),
 ('Bruno Lima',   'bruno@escola.com', '2024002', 'ALUNO'),
 ('Carla Mendes', 'carla@escola.com', 'P-0001',  'PROFESSOR');

-- Dom Casmurro com a Ana: ATRASADO (prazo venceu há 3 dias)
INSERT INTO emprestimo (livro_id, pessoa_id, data_emprestimo, data_prevista_devolucao)
VALUES (1, 1, CURRENT_DATE - 10, CURRENT_DATE - 3);

-- Sapiens com a Carla: dentro do prazo
INSERT INTO emprestimo (livro_id, pessoa_id, data_emprestimo, data_prevista_devolucao)
VALUES (3, 3, CURRENT_DATE - 2, CURRENT_DATE + 12);

-- Dom Casmurro com o Bruno: devolvido com 2 dias de atraso (multa de R$ 2,00)
INSERT INTO emprestimo (livro_id, pessoa_id, data_emprestimo, data_prevista_devolucao, data_devolucao, multa)
VALUES (1, 2, CURRENT_DATE - 20, CURRENT_DATE - 13, CURRENT_DATE - 11, 2.00);

-- Coerência: Dom Casmurro (3 exemplares, 1 em aberto com a Ana) -> 2 disponíveis
--            Sapiens (2 exemplares, 1 em aberto com a Carla)     -> 1 disponível
