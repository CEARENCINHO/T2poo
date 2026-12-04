package com.mycompany.t2poo.dao;

import com.mycompany.t2poo.model.Professor;
import com.mycompany.t2poo.util.ConexaoBD;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author johnm
 */
public class ProfessorDAOImpl implements ProfessorDAO {

    private Professor montarProfessor(ResultSet rs) throws SQLException {
        Professor p = new Professor();
        p.setIdProfessor(rs.getInt("id_professor"));
        p.setNome(rs.getString("nome"));
        p.setCPF(rs.getString("cpf"));
        p.setEmail(rs.getString("email"));
        p.setTitulacao(rs.getString("titulacao"));
        p.setDataAdmissao(rs.getDate("data_admissao").toLocalDate());
        return p;
    }

    @Override
    public void inserir(Professor obj) throws SQLException {
        String sql = "INSERT INTO professor (nome, cpf, email, titulacao, data_admissao) "
                   + "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, obj.getNome());
            ps.setString(2, obj.getCPF());
            ps.setString(3, obj.getEmail());
            ps.setString(4, obj.getTitulacao());
            ps.setDate(5, java.sql.Date.valueOf(obj.getDataAdmissao()));

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    obj.setIdProfessor(rs.getInt(1));
                }
            }
        }
    }

    @Override
    public void atualizar(Professor obj) throws SQLException {
        String sql = "UPDATE professor SET nome = ?, cpf = ?, email = ?, titulacao = ?, data_admissao = ? "
                   + "WHERE id_professor = ?";

        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, obj.getNome());
            ps.setString(2, obj.getCPF());
            ps.setString(3, obj.getEmail());
            ps.setString(4, obj.getTitulacao());
            ps.setDate(5, java.sql.Date.valueOf(obj.getDataAdmissao()));
            ps.setInt(6, obj.getIdProfessor());

            ps.executeUpdate();
        }
    }

    @Override
    public void excluir(int id) throws SQLException {
        String sql = "DELETE FROM professor WHERE id_professor = ?";

        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public Professor buscarPorId(int id) throws SQLException {
        String sql = "SELECT id_professor, nome, cpf, email, titulacao, data_admissao "
                   + "FROM professor WHERE id_professor = ?";

        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return montarProfessor(rs);
                }
            }
        }
        return null;
    }

    @Override
    public List<Professor> listarTodos() throws SQLException {
        String sql = "SELECT id_professor, nome, cpf, email, titulacao, data_admissao FROM professor";
        List<Professor> professores = new ArrayList<>();

        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                professores.add(montarProfessor(rs));
            }
        }
        return professores;
    }
}