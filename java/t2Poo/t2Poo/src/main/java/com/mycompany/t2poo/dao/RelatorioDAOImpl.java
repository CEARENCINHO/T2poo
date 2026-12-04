package com.mycompany.t2poo.dao;

import com.mycompany.t2poo.util.ConexaoBD;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class RelatorioDAOImpl implements RelatorioDAO {

    @Override
    public List<Map<String, Object>> lotacaoTurmas() throws SQLException {
        return consultar("SELECT * FROM vw_turmas_lotacao ORDER BY turma");
    }

    @Override
    public List<Map<String, Object>> desempenhoTurmas() throws SQLException {
        return consultar("SELECT * FROM vw_desempenho_turma ORDER BY turma");
    }

    @Override
    public List<Map<String, Object>> boletim(int idAluno) throws SQLException {
        return consultar("SELECT * FROM vw_boletim WHERE id_aluno = ? ORDER BY semestre", idAluno);
    }

    // Executa um SELECT e devolve cada linha como um Map (coluna -> valor)
    private List<Map<String, Object>> consultar(String sql, Object... params) throws SQLException {
        List<Map<String, Object>> linhas = new ArrayList<>();

        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {

            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }

            try (ResultSet rs = ps.executeQuery()) {
                ResultSetMetaData md = rs.getMetaData();
                int colunas = md.getColumnCount();

                while (rs.next()) {
                    Map<String, Object> linha = new LinkedHashMap<>();
                    for (int i = 1; i <= colunas; i++) {
                        linha.put(md.getColumnLabel(i), rs.getObject(i));
                    }
                    linhas.add(linha);
                }
            }
        }
        return linhas;
    }
}