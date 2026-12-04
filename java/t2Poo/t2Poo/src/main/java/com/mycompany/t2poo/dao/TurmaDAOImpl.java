package com.mycompany.t2poo.dao;

import com.mycompany.t2poo.model.Turma;
import com.mycompany.t2poo.util.ConexaoBD;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class TurmaDAOImpl implements TurmaDAO {

    private static final String COLUNAS =
            "id_turma, id_disciplina, id_professor, semestre, vagas, total_aulas";

    private Turma montarTurma(ResultSet rs) throws SQLException {
        Turma t = new Turma();
        t.setIdTurma(rs.getInt("id_turma"));
        t.setIdDisciplina(rs.getInt("id_disciplina"));
        t.setIdProfessor(rs.getInt("id_professor"));
        t.setSemestre(rs.getString("semestre"));
        t.setVagas(rs.getInt("vagas"));
        t.setTotalAulas(rs.getInt("total_aulas"));
        return t;
    }

    @Override
    public void inserir(Turma obj) throws SQLException {
        String sql = "INSERT INTO turma (id_disciplina, id_professor, semestre, vagas, total_aulas) "
                   + "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, obj.getIdDisciplina());
            ps.setInt(2, obj.getIdProfessor());
            ps.setString(3, obj.getSemestre());
            ps.setInt(4, obj.getVagas());
            ps.setInt(5, obj.getTotalAulas());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    obj.setIdTurma(rs.getInt(1));
                }
            }
        }
    }

    @Override
    public void atualizar(Turma obj) throws SQLException {
        String sql = "UPDATE turma SET id_disciplina = ?, id_professor = ?, semestre = ?, "
                   + "vagas = ?, total_aulas = ? WHERE id_turma = ?";

        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, obj.getIdDisciplina());
            ps.setInt(2, obj.getIdProfessor());
            ps.setString(3, obj.getSemestre());
            ps.setInt(4, obj.getVagas());
            ps.setInt(5, obj.getTotalAulas());
            ps.setInt(6, obj.getIdTurma());
            ps.executeUpdate();
        }
    }

    @Override
    public void excluir(int id) throws SQLException {
        String sql = "DELETE FROM turma WHERE id_turma = ?";

        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public Turma buscarPorId(int id) throws SQLException {
        String sql = "SELECT " + COLUNAS + " FROM turma WHERE id_turma = ?";

        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return montarTurma(rs);
                }
            }
        }
        return null;
    }

    @Override
    public List<Turma> listarTodos() throws SQLException {
        String sql = "SELECT " + COLUNAS + " FROM turma ORDER BY id_turma";
        List<Turma> turmas = new ArrayList<>();

        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                turmas.add(montarTurma(rs));
            }
        }
        return turmas;
    }

    @Override
    public List<Turma> listarPorSemestre(String semestre) throws SQLException {
        String sql = "SELECT " + COLUNAS + " FROM turma WHERE semestre = ? ORDER BY id_turma";
        List<Turma> turmas = new ArrayList<>();

        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, semestre);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    turmas.add(montarTurma(rs));
                }
            }
        }
        return turmas;
    }
}