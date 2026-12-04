package com.mycompany.t2poo.service;

import com.mycompany.t2poo.dao.DisciplinaDAO;
import com.mycompany.t2poo.dao.DisciplinaDAOImpl;
import com.mycompany.t2poo.model.Disciplina;
import java.sql.SQLException;
import java.util.List;

public class DisciplinaService {

    private final DisciplinaDAO dao = new DisciplinaDAOImpl();

    private NegocioException traduzir(SQLException e) {
        if (e.getErrorCode() == 1062) {
            return new NegocioException("Esse pre-requisito ja esta cadastrado.", e);
        }
        if (e.getErrorCode() == 1452) {
            return new NegocioException("O curso ou a disciplina informados nao existem.", e);
        }
        if (e.getErrorCode() == 1451) {
            return new NegocioException(
                    "A disciplina possui turmas ou pre-requisitos ligados e nao pode ser excluida.", e);
        }
        return new NegocioException("Erro no banco de dados: " + e.getMessage(), e);
    }

    private Disciplina montar(int idCurso, String nome, int cargaHoraria, int periodo)
            throws NegocioException {
        Disciplina disciplina = new Disciplina();
        try {
            disciplina.setIdCurso(idCurso);
            disciplina.setNome(nome);
            disciplina.setCargaHoraria(cargaHoraria);
            disciplina.setPeriodo(periodo);
        } catch (IllegalArgumentException e) {
            throw new NegocioException(e.getMessage(), e);
        }
        return disciplina;
    }

    public List<Disciplina> listar() throws NegocioException {
        try {
            List<Disciplina> disciplinas = dao.listarTodos();
            for (Disciplina d : disciplinas) {
                d.setPreRequisitos(dao.listarPreRequisitos(d.getIdDisciplina()));
            }
            return disciplinas;
        } catch (SQLException e) {
            throw traduzir(e);
        }
    }

    public Disciplina buscar(int id) throws NegocioException {
        try {
            Disciplina disciplina = dao.buscarPorId(id);
            if (disciplina == null) {
                throw new NegocioException("Disciplina nao encontrada.");
            }
            disciplina.setPreRequisitos(dao.listarPreRequisitos(id));
            return disciplina;
        } catch (SQLException e) {
            throw traduzir(e);
        }
    }

    public Disciplina cadastrar(int idCurso, String nome, int cargaHoraria, int periodo)
            throws NegocioException {
        Disciplina disciplina = montar(idCurso, nome, cargaHoraria, periodo);
        try {
            dao.inserir(disciplina);
        } catch (SQLException e) {
            throw traduzir(e);
        }
        return disciplina;
    }

    public Disciplina atualizar(int id, int idCurso, String nome, int cargaHoraria, int periodo)
            throws NegocioException {
        buscar(id);

        Disciplina disciplina = montar(idCurso, nome, cargaHoraria, periodo);
        disciplina.setIdDisciplina(id);
        try {
            dao.atualizar(disciplina);
        } catch (SQLException e) {
            throw traduzir(e);
        }
        return buscar(id);
    }

    public void excluir(int id) throws NegocioException {
        buscar(id);
        try {
            dao.excluir(id);
        } catch (SQLException e) {
            throw traduzir(e);
        }
    }

    public Disciplina adicionarPreRequisito(int id, int idRequisito) throws NegocioException {
        Disciplina disciplina = buscar(id);
        Disciplina requisito = buscar(idRequisito);

        if (id == idRequisito) {
            throw new NegocioException("Uma disciplina nao pode ser pre-requisito dela mesma.");
        }
        // Ciclo direto: o requisito ja exige esta disciplina
        if (requisito.getPreRequisitos().contains(disciplina.getIdDisciplina())) {
            throw new NegocioException("Pre-requisito circular: a outra disciplina ja exige esta.");
        }

        try {
            dao.adicionarPreRequisito(id, idRequisito);
        } catch (SQLException e) {
            throw traduzir(e);
        }
        return buscar(id);
    }

    public Disciplina removerPreRequisito(int id, int idRequisito) throws NegocioException {
        Disciplina disciplina = buscar(id);

        if (!disciplina.getPreRequisitos().contains(idRequisito)) {
            throw new NegocioException("Esse pre-requisito nao esta cadastrado nesta disciplina.");
        }

        try {
            dao.removerPreRequisito(id, idRequisito);
        } catch (SQLException e) {
            throw traduzir(e);
        }
        return buscar(id);
    }
}