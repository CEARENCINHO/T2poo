/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.t2poo.service;

import com.mycompany.t2poo.dao.AlunoDAO;
import com.mycompany.t2poo.dao.AlunoDAOImpl;
import com.mycompany.t2poo.model.Aluno;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 *
 * @author johnm
 */

public class AlunoService {

    private final AlunoDAO dao = new AlunoDAOImpl();

    // Converte erros tecnicos do MySQL em mensagens para o usuario
    private NegocioException traduzir(SQLException e) {
        if (e.getErrorCode() == 1062) {
            return new NegocioException("Ja existe um aluno com esse RA, CPF ou e-mail.", e);
        }
        if (e.getErrorCode() == 1452) {
            return new NegocioException("O curso informado nao existe.", e);
        }
        if (e.getErrorCode() == 1451) {
            return new NegocioException("O aluno possui matriculas e nao pode ser excluido. "
                    + "Altere o status dele para Trancado.", e);
        }
        return new NegocioException("Erro no banco de dados: " + e.getMessage(), e);
    }

    public List<Aluno> listar() throws NegocioException {
        try {
            return dao.listarTodos();
        } catch (SQLException e) {
            throw traduzir(e);
        }
    }

    public Aluno buscar(int id) throws NegocioException {
        try {
            Aluno aluno = dao.buscarPorId(id);
            if (aluno == null) {
                throw new NegocioException("Aluno nao encontrado.");
            }
            return aluno;
        } catch (SQLException e) {
            throw traduzir(e);
        }
    }

    public Aluno cadastrar(String ra, String nome, String cpf, String email,
                           LocalDate dataNascimento, int idCurso) throws NegocioException {

        if (ra == null || ra.isBlank()) {
            throw new NegocioException("O RA nao pode ser vazio.");
        }
        if (dataNascimento == null) {
            throw new NegocioException("A data de nascimento nao pode ser vazia.");
        }

        // Erros do model (CPF, e-mail e nome invalidos)
        Aluno aluno = new Aluno();
        try {
            aluno.setRa(ra.trim());
            aluno.setNome(nome);
            aluno.setCPF(cpf);
            aluno.setEmail(email);
            aluno.setDataNascimento(dataNascimento);
            aluno.setIdCurso(idCurso);
        } catch (IllegalArgumentException e) {
            throw new NegocioException(e.getMessage(), e);
        }

        // Erros do banco (duplicado, curso inexistente)
        try {
            dao.inserir(aluno);
        } catch (SQLException e) {
            throw traduzir(e);
        }
        return aluno;
    }

    public void alterarStatus(int id, String novoStatus) throws NegocioException {
        Aluno aluno = buscar(id);

        try {
            aluno.setStatus(novoStatus);
        } catch (IllegalArgumentException e) {
            throw new NegocioException(e.getMessage(), e);
        }

        try {
            dao.atualizar(aluno);
        } catch (SQLException e) {
            throw traduzir(e);
        }
    }

    public void excluir(int id) throws NegocioException {
        buscar(id);

        try {
            dao.excluir(id);
        } catch (SQLException e) {
            throw traduzir(e);
        }
    }
    
    
    
    public Aluno atualizar(int id, String ra, String nome, String cpf, String email,LocalDate dataNascimento, int idCurso) throws NegocioException {

        if (ra == null || ra.isBlank()) {
            throw new NegocioException("O RA nao pode ser vazio.");
        }
        if (dataNascimento == null) {
            throw new NegocioException("A data de nascimento nao pode ser vazia.");
        }

        Aluno aluno = buscar(id); // mantem o status atual

        try {
            aluno.setRa(ra.trim());
            aluno.setNome(nome);
            aluno.setCPF(cpf);
            aluno.setEmail(email);
            aluno.setDataNascimento(dataNascimento);
            aluno.setIdCurso(idCurso);
        } catch (IllegalArgumentException e) {
            throw new NegocioException(e.getMessage(), e);
        }

        try {
            dao.atualizar(aluno);
        } catch (SQLException e) {
            throw traduzir(e);
        }
        return aluno;
    }
}
