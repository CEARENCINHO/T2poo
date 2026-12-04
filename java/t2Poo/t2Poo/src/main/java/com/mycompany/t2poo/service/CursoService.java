package com.mycompany.t2poo.service;

import com.mycompany.t2poo.dao.CursoDAO;
import com.mycompany.t2poo.dao.CursoDAOImpl;
import com.mycompany.t2poo.model.Curso;
import java.sql.SQLException;
import java.util.List;

public class CursoService {

    private final CursoDAO dao = new CursoDAOImpl();

    private NegocioException traduzir(SQLException e) {
        if (e.getErrorCode() == 1451) {
            return new NegocioException("O curso possui alunos ou disciplinas e nao pode ser excluido.", e);
        }
        if (e.getErrorCode() == 3819) {
            return new NegocioException("Turno invalido. Use Matutino, Vespertino ou Noturno.", e);
        }
        return new NegocioException("Erro no banco de dados: " + e.getMessage(), e);
    }

    // Monta o Curso a partir dos dados digitados (os set validam)
    private Curso montar(String nome, int cargaHorariaTotal, String turno) throws NegocioException {
        Curso curso = new Curso();
        try {
            curso.setNome(nome);
            curso.setCargaHorariaTotal(cargaHorariaTotal);
            curso.setTurno(turno);
        } catch (IllegalArgumentException e) {
            throw new NegocioException(e.getMessage(), e);
        }
        return curso;
    }

    public List<Curso> listar() throws NegocioException {
        try {
            return dao.listarTodos();
        } catch (SQLException e) {
            throw traduzir(e);
        }
    }

    public Curso buscar(int id) throws NegocioException {
        try {
            Curso curso = dao.buscarPorId(id);
            if (curso == null) {
                throw new NegocioException("Curso nao encontrado.");
            }
            return curso;
        } catch (SQLException e) {
            throw traduzir(e);
        }
    }

    public Curso cadastrar(String nome, int cargaHorariaTotal, String turno) throws NegocioException {
        Curso curso = montar(nome, cargaHorariaTotal, turno);
        try {
            dao.inserir(curso);
        } catch (SQLException e) {
            throw traduzir(e);
        }
        return curso;
    }

    public Curso atualizar(int id, String nome, int cargaHorariaTotal, String turno)
            throws NegocioException {
        buscar(id); // "Curso nao encontrado." se nao existir

        Curso curso = montar(nome, cargaHorariaTotal, turno);
        curso.setIdCurso(id);
        try {
            dao.atualizar(curso);
        } catch (SQLException e) {
            throw traduzir(e);
        }
        return curso;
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