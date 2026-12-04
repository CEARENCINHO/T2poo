package com.mycompany.t2poo.service;

import com.mycompany.t2poo.dao.MatriculaDAO;
import com.mycompany.t2poo.dao.MatriculaDAOImpl;
import com.mycompany.t2poo.model.Matricula;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Comparator;
import java.util.List;

public class MatriculaService {

    private final MatriculaDAO dao = new MatriculaDAOImpl();
    private final AlunoService alunoService = new AlunoService();

    private NegocioException traduzir(SQLException e) {
        // 45000 = regra de negocio do banco (SIGNAL): a mensagem ja vem pronta
        if ("45000".equals(e.getSQLState())) {
            return new NegocioException(e.getMessage(), e);
        }
        if (e.getErrorCode() == 1062) {
            return new NegocioException("Aluno ja matriculado nesta turma.", e);
        }
        if (e.getErrorCode() == 1452) {
            return new NegocioException("A turma informada nao existe.", e);
        }
        if (e.getErrorCode() == 3819) {
            return new NegocioException("Nota invalida. Use valores de 0 a 10.", e);
        }
        return new NegocioException("Erro no banco de dados: " + e.getMessage(), e);
    }

    public Matricula buscar(int idMatricula) throws NegocioException {
        try {
            Matricula m = dao.buscarPorId(idMatricula);
            if (m == null) {
                throw new NegocioException("Matricula nao encontrada.");
            }
            return m;
        } catch (SQLException e) {
            throw traduzir(e);
        }
    }

    public Matricula matricular(int idAluno, int idTurma) throws NegocioException {
        alunoService.buscar(idAluno); // "Aluno nao encontrado." se nao existir

        Matricula m = new Matricula();
        m.setIdAluno(idAluno);
        m.setIdTurma(idTurma);

        try {
            dao.inserir(m);
        } catch (SQLException e) {
            throw traduzir(e);
        }
        return buscar(m.getIdMatricula());
    }

    public Matricula lancarNotas(int idMatricula, BigDecimal n1, BigDecimal n2, int faltas)
            throws NegocioException {

        if (n1 == null || n2 == null) {
            throw new NegocioException("Informe n1 e n2.");
        }
        if (faltas < 0) {
            throw new NegocioException("O numero de faltas nao pode ser negativo.");
        }

        Matricula m = buscar(idMatricula);
        m.setN1(n1);
        m.setN2(n2);
        m.setFaltas(faltas);

        try {
            dao.atualizar(m);
        } catch (SQLException e) {
            throw traduzir(e);
        }
        // Le de novo: o banco ja recalculou a media e a situacao
        return buscar(idMatricula);
    }

    public Matricula lancarExame(int idMatricula, BigDecimal exame) throws NegocioException {
        if (exame == null) {
            throw new NegocioException("Informe a nota do exame.");
        }
        buscar(idMatricula);

        try {
            dao.lancarExame(idMatricula, exame);
        } catch (SQLException e) {
            throw traduzir(e);
        }
        return buscar(idMatricula);
    }

    public List<Matricula> historico(int idAluno) throws NegocioException {
        alunoService.buscar(idAluno);

        try {
            List<Matricula> historico = dao.historico(idAluno);

            // Colecoes: ordenacao com Comparator (semestre e, dentro dele, disciplina)
            historico.sort(Comparator.comparing(Matricula::getSemestre)
                    .thenComparing(Matricula::getDisciplina));
            return historico;
        } catch (SQLException e) {
            throw traduzir(e);
        }
    }
}