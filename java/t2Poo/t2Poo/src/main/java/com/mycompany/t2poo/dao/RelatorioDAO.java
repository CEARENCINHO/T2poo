package com.mycompany.t2poo.dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public interface RelatorioDAO {

    List<Map<String, Object>> lotacaoTurmas() throws SQLException;

    List<Map<String, Object>> desempenhoTurmas() throws SQLException;

    List<Map<String, Object>> boletim(int idAluno) throws SQLException;
}