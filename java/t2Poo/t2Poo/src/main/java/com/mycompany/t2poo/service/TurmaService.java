package com.mycompany.t2poo.service;

import com.mycompany.t2poo.dao.TurmaDAO;
import com.mycompany.t2poo.dao.TurmaDAOImpl;
import com.mycompany.t2poo.model.Turma;
import java.sql.SQLException;
import java.util.List;

public class TurmaService {

    private final TurmaDAO dao = new TurmaDAOImpl();

    private NegocioException traduzir(SQLException e) {
        if (e.getErrorCode() == 1452) {
            return new NegocioException("A disciplina ou o professor informado nao existe.", e);
        }
        if (e.getErrorCode() == 1451) {
            return new NegocioException("A turma possui matriculas e nao pode ser excluida.", e);
        }
        return new NegocioException("Erro no banco de dados: " + e.getMessage(), e);
    }

    private Turma montar(int idDisciplina, int idProfessor, String semestre, int vagas, int totalAulas)
            throws NegocioException {
        Turma turma = new Turma();
        try {
            turma.setIdDisciplina(idDisciplina);
            turma.setIdProfessor(idProfessor);
            turma.setSemestre(semestre);
            turma.setVagas(vagas);
            turma.setTotalAulas(totalAulas);
        } catch (IllegalArgumentException e) {
            throw new NegocioException(e.getMessage(), e);
        }
        return turma;
    }

    // semestre e opcional: sem ele, lista todas as turmas
    public List<Turma> listar(String semestre) throws NegocioException {
        try {
            if (semestre == null || semestre.isBlank()) {
                return dao.listarTodos();
            }
            return dao.listarPorSemestre(semestre.trim());
        } catch (SQLException e) {
            throw traduzir(e);
        }
    }

    public Turma buscar(int id) throws NegocioException {
        try {
            Turma turma = dao.buscarPorId(id);
            if (turma == null) {
                throw new NegocioException("Turma nao encontrada.");
            }
            return turma;
        } catch (SQLException e) {
            throw traduzir(e);
        }
    }

    public Turma cadastrar(int idDisciplina, int idProfessor, String semestre, int vagas, int totalAulas)
            throws NegocioException {
        Turma turma = montar(idDisciplina, idProfessor, semestre, vagas, totalAulas);
        try {
            dao.inserir(turma);
        } catch (SQLException e) {
            throw traduzir(e);
        }
        return turma;
    }

    public Turma atualizar(int id, int idDisciplina, int idProfessor, String semestre, int vagas,
                           int totalAulas) throws NegocioException {
        buscar(id);

        Turma turma = montar(idDisciplina, idProfessor, semestre, vagas, totalAulas);
        turma.setIdTurma(id);
        try {
            dao.atualizar(turma);
        } catch (SQLException e) {
            throw traduzir(e);
        }
        return turma;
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