# Sistema de Biblioteca Escolar

Spring Boot + Spring Data JPA + **PostgreSQL**.
Cadastro de livros, alunos e professores, controle de empréstimos, devoluções e multa por atraso.

## Modelagem do banco de dados

### Diagrama entidade-relacionamento

```mermaid
erDiagram
    CATEGORIA ||--o{ LIVRO : classifica
    LIVRO ||--o{ EMPRESTIMO : "é emprestado em"
    PESSOA ||--o{ EMPRESTIMO : realiza

    CATEGORIA {
        bigint id PK
        varchar nome UK
    }
    LIVRO {
        bigint id PK
        varchar titulo
        varchar autor
        varchar isbn UK
        integer quantidade_total
        integer quantidade_disponivel
        bigint categoria_id FK
    }
    PESSOA {
        bigint id PK
        varchar nome
        varchar email
        varchar matricula UK
        varchar tipo "ALUNO ou PROFESSOR"
    }
    EMPRESTIMO {
        bigint id PK
        bigint livro_id FK
        bigint pessoa_id FK
        date data_emprestimo
        date data_prevista_devolucao
        date data_devolucao "null = não devolvido"
        numeric multa
    }
```

### Relacionamentos (cardinalidade)
| Relação | Tipo | Explicação |
|---|---|---|
| Categoria → Livro | 1:N | uma categoria tem vários livros; cada livro tem uma categoria |
| Livro → Empréstimo | 1:N | um livro pode ser emprestado várias vezes ao longo do tempo |
| Pessoa → Empréstimo | 1:N | uma pessoa pode fazer vários empréstimos |
| Pessoa ↔ Livro | N:N | resolvida pela tabela associativa **emprestimo** (que ainda guarda datas e multa) |

### Dicionário de dados
**categoria**
| Coluna | Tipo | Restrições |
|---|---|---|
| id | BIGINT | PK, identity |
| nome | VARCHAR(60) | NOT NULL, UNIQUE |

**livro**
| Coluna | Tipo | Restrições |
|---|---|---|
| id | BIGINT | PK, identity |
| titulo | VARCHAR(150) | NOT NULL |
| autor | VARCHAR(100) | NOT NULL |
| isbn | VARCHAR(20) | UNIQUE |
| quantidade_total | INTEGER | NOT NULL, >= 1 |
| quantidade_disponivel | INTEGER | NOT NULL, entre 0 e quantidade_total |
| categoria_id | BIGINT | FK → categoria(id) |

**pessoa**
| Coluna | Tipo | Restrições |
|---|---|---|
| id | BIGINT | PK, identity |
| nome | VARCHAR(100) | NOT NULL |
| email | VARCHAR(120) | |
| matricula | VARCHAR(30) | NOT NULL, UNIQUE |
| tipo | VARCHAR(20) | NOT NULL, CHECK ('ALUNO','PROFESSOR') |

**emprestimo**
| Coluna | Tipo | Restrições |
|---|---|---|
| id | BIGINT | PK, identity |
| livro_id | BIGINT | NOT NULL, FK → livro(id) |
| pessoa_id | BIGINT | NOT NULL, FK → pessoa(id) |
| data_emprestimo | DATE | NOT NULL |
| data_prevista_devolucao | DATE | NOT NULL, >= data_emprestimo |
| data_devolucao | DATE | NULL enquanto não devolvido |
| multa | NUMERIC(10,2) | NOT NULL, DEFAULT 0, >= 0 |

### Decisões de modelagem
- **Aluno e professor na mesma tabela** (`pessoa`), diferenciados por `tipo`. Os dois têm os mesmos dados; só muda o prazo do empréstimo.
- **Empréstimo é a tabela associativa** entre pessoa e livro, pois a relação N:N precisa guardar dados próprios (datas e multa).
- **`data_devolucao` nula** indica empréstimo em aberto, em vez de uma coluna de status que poderia ficar inconsistente.
- **`NUMERIC(10,2)` para a multa**: valores em dinheiro não usam float/double por causa de erros de arredondamento.
- **`quantidade_disponivel`** é guardada no livro para consultar a disponibilidade sem contar empréstimos; o `CHECK` impede valores impossíveis.
- **Índices** nas chaves estrangeiras e um índice parcial para empréstimos em aberto.

### Regras de negócio (EmprestimoService)
- Prazo: aluno 7 dias, professor 14 dias.
- Multa: R$ 1,00 por dia de atraso.
- Máximo de 3 empréstimos simultâneos.
- Quem tem livro atrasado não pega outro.
- Sem exemplar disponível, não há empréstimo.

## Como rodar com PostgreSQL

**Opção A: Docker**
```
docker compose up -d
./gradlew bootRun
```

**Opção B: PostgreSQL instalado no computador**
```
sudo -u postgres psql -c "CREATE USER biblioteca WITH PASSWORD 'biblioteca123';"
sudo -u postgres psql -c "CREATE DATABASE biblioteca OWNER biblioteca;"
psql -h localhost -U biblioteca -d biblioteca -f docs/schema.sql
./gradlew bootRun
```

Dados de exemplo: `docs/dados-exemplo.sql`. Consultas para demonstração: `docs/consultas.sql`.
