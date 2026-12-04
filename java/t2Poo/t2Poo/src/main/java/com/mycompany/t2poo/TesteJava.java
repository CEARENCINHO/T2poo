package com.mycompany.t2poo;

import com.mycompany.t2poo.dao.AlunoDAO;
import com.mycompany.t2poo.dao.AlunoDAOImpl;
import com.mycompany.t2poo.dao.GenericDAO;
import com.mycompany.t2poo.dao.ProfessorDAO;
import com.mycompany.t2poo.dao.ProfessorDAOImpl;
import com.mycompany.t2poo.model.Aluno;
import com.mycompany.t2poo.model.Pessoa;
import com.mycompany.t2poo.model.Professor;
import com.mycompany.t2poo.util.ConexaoBD;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class TesteJava {

    // Dados dos registros de teste (sao apagados no inicio e no fim)
    private static final String RA_TESTE = "T2TESTE01";
    private static final String CPF_ALUNO = "99988877766";
    private static final String EMAIL_ALUNO = "teste.java@aluno.fastech.edu.br";
    private static final String CPF_PROF = "99988877755";
    private static final String EMAIL_PROF = "prof.teste.java@fastech.edu.br";

    private static int passou = 0;
    private static int falhou = 0;

    // Um trecho de codigo que pode lancar qualquer excecao
    private interface Acao {
        void executar() throws Exception;
    }

    public static void main(String[] args) {
        limparRestos();

        rodar("1. ENCAPSULAMENTO (validacoes do model)", TesteJava::testeEncapsulamento);
        rodar("2. HERANCA", TesteJava::testeHeranca);
        rodar("3. POLIMORFISMO", TesteJava::testePolimorfismo);
        rodar("4. INTERFACE GenericDAO", TesteJava::testeInterface);
        rodar("5. ALUNO: leitura e colecoes", TesteJava::testeAlunoLeitura);
        rodar("6. ALUNO: CRUD", TesteJava::testeAlunoCrud);
        rodar("7. PROFESSOR: leitura e CRUD", TesteJava::testeProfessor);
        rodar("8. INTEGRIDADE do banco", TesteJava::testeIntegridade);

        limparRestos();

        System.out.println();
        System.out.println("=== RESUMO: passou " + passou + " | falhou " + falhou + " ===");
    }

    // ---------------------------------------------------------------
    // 1. Encapsulamento: o set deve recusar valores invalidos
    // ---------------------------------------------------------------
    private static void testeEncapsulamento() {
        esperarExcecao("1a. CPF com letras e rejeitado",
                IllegalArgumentException.class, () -> new Aluno().setCPF("abc"));
        esperarExcecao("1b. CPF com 10 digitos e rejeitado",
                IllegalArgumentException.class, () -> new Aluno().setCPF("1234567890"));
        esperarExcecao("1c. CPF nulo e rejeitado",
                IllegalArgumentException.class, () -> new Aluno().setCPF(null));
        esperarExcecao("1d. E-mail sem arroba e rejeitado",
                IllegalArgumentException.class, () -> new Aluno().setEmail("semarroba"));
        esperarExcecao("1e. Nome em branco e rejeitado",
                IllegalArgumentException.class, () -> new Aluno().setNome("   "));
        esperarExcecao("1f. Status invalido e rejeitado",
                IllegalArgumentException.class, () -> new Aluno().setStatus("Desistente"));

        Aluno a = new Aluno();
        conferir("1g. Todo aluno novo comeca Ativo", "Ativo", a.getStatus());
        a.setCPF("12345678901");
        conferir("1h. CPF valido e aceito", "12345678901", a.getCPF());
    }

    // ---------------------------------------------------------------
    // 2. Heranca: Aluno e Professor sao Pessoa
    // ---------------------------------------------------------------
    private static void testeHeranca() {
        Aluno a = new Aluno();
        Professor p = new Professor();
        Object objAluno = a;
        Object objProfessor = p;

        conferir("2a. Aluno e uma Pessoa", "true", String.valueOf(objAluno instanceof Pessoa));
        conferir("2b. Professor e uma Pessoa", "true", String.valueOf(objProfessor instanceof Pessoa));

        a.setNome("Maria Teste");
        conferir("2c. Aluno usa o getNome herdado", "Maria Teste", a.getNome());
        p.setEmail("prof@fastech.edu.br");
        conferir("2d. Professor usa o getEmail herdado", "prof@fastech.edu.br", p.getEmail());
    }

    // ---------------------------------------------------------------
    // 3. Polimorfismo: mesmo metodo, resposta diferente
    // ---------------------------------------------------------------
    private static void testePolimorfismo() {
        Aluno a = new Aluno();
        a.setNome("Kaio");
        a.setRa("20260001");

        Professor p = new Professor();
        p.setNome("Jean Zahn");
        p.setTitulacao("Doutor");

        List<Pessoa> pessoas = new ArrayList<>();
        pessoas.add(a);
        pessoas.add(p);

        String idAluno = pessoas.get(0).getIdentificacao();
        registrar("3a. Aluno se identifica pelo RA",
                idAluno.startsWith("RA") && idAluno.contains("20260001"), "obtido: " + idAluno);
        conferir("3b. Professor se identifica por titulacao + nome",
                "Doutor Jean Zahn", pessoas.get(1).getIdentificacao());
    }

    // ---------------------------------------------------------------
    // 4. Interface: os DAOs cumprem o contrato GenericDAO
    // ---------------------------------------------------------------
    private static void testeInterface() throws SQLException {
        Object daoAluno = new AlunoDAOImpl();
        Object daoProf = new ProfessorDAOImpl();
        conferir("4a. AlunoDAOImpl cumpre GenericDAO", "true", String.valueOf(daoAluno instanceof GenericDAO));
        conferir("4b. ProfessorDAOImpl cumpre GenericDAO", "true", String.valueOf(daoProf instanceof GenericDAO));

        GenericDAO<Aluno> genericoAluno = new AlunoDAOImpl();
        GenericDAO<Professor> genericoProf = new ProfessorDAOImpl();
        int alunos = genericoAluno.listarTodos().size();
        int professores = genericoProf.listarTodos().size();
        registrar("4c. listarTodos via GenericDAO<Aluno>", alunos >= 20, "obtido: " + alunos);
        registrar("4d. listarTodos via GenericDAO<Professor>", professores >= 5, "obtido: " + professores);
    }

    // ---------------------------------------------------------------
    // 5. Leitura de alunos (dados do 02_carga.sql) e Comparator
    // ---------------------------------------------------------------
    private static void testeAlunoLeitura() throws SQLException {
        AlunoDAO dao = new AlunoDAOImpl();

        List<Aluno> todos = dao.listarTodos();
        registrar("5a. listarTodos devolve pelo menos 20 alunos", todos.size() >= 20, "obtido: " + todos.size());

        Aluno kaio = dao.buscarPorId(1);
        conferir("5b. Aluno 1: nome", "Kaio Richartz Amaral", kaio.getNome());
        conferir("5c. Aluno 1: RA", "20260001", kaio.getRa());
        conferir("5d. Aluno 1: data de nascimento", "2005-03-14", String.valueOf(kaio.getDataNascimento()));
        conferir("5e. Aluno 1: curso", "1", String.valueOf(kaio.getIdCurso()));
        conferir("5f. Aluno 9 esta Trancado", "Trancado", dao.buscarPorId(9).getStatus());
        conferir("5g. Id inexistente devolve null", "null", String.valueOf(dao.buscarPorId(999999)));

        // Colecoes: ordenar a lista com Comparator
        List<Aluno> ordenados = new ArrayList<>(todos);
        ordenados.sort(Comparator.comparing(Aluno::getNome));
        boolean emOrdem = true;
        for (int i = 1; i < ordenados.size(); i++) {
            if (ordenados.get(i - 1).getNome().compareTo(ordenados.get(i).getNome()) > 0) {
                emOrdem = false;
            }
        }
        registrar("5h. Lista ordenada por nome com Comparator", emOrdem,
                "primeiro da lista: " + ordenados.get(0).getNome());
    }

    // ---------------------------------------------------------------
    // 6. CRUD completo do Aluno
    // ---------------------------------------------------------------
    private static void testeAlunoCrud() throws SQLException {
        AlunoDAO dao = new AlunoDAOImpl();
        Aluno novo = novoAlunoTeste();
        Aluno repetido = novoAlunoTeste();
        int id = 0;

        try {
            dao.inserir(novo);
            id = novo.getIDAluno();
            registrar("6a. inserir devolve o id gerado pelo banco", id > 0, "id: " + id);

            Aluno lido = dao.buscarPorId(id);
            conferir("6b. buscarPorId le o aluno gravado", "Aluno Teste Java", lido.getNome());

            novo.setNome("Aluno Alterado");
            novo.setStatus("Trancado");
            dao.atualizar(novo);
            lido = dao.buscarPorId(id);
            conferir("6c. atualizar altera o nome", "Aluno Alterado", lido.getNome());
            conferir("6d. atualizar altera o status", "Trancado", lido.getStatus());

            boolean achou = false;
            for (Aluno a : dao.listarTodos()) {
                if (a.getIDAluno() == id) {
                    achou = true;
                }
            }
            registrar("6e. listarTodos inclui o aluno novo", achou, "id procurado: " + id);

            esperarExcecao("6f. RA/CPF/e-mail duplicados sao recusados pelo banco",
                    SQLException.class, () -> dao.inserir(repetido));
        } finally {
            if (id > 0) {
                dao.excluir(id);
            }
        }

        conferir("6g. excluir remove o aluno", "null", String.valueOf(dao.buscarPorId(id)));
    }

    // ---------------------------------------------------------------
    // 7. Professor: leitura e CRUD
    // ---------------------------------------------------------------
    private static void testeProfessor() throws SQLException {
        ProfessorDAO dao = new ProfessorDAOImpl();

        int total = dao.listarTodos().size();
        registrar("7a. listarTodos devolve pelo menos 5 professores", total >= 5, "obtido: " + total);

        Professor jean = dao.buscarPorId(1);
        conferir("7b. Professor 1: identificacao", "Doutor Jean Zahn", jean.getIdentificacao());
        conferir("7c. Professor 1: data de admissao", "2015-02-01", String.valueOf(jean.getDataAdmissao()));

        Professor novo = novoProfessorTeste();
        Professor repetido = novoProfessorTeste();
        int id = 0;

        try {
            dao.inserir(novo);
            id = novo.getIdProfessor();
            registrar("7d. inserir devolve o id gerado pelo banco", id > 0, "id: " + id);

            conferir("7e. buscarPorId le o professor gravado", "Mestre Professor Teste Java",
                    dao.buscarPorId(id).getIdentificacao());

            novo.setTitulacao("Doutor");
            dao.atualizar(novo);
            conferir("7f. atualizar altera a titulacao", "Doutor Professor Teste Java",
                    dao.buscarPorId(id).getIdentificacao());

            esperarExcecao("7g. CPF/e-mail duplicados sao recusados pelo banco",
                    SQLException.class, () -> dao.inserir(repetido));
        } finally {
            if (id > 0) {
                dao.excluir(id);
            }
        }

        conferir("7h. excluir remove o professor", "null", String.valueOf(dao.buscarPorId(id)));
    }

    // ---------------------------------------------------------------
    // 8. Integridade: o banco protege quem tem historico
    // ---------------------------------------------------------------
    private static void testeIntegridade() {
        AlunoDAO daoAluno = new AlunoDAOImpl();
        ProfessorDAO daoProf = new ProfessorDAOImpl();

        esperarExcecao("8a. Excluir aluno que tem matriculas e recusado",
                SQLException.class, () -> daoAluno.excluir(1));
        esperarExcecao("8b. Excluir professor que tem turmas e recusado",
                SQLException.class, () -> daoProf.excluir(1));
    }

    // ---------------------------------------------------------------
    // Objetos de teste
    // ---------------------------------------------------------------
    private static Aluno novoAlunoTeste() {
        Aluno a = new Aluno();
        a.setRa(RA_TESTE);
        a.setNome("Aluno Teste Java");
        a.setCPF(CPF_ALUNO);
        a.setEmail(EMAIL_ALUNO);
        a.setDataNascimento(LocalDate.of(2005, 5, 20));
        a.setIdCurso(1);
        a.setStatus("Ativo");
        return a;
    }

    private static Professor novoProfessorTeste() {
        Professor p = new Professor();
        p.setNome("Professor Teste Java");
        p.setCPF(CPF_PROF);
        p.setEmail(EMAIL_PROF);
        p.setTitulacao("Mestre");
        p.setDataAdmissao(LocalDate.of(2024, 2, 1));
        return p;
    }

    // Apaga restos de execucoes anteriores que pararam no meio
    private static void limparRestos() {
        try (Connection con = ConexaoBD.getConexao()) {
            executar(con, "DELETE FROM aluno WHERE ra = ? OR cpf = ? OR email = ?",
                    RA_TESTE, CPF_ALUNO, EMAIL_ALUNO);
            executar(con, "DELETE FROM professor WHERE cpf = ? OR email = ?",
                    CPF_PROF, EMAIL_PROF);
        } catch (SQLException e) {
            System.out.println("Aviso: nao consegui limpar os registros de teste: " + e.getMessage());
        }
    }

    private static void executar(Connection con, String sql, Object... params) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            ps.executeUpdate();
        }
    }

    // ---------------------------------------------------------------
    // Ferramentas de apoio
    // ---------------------------------------------------------------

    // Roda um bloco de testes; se ele quebrar por inteiro, registra como falha
    private static void rodar(String secao, Acao testes) {
        System.out.println();
        System.out.println("--- " + secao + " ---");
        try {
            testes.executar();
        } catch (Exception e) {
            registrar("ERRO INESPERADO nesta secao", false, e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }

    // Espera que a acao lance uma excecao do tipo indicado
    private static void esperarExcecao(String nome, Class<? extends Throwable> tipo, Acao acao) {
        try {
            acao.executar();
            registrar(nome, false, "deveria lancar " + tipo.getSimpleName() + " e NAO lancou");
        } catch (Throwable e) {
            registrar(nome, tipo.isInstance(e),
                    "lancou " + e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }

    private static void conferir(String nome, String esperado, String obtido) {
        registrar(nome, esperado.equals(obtido), "esperado: " + esperado + " | obtido: " + obtido);
    }

    private static void registrar(String nome, boolean ok, String detalhe) {
        if (ok) {
            passou++;
        } else {
            falhou++;
        }
        System.out.println((ok ? "[PASSOU] " : "[FALHOU] ") + nome);
        System.out.println("          " + detalhe);
    }
}