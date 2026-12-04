package com.mycompany.t2poo.view;

import com.mycompany.t2poo.model.Disciplina;
import com.mycompany.t2poo.service.DisciplinaService;
import com.mycompany.t2poo.service.NegocioException;
import io.javalin.http.Context;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class DisciplinaController {

    private static final DisciplinaService service = new DisciplinaService();

    public static class DisciplinaRequest {
        public int idCurso;
        public String nome;
        public int cargaHoraria;
        public int periodo;
    }

    public static class PreRequisitoRequest {
        public int idRequisito;
    }

    // GET /api/disciplinas
    public static void listar(Context ctx) {
        try {
            List<Map<String, Object>> resposta = new ArrayList<>();
            for (Disciplina d : service.listar()) {
                resposta.add(paraMapa(d));
            }
            ctx.json(resposta);
        } catch (NegocioException e) {
            erro(ctx, e.getMessage());
        }
    }

    // GET /api/disciplinas/{id}
    public static void buscar(Context ctx) {
        try {
            ctx.json(paraMapa(service.buscar(lerId(ctx, "id"))));
        } catch (NegocioException e) {
            erro(ctx, e.getMessage());
        }
    }

    // POST /api/disciplinas
    // corpo: {"idCurso":1, "nome":"...", "cargaHoraria":60, "periodo":2}
    public static void cadastrar(Context ctx) {
        try {
            DisciplinaRequest req = ctx.bodyAsClass(DisciplinaRequest.class);
            Disciplina d = service.cadastrar(req.idCurso, req.nome, req.cargaHoraria, req.periodo);
            ctx.status(201).json(paraMapa(d));
        } catch (NegocioException e) {
            erro(ctx, e.getMessage());
        }
    }

    // PUT /api/disciplinas/{id}
    public static void atualizar(Context ctx) {
        try {
            int id = lerId(ctx, "id");
            DisciplinaRequest req = ctx.bodyAsClass(DisciplinaRequest.class);
            ctx.json(paraMapa(service.atualizar(id, req.idCurso, req.nome, req.cargaHoraria, req.periodo)));
        } catch (NegocioException e) {
            erro(ctx, e.getMessage());
        }
    }

    // DELETE /api/disciplinas/{id}
    public static void excluir(Context ctx) {
        try {
            service.excluir(lerId(ctx, "id"));
            ctx.status(204);
        } catch (NegocioException e) {
            erro(ctx, e.getMessage());
        }
    }

    // POST /api/disciplinas/{id}/pre-requisitos     corpo: {"idRequisito": 1}
    public static void adicionarPreRequisito(Context ctx) {
        try {
            int id = lerId(ctx, "id");
            PreRequisitoRequest req = ctx.bodyAsClass(PreRequisitoRequest.class);
            ctx.json(paraMapa(service.adicionarPreRequisito(id, req.idRequisito)));
        } catch (NegocioException e) {
            erro(ctx, e.getMessage());
        }
    }

    // DELETE /api/disciplinas/{id}/pre-requisitos/{idRequisito}
    public static void removerPreRequisito(Context ctx) {
        try {
            int id = lerId(ctx, "id");
            int idRequisito = lerId(ctx, "idRequisito");
            ctx.json(paraMapa(service.removerPreRequisito(id, idRequisito)));
        } catch (NegocioException e) {
            erro(ctx, e.getMessage());
        }
    }

    private static int lerId(Context ctx, String nome) throws NegocioException {
        try {
            return Integer.parseInt(ctx.pathParam(nome));
        } catch (NumberFormatException e) {
            throw new NegocioException("Id invalido.");
        }
    }

    private static Map<String, Object> paraMapa(Disciplina d) {
        Map<String, Object> mapa = new LinkedHashMap<>();
        mapa.put("id", d.getIdDisciplina());
        mapa.put("idCurso", d.getIdCurso());
        mapa.put("nome", d.getNome());
        mapa.put("cargaHoraria", d.getCargaHoraria());
        mapa.put("periodo", d.getPeriodo());
        mapa.put("preRequisitos", d.getPreRequisitos());
        return mapa;
    }

    private static void erro(Context ctx, String mensagem) {
        ctx.status(400).json(Map.of("erro", mensagem));
    }
}