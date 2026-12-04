package com.mycompany.t2poo.service;

import com.mycompany.t2poo.dao.ProfessorDAO;
import com.mycompany.t2poo.dao.ProfessorDAOImpl;
import com.mycompany.t2poo.model.Professor;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class ProfessorService {

    private final ProfessorDAO dao = new ProfessorDAOImpl();

    private NegocioException traduzir(SQLException e) {
        if (e.getErrorCode() == 1062) {
            return new NegocioException("Ja existe um professor com esse CPF ou e-mail.", e);
        }
        if (e.getErrorCode() == 1451) {
            return new NegocioException("O professor possui turmas e nao pode ser excluido.", e);
        }
        if (e.getErrorCode() == 1406) {
            return new NegocioException("Um dos campos excede o tamanho permitido.", e);
        }
        return new NegocioException("Erro no banco de dados: " + e.getMessage(), e);
    }

    private Professor montar(String nome, String cpf, String email, String titulacao,
                             LocalDate dataAdmissao) throws NegocioException {
        if (titulacao == null || titulacao.isBlank()) {
            throw new NegocioException("A titulacao nao pode ser vazia.");
        }
        if (dataAdmissao == null) {
            throw new NegocioException("A data de admissao nao pode ser vazia.");
        }

        Professor professor = new Professor();
        try {
            professor.setNome(nome);
            professor.setCPF(cpf);
            professor.setEmail(email);
            professor.setTitulacao(titulacao.trim());
            professor.setDataAdmissao(dataAdmissao);
        } catch (IllegalArgumentException e) {
            throw new NegocioException(e.getMessage(), e);
        }
        return professor;
    }

    public List<Professor> listar() throws NegocioException {
        try {
            return dao.listarTodos();
        } catch (SQLException e) {
            throw traduzir(e);
        }
    }

    public Professor buscar(int id) throws NegocioException {
        try {
            Professor professor = dao.buscarPorId(id);
            if (professor == null) {
                throw new NegocioException("Professor nao encontrado.");
            }
            return professor;
        } catch (SQLException e) {
            throw traduzir(e);
        }
    }

    public Professor cadastrar(String nome, String cpf, String email, String titulacao,
                               LocalDate dataAdmissao) throws NegocioException {
        Professor professor = montar(nome, cpf, email, titulacao, dataAdmissao);
        try {
            dao.inserir(professor);
        } catch (SQLException e) {
            throw traduzir(e);
        }
        return professor;
    }

    public Professor atualizar(int id, String nome, String cpf, String email, String titulacao,
                               LocalDate dataAdmissao) throws NegocioException {
        buscar(id);

        Professor professor = montar(nome, cpf, email, titulacao, dataAdmissao);
        professor.setIdProfessor(id);
        try {
            dao.atualizar(professor);
        } catch (SQLException e) {
            throw traduzir(e);
        }
        return professor;
    }

    public void excluir(int id) throws NegocioException {
        buscar(id);
        try {
            dao.excluir(id);
        } catch (SQLException e) {
            throw traduzir(e);
        }
    }
}