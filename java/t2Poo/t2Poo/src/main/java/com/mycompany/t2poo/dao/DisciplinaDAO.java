package com.mycompany.t2poo.dao;

import com.mycompany.t2poo.model.Disciplina;
import java.sql.SQLException;
import java.util.List;

public interface DisciplinaDAO extends GenericDAO<Disciplina> {

    List<Integer> listarPreRequisitos(int idDisciplina) throws SQLException;

    void adicionarPreRequisito(int idDisciplina, int idRequisito) throws SQLException;

    void removerPreRequisito(int idDisciplina, int idRequisito) throws SQLException;
}