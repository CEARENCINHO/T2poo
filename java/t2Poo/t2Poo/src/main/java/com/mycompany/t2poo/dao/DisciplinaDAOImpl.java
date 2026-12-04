package com.mycompany.t2poo.dao;

import com.mycompany.t2poo.model.Disciplina;
import com.mycompany.t2poo.util.ConexaoBD;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class DisciplinaDAOImpl implements DisciplinaDAO {

    private Disciplina montarDisciplina(ResultSet rs) throws SQLException {
        Disciplina d = new Disciplina();
        d.setIdDisciplina(rs.getInt("id_disciplina"));
        d.setIdCurso(rs.getInt("id_curso"));
        d.setNome(rs.getString("nome"));
        d.setCargaHoraria(rs.getInt("carga_horaria"));
        d.setPeriodo(rs.getInt("periodo"));
        return d;
    }

    @Override
    public void inserir(Disciplina obj) throws SQLException {
        String sql = "INSERT INTO disciplina (id_curso, nome, carga_horaria, periodo) VALUES (?, ?, ?, ?)";

        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, obj.getIdCurso());
            ps.setString(2, obj.getNome());
            ps.setInt(3, obj.getCargaHoraria());
            ps.setInt(4, obj.getPeriodo());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    obj.setIdDisciplina(rs.getInt(1));
                }
            }
        }
    }

    @Override
    public void atualizar(Disciplina obj) throws SQLException {
        String sql = "UPDATE disciplina SET id_curso = ?, nome = ?, carga_horaria = ?, periodo = ? "
                   + "WHERE id_disciplina = ?";

        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, obj.getIdCurso());
            ps.setString(2, obj.getNome());
            ps.setInt(3, obj.getCargaHoraria());
            ps.setInt(4, obj.getPeriodo());
            ps.setInt(5, obj.getIdDisciplina());
            ps.executeUpdate();
        }
    }

    @Override
    public void excluir(int id) throws SQLException {
        String sql = "DELETE FROM disciplina WHERE id_disciplina = ?";

        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public Disciplina buscarPorId(int id) throws SQLException {
        String sql = "SELECT id_disciplina, id_curso, nome, carga_horaria, periodo "
                   + "FROM disciplina WHERE id_disciplina = ?";

        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return montarDisciplina(rs);
                }
            }
        }
        return null;
    }

    @Override
    public List<Disciplina> listarTodos() throws SQLException {
        String sql = "SELECT id_disciplina, id_curso, nome, carga_horaria, periodo "
                   + "FROM disciplina ORDER BY id_disciplina";
        List<Disciplina> disciplinas = new ArrayList<>();

        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                disciplinas.add(montarDisciplina(rs));
            }
        }
        return disciplinas;
    }

    @Override
    public List<Integer> listarPreRequisitos(int idDisciplina) throws SQLException {
        String sql = "SELECT id_disciplina_requisito FROM pre_requisito "
                   + "WHERE id_disciplina = ? ORDER BY id_disciplina_requisito";
        List<Integer> ids = new ArrayList<>();

        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idDisciplina);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ids.add(rs.getInt("id_disciplina_requisito"));
                }
            }
        }
        return ids;
    }

    @Override
    public void adicionarPreRequisito(int idDisciplina, int idRequisito) throws SQLException {
        String sql = "INSERT INTO pre_requisito (id_disciplina, id_disciplina_requisito) VALUES (?, ?)";

        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idDisciplina);
            ps.setInt(2, idRequisito);
            ps.executeUpdate();
        }
    }

    @Override
    public void removerPreRequisito(int idDisciplina, int idRequisito) throws SQLException {
        String sql = "DELETE FROM pre_requisito WHERE id_disciplina = ? AND id_disciplina_requisito = ?";

        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idDisciplina);
            ps.setInt(2, idRequisito);
            ps.executeUpdate();
        }
    }
}