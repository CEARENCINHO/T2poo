package com.mycompany.t2poo.service;

import com.mycompany.t2poo.dao.RelatorioDAO;
import com.mycompany.t2poo.dao.RelatorioDAOImpl;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class RelatorioService {

    private final RelatorioDAO dao = new RelatorioDAOImpl();
    private final AlunoService alunoService = new AlunoService();

    public List<Map<String, Object>> lotacaoTurmas() throws NegocioException {
        try {
            return dao.lotacaoTurmas();
        } catch (SQLException e) {
            throw erro(e);
        }
    }

    public List<Map<String, Object>> desempenhoTurmas() throws NegocioException {
        try {
            return dao.desempenhoTurmas();
        } catch (SQLException e) {
            throw erro(e);
        }
    }

    public List<Map<String, Object>> boletim(int idAluno) throws NegocioException {
        alunoService.buscar(idAluno); // lanca "Aluno nao encontrado." se nao existir
        try {
            return dao.boletim(idAluno);
        } catch (SQLException e) {
            throw erro(e);
        }
    }

    private NegocioException erro(SQLException e) {
        return new NegocioException("Erro ao gerar o relatorio: " + e.getMessage(), e);
    }
}