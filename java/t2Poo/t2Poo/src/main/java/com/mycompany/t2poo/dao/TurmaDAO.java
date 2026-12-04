package com.mycompany.t2poo.dao;

import com.mycompany.t2poo.model.Turma;
import java.sql.SQLException;
import java.util.List;

public interface TurmaDAO extends GenericDAO<Turma> {

    List<Turma> listarPorSemestre(String semestre) throws SQLException;
}