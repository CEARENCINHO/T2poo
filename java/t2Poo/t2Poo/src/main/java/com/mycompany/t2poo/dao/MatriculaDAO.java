package com.mycompany.t2poo.dao;

import com.mycompany.t2poo.model.Matricula;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public interface MatriculaDAO extends GenericDAO<Matricula> {

    void lancarExame(int idMatricula, BigDecimal exame) throws SQLException;

    List<Matricula> historico(int idAluno) throws SQLException;
}