package com.biblioteca.service;

import com.biblioteca.model.Pessoa;
import com.biblioteca.repository.PessoaRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class PessoaService {

    private final PessoaRepository pessoaRepository;

    public PessoaService(PessoaRepository pessoaRepository) {
        this.pessoaRepository = pessoaRepository;
    }

    public Pessoa save(Pessoa pessoa) {
        return pessoaRepository.save(pessoa);
    }

    public List<Pessoa> findAll() {
        return pessoaRepository.findAll();
    }

    public Optional<Pessoa> findById(Long id) {
        return pessoaRepository.findById(id);
    }

    public Optional<Pessoa> findByMatricula(String matricula) {
        return pessoaRepository.findByMatricula(matricula);
    }

    public boolean existsById(Long id) {
        return pessoaRepository.existsById(id);
    }

    public void deleteById(Long id) {
        pessoaRepository.deleteById(id);
    }
}
