package com.mycompany.t2poo.view;

import com.mycompany.t2poo.model.Professor;
import com.mycompany.t2poo.service.NegocioException;
import com.mycompany.t2poo.service.ProfessorService;
import io.javalin.http.Context;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ProfessorController {

    private static final ProfessorService service = new ProfessorService();

    public static class ProfessorRequest {
        public String nome;
        public String cpf;
        public String email;
        public String titulacao;
        public String dataAdmissao;
    }

    // GET /api/professores
    public static void listar(Context ctx) {
        try {
            List<Map<String, Object>> resposta = new ArrayList<>();
            for (Professor p : service.listar()) {
                resposta.add(paraMapa(p));
            }
            ctx.json(resposta);
        } catch (NegocioException e) {
            erro(ctx, e.getMessage());
        }
    }

    // GET /api/professores/{id}
    public static void buscar(Context ctx) {
        try {
            ctx.json(paraMapa(service.buscar(lerId(ctx))));
        } catch (NegocioException e) {
            erro(ctx, e.getMessage());
        }
    }

    // POST /api/professores
    // corpo: {"nome":"...", "cpf":"...", "email":"...", "titulacao":"Mestre", "dataAdmissao":"2024-02-01"}
    public static void cadastrar(Context ctx) {
        try {
            ProfessorRequest req = ctx.bodyAsClass(ProfessorRequest.class);
            Professor p = service.cadastrar(req.nome, req.cpf, req.email, req.titulacao,
                    Conversores.lerData(req.dataAdmissao, "dataAdmissao"));
            ctx.status(201).json(paraMapa(p));
        } catch (NegocioException e) {
            erro(ctx, e.getMessage());
        }
    }

    // PUT /api/professores/{id}
    public static void atualizar(Context ctx) {
        try {
            int id = lerId(ctx);
            ProfessorRequest req = ctx.bodyAsClass(ProfessorRequest.class);
            Professor p = service.atualizar(id, req.nome, req.cpf, req.email, req.titulacao,
                    Conversores.lerData(req.dataAdmissao, "dataAdmissao"));
            ctx.json(paraMapa(p));
        } catch (NegocioException e) {
            erro(ctx, e.getMessage());
        }
    }

    // DELETE /api/professores/{id}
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

    private static Map<String, Object> paraMapa(Professor p) {
        Map<String, Object> mapa = new LinkedHashMap<>();
        mapa.put("id", p.getIdProfessor());
        mapa.put("nome", p.getNome());
        mapa.put("cpf", p.getCPF());
        mapa.put("email", p.getEmail());
        mapa.put("titulacao", p.getTitulacao());
        mapa.put("dataAdmissao", String.valueOf(p.getDataAdmissao()));
        mapa.put("identificacao", p.getIdentificacao());
        return mapa;
    }

    private static void erro(Context ctx, String mensagem) {
        ctx.status(400).json(Map.of("erro", mensagem));
    }
}