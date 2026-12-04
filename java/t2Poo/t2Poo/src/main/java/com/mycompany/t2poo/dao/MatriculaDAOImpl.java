package com.mycompany.t2poo.dao;

import com.mycompany.t2poo.model.Matricula;
import com.mycompany.t2poo.util.ConexaoBD;
import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MatriculaDAOImpl implements MatriculaDAO {

    private static final String COLUNAS =
            "id_matricula, id_aluno, id_turma, data_matricula, n1, n2, exame, faltas, media_final, situacao";

    private Matricula montarMatricula(ResultSet rs) throws SQLException {
        Matricula m = new Matricula();
        m.setIdMatricula(rs.getInt("id_matricula"));
        m.setIdAluno(rs.getInt("id_aluno"));
        m.setIdTurma(rs.getInt("id_turma"));
        m.setDataMatricula(rs.getDate("data_matricula").toLocalDate());
        m.setN1(rs.getBigDecimal("n1"));
        m.setN2(rs.getBigDecimal("n2"));
        m.setExame(rs.getBigDecimal("exame"));
        m.setFaltas(rs.getInt("faltas"));
        m.setMediaFinal(rs.getBigDecimal("media_final"));
        m.setSituacao(rs.getString("situacao"));
        return m;
    }

    // Matricular = chamar sp_matricular_aluno
    @Override
    public void inserir(Matricula obj) throws SQLException {
        try (Connection con = ConexaoBD.getConexao()) {

            try (CallableStatement cs = con.prepareCall("{CALL sp_matricular_aluno(?, ?)}")) {
                cs.setInt(1, obj.getIdAluno());
                cs.setInt(2, obj.getIdTurma());
                cs.execute();
            }

            // A procedure nao devolve o id, entao buscamos a matricula recem-criada
            String sql = "SELECT id_matricula, data_matricula FROM matricula "
                       + "WHERE id_aluno = ? AND id_turma = ?";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, obj.getIdAluno());
                ps.setInt(2, obj.getIdTurma());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        obj.setIdMatricula(rs.getInt("id_matricula"));
                        obj.setDataMatricula(rs.getDate("data_matricula").toLocalDate());
                    }
                }
            }
        }
    }

    // Atualizar = lancar notas e faltas (sp_lancar_notas)
    @Override
    public void atualizar(Matricula obj) throws SQLException {
        try (Connection con = ConexaoBD.getConexao();
             CallableStatement cs = con.prepareCall("{CALL sp_lancar_notas(?, ?, ?, ?)}")) {

            cs.setInt(1, obj.getIdMatricula());
            cs.setBigDecimal(2, obj.getN1());
            cs.setBigDecimal(3, obj.getN2());
            cs.setInt(4, obj.getFaltas());
            cs.execute();
        }
    }

    @Override
    public void excluir(int id) throws SQLException {
        String sql = "DELETE FROM matricula WHERE id_matricula = ?";

        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public Matricula buscarPorId(int id) throws SQLException {
        String sql = "SELECT " + COLUNAS + " FROM matricula WHERE id_matricula = ?";

        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return montarMatricula(rs);
                }
            }
        }
        return null;
    }

    @Override
    public List<Matricula> listarTodos() throws SQLException {
        String sql = "SELECT " + COLUNAS + " FROM matricula ORDER BY id_matricula";
        List<Matricula> matriculas = new ArrayList<>();

        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                matriculas.add(montarMatricula(rs));
            }
        }
        return matriculas;
    }

    // Lancar exame = sp_lancar_exame
    @Override
    public void lancarExame(int idMatricula, BigDecimal exame) throws SQLException {
        try (Connection con = ConexaoBD.getConexao();
             CallableStatement cs = con.prepareCall("{CALL sp_lancar_exame(?, ?)}")) {

            cs.setInt(1, idMatricula);
            cs.setBigDecimal(2, exame);
            cs.execute();
        }
    }

    // Historico = sp_historico_aluno (a procedure devolve linhas, como um SELECT)
    @Override
    public List<Matricula> historico(int idAluno) throws SQLException {
        List<Matricula> historico = new ArrayList<>();

        try (Connection con = ConexaoBD.getConexao();
             CallableStatement cs = con.prepareCall("{CALL sp_historico_aluno(?)}")) {

            cs.setInt(1, idAluno);

            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    Matricula m = new Matricula();
                    m.setIdAluno(rs.getInt("id_aluno"));
                    m.setDisciplina(rs.getString("disciplina"));
                    m.setSemestre(rs.getString("semestre"));
                    m.setN1(rs.getBigDecimal("n1"));
                    m.setN2(rs.getBigDecimal("n2"));
                    m.setExame(rs.getBigDecimal("exame"));
                    m.setMediaFinal(rs.getBigDecimal("media_final"));
                    m.setFaltas(rs.getInt("faltas"));
                    m.setSituacao(rs.getString("situacao"));
                    historico.add(m);
                }
            }
        }
        return historico;
    }
}