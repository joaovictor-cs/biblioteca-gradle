package com.biblioteca.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity // Tabela "pessoa" (guarda alunos e professores)
public class Pessoa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "O nome é obrigatório")
    @Column(nullable = false, length = 100)
    private String nome;

    @Email(message = "E-mail inválido")
    @Column(length = 120)
    private String email;

    @NotBlank(message = "A matrícula é obrigatória")
    @Column(nullable = false, unique = true, length = 30) // não pode haver duas pessoas com a mesma matrícula
    private String matricula;

    @NotNull(message = "O tipo (ALUNO ou PROFESSOR) é obrigatório")
    @Column(nullable = false, length = 20)
    @Enumerated(EnumType.STRING) // grava o texto "ALUNO"/"PROFESSOR" no banco
    private TipoPessoa tipo;

    public Pessoa() {
    }

    public Pessoa(String nome, String email, String matricula, TipoPessoa tipo) {
        this.nome = nome;
        this.email = email;
        this.matricula = matricula;
        this.tipo = tipo;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getMatricula() { return matricula; }
    public void setMatricula(String matricula) { this.matricula = matricula; }

    public TipoPessoa getTipo() { return tipo; }
    public void setTipo(TipoPessoa tipo) { this.tipo = tipo; }
}
