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

## Arquitetura em camadas

```
Navegador (HTML + JS)  →  Controller  →  Service  →  Repository  →  PostgreSQL
                              ↕ DTO / Mapper            ↕ Entity
```

| Camada | Pacote | Responsabilidade |
|---|---|---|
| Front-end | `resources/static` | Telas em HTML, CSS e JavaScript puro, que consomem a API com `fetch` |
| Controller | `controller` | Recebe as requisições HTTP e devolve JSON |
| DTO | `dto` | Objetos de entrada e saída da API (com validação), separados das entidades |
| Mapper | `mapper` | Converte Entity ⇄ DTO |
| Service | `service` | Regras de negócio (empréstimo, devolução, multa) |
| Repository | `repository` | Acesso ao banco com Spring Data JPA |
| Model | `model` | Entidades `@Entity` mapeadas para as tabelas |
| Exception | `exception` | Erros de negócio e tratamento global (`GlobalExceptionHandler`) |

## API REST

| Método | Rota | Descrição |
|---|---|---|
| GET/POST | `/categorias` | Lista / cadastra categorias |
| PUT/DELETE | `/categorias/{id}` | Atualiza / exclui |
| GET | `/livros` | Lista (`?titulo=` busca, `?disponiveis=true` filtra) |
| POST | `/livros` | Cadastra livro |
| GET/PUT/DELETE | `/livros/{id}` | Busca / atualiza / exclui |
| GET/POST | `/pessoas` | Lista / cadastra aluno ou professor |
| GET/PUT/DELETE | `/pessoas/{id}` | Busca / atualiza / exclui |
| GET | `/emprestimos` | Lista (`?abertos=true` só os não devolvidos) |
| POST | `/emprestimos` | Registra empréstimo `{"livroId":1,"pessoaId":1}` |
| POST | `/emprestimos/{id}/devolucao` | Registra devolução e calcula a multa |

Códigos de erro: `400` dados inválidos, `404` não encontrado, `409` valor duplicado ou registro em uso, `422` regra de negócio violada.

## Front-end

Com o app rodando, acesse **http://localhost:8080**. A página tem quatro abas: Empréstimos, Livros, Alunos e professores e Categorias, com cadastro, edição, exclusão, busca, devolução e exibição da multa.
