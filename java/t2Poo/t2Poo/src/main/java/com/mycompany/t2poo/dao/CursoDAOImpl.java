package com.mycompany.t2poo.dao;

import com.mycompany.t2poo.model.Curso;
import com.mycompany.t2poo.util.ConexaoBD;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class CursoDAOImpl implements CursoDAO {

    private Curso montarCurso(ResultSet rs) throws SQLException {
        Curso c = new Curso();
        c.setIdCurso(rs.getInt("id_curso"));
        c.setNome(rs.getString("nome"));
        c.setCargaHorariaTotal(rs.getInt("carga_horaria_total"));
        c.setTurno(rs.getString("turno"));
        return c;
    }

    @Override
    public void inserir(Curso obj) throws SQLException {
        String sql = "INSERT INTO curso (nome, carga_horaria_total, turno) VALUES (?, ?, ?)";

        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, obj.getNome());
            ps.setInt(2, obj.getCargaHorariaTotal());
            ps.setString(3, obj.getTurno());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    obj.setIdCurso(rs.getInt(1));
                }
            }
        }
    }

    @Override
    public void atualizar(Curso obj) throws SQLException {
        String sql = "UPDATE curso SET nome = ?, carga_horaria_total = ?, turno = ? WHERE id_curso = ?";

        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, obj.getNome());
            ps.setInt(2, obj.getCargaHorariaTotal());
            ps.setString(3, obj.getTurno());
            ps.setInt(4, obj.getIdCurso());
            ps.executeUpdate();
        }
    }

    @Override
    public void excluir(int id) throws SQLException {
        String sql = "DELETE FROM curso WHERE id_curso = ?";

        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public Curso buscarPorId(int id) throws SQLException {
        String sql = "SELECT id_curso, nome, carga_horaria_total, turno FROM curso WHERE id_curso = ?";

        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return montarCurso(rs);
                }
            }
        }
        return null;
    }

    @Override
    public List<Curso> listarTodos() throws SQLException {
        String sql = "SELECT id_curso, nome, carga_horaria_total, turno FROM curso ORDER BY id_curso";
        List<Curso> cursos = new ArrayList<>();

        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                cursos.add(montarCurso(rs));
            }
        }
        return cursos;
    }
}