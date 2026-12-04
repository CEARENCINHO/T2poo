/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.t2poo.dao;

import com.mycompany.t2poo.model.Aluno;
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
public class AlunoDAOImpl implements AlunoDAO {

    private Aluno montarAluno(ResultSet rs) throws SQLException {
        Aluno a = new Aluno();
        a.setIDAluno(rs.getInt("id_aluno"));
        a.setRa(rs.getString("ra"));
        a.setNome(rs.getString("nome"));
        a.setCPF(rs.getString("cpf"));
        a.setEmail(rs.getString("email"));
        a.setDataNascimento(rs.getDate("data_nascimento").toLocalDate());
        a.setIdCurso(rs.getInt("id_curso"));
        a.setStatus(rs.getString("status"));
        return a;
    }

    @Override
    public void inserir(Aluno obj) throws SQLException {
        String sql = "INSERT INTO aluno (ra, nome, cpf, email, data_nascimento, id_curso, status) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, obj.getRa());
            ps.setString(2, obj.getNome());
            ps.setString(3, obj.getCPF());
            ps.setString(4, obj.getEmail());
            ps.setDate(5, java.sql.Date.valueOf(obj.getDataNascimento()));
            ps.setInt(6, obj.getIdCurso());
            ps.setString(7, obj.getStatus());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    obj.setIDAluno(rs.getInt(1));
                }
            }
        }
    }

    @Override
    public void atualizar(Aluno obj) throws SQLException {
        String sql = "UPDATE aluno SET ra = ?, nome = ?, cpf = ?, email = ?, "
                   + "data_nascimento = ?, id_curso = ?, status = ? "
                   + "WHERE id_aluno = ?";

        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, obj.getRa());
            ps.setString(2, obj.getNome());
            ps.setString(3, obj.getCPF());
            ps.setString(4, obj.getEmail());
            ps.setDate(5, java.sql.Date.valueOf(obj.getDataNascimento()));
            ps.setInt(6, obj.getIdCurso());
            ps.setString(7, obj.getStatus());
            ps.setInt(8, obj.getIDAluno());

            ps.executeUpdate();
        }
    }

    @Override
    public void excluir(int id) throws SQLException {
        String sql = "DELETE FROM aluno WHERE id_aluno = ?";

        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public Aluno buscarPorId(int id) throws SQLException {
        String sql = "SELECT id_aluno, ra, nome, cpf, email, data_nascimento, id_curso, status "
                   + "FROM aluno WHERE id_aluno = ?";

        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return montarAluno(rs);
                }
            }
        }
        return null;
    }

    @Override
    public List<Aluno> listarTodos() throws SQLException {
        String sql = "SELECT id_aluno, ra, nome, cpf, email, data_nascimento, id_curso, status FROM aluno";
        List<Aluno> alunos = new ArrayList<>();

        try (Connection con = ConexaoBD.getConexao();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                alunos.add(montarAluno(rs));
            }
        }

        return alunos;
    }
}