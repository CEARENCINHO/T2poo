package com.mycompany.t2poo.view;

import com.mycompany.t2poo.model.Aluno;
import com.mycompany.t2poo.service.AlunoService;
import com.mycompany.t2poo.service.NegocioException;
import io.javalin.http.Context;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class AlunoController {

    private static final AlunoService service = new AlunoService();

    public static class AlunoRequest {
        public String ra;
        public String nome;
        public String cpf;
        public String email;
        public String dataNascimento;
        public int idCurso;
    }

    public static class StatusRequest {
        public String status;
    }

    // GET /api/alunos
    public static void listar(Context ctx) {
        try {
            List<Map<String, Object>> resposta = new ArrayList<>();
            for (Aluno aluno : service.listar()) {
                resposta.add(paraMapa(aluno));
            }
            ctx.json(resposta);
        } catch (NegocioException e) {
            erro(ctx, e.getMessage());
        }
    }

    // GET /api/alunos/{id}
    public static void buscar(Context ctx) {
        try {
            ctx.json(paraMapa(service.buscar(lerId(ctx))));
        } catch (NegocioException e) {
            erro(ctx, e.getMessage());
        }
    }

    // POST /api/alunos
    // corpo: {"ra":"...", "nome":"...", "cpf":"...", "email":"...", "dataNascimento":"2005-05-20", "idCurso":1}
    public static void cadastrar(Context ctx) {
        try {
            AlunoRequest req = ctx.bodyAsClass(AlunoRequest.class);
            Aluno aluno = service.cadastrar(req.ra, req.nome, req.cpf, req.email,
                    Conversores.lerData(req.dataNascimento, "dataNascimento"), req.idCurso);
            ctx.status(201).json(paraMapa(aluno));
        } catch (NegocioException e) {
            erro(ctx, e.getMessage());
        }
    }

    // PUT /api/alunos/{id}
    public static void atualizar(Context ctx) {
        try {
            int id = lerId(ctx);
            AlunoRequest req = ctx.bodyAsClass(AlunoRequest.class);
            Aluno aluno = service.atualizar(id, req.ra, req.nome, req.cpf, req.email,
                    Conversores.lerData(req.dataNascimento, "dataNascimento"), req.idCurso);
            ctx.json(paraMapa(aluno));
        } catch (NegocioException e) {
            erro(ctx, e.getMessage());
        }
    }

    // PUT /api/alunos/{id}/status      corpo: {"status": "Trancado"}
    public static void alterarStatus(Context ctx) {
        try {
            int id = lerId(ctx);
            StatusRequest req = ctx.bodyAsClass(StatusRequest.class);
            service.alterarStatus(id, req.status);
            ctx.json(paraMapa(service.buscar(id)));
        } catch (NegocioException e) {
            erro(ctx, e.getMessage());
        }
    }

    // DELETE /api/alunos/{id}
    public static void excluir(Context ctx) {
        try {
            service.excluir(lerId(ctx));
            ctx.status(204);
        } catch (NegocioException e) {
            erro(ctx, e.getMessage());
        }
    }

    private static int lerId(Context ctx) throws NegocioException {
        try {
            return Integer.parseInt(ctx.pathParam("id"));
        } catch (NumberFormatException e) {
            throw new NegocioException("Id invalido.");
        }
    }

    private static Map<String, Object> paraMapa(Aluno aluno) {
        Map<String, Object> mapa = new LinkedHashMap<>();
        mapa.put("id", aluno.getIDAluno());
        mapa.put("ra", aluno.getRa());
        mapa.put("nome", aluno.getNome());
        mapa.put("cpf", aluno.getCPF());
        mapa.put("email", aluno.getEmail());
        mapa.put("dataNascimento", String.valueOf(aluno.getDataNascimento()));
        mapa.put("idCurso", aluno.getIdCurso());
        mapa.put("status", aluno.getStatus());
        mapa.put("identificacao", aluno.getIdentificacao());
        return mapa;
    }

    private static void erro(Context ctx, String mensagem) {
        ctx.status(400).json(Map.of("erro", mensagem));
    }
}