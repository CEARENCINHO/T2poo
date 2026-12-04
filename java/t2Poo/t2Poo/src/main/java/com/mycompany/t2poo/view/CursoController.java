package com.mycompany.t2poo.view;

import com.mycompany.t2poo.model.Curso;
import com.mycompany.t2poo.service.CursoService;
import com.mycompany.t2poo.service.NegocioException;
import io.javalin.http.Context;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CursoController {

    private static final CursoService service = new CursoService();

    // Formato do JSON que o cliente envia
    public static class CursoRequest {
        public String nome;
        public int cargaHorariaTotal;
        public String turno;
    }

    // GET /api/cursos
    public static void listar(Context ctx) {
        try {
            List<Map<String, Object>> resposta = new ArrayList<>();
            for (Curso curso : service.listar()) {
                resposta.add(paraMapa(curso));
            }
            ctx.json(resposta);
        } catch (NegocioException e) {
            erro(ctx, e.getMessage());
        }
    }

    // GET /api/cursos/{id}
    public static void buscar(Context ctx) {
        try {
            ctx.json(paraMapa(service.buscar(lerId(ctx))));
        } catch (NegocioException e) {
            erro(ctx, e.getMessage());
        }
    }

    // POST /api/cursos     corpo: {"nome":"...", "cargaHorariaTotal":3000, "turno":"Noturno"}
    public static void cadastrar(Context ctx) {
        try {
            CursoRequest req = ctx.bodyAsClass(CursoRequest.class);
            Curso curso = service.cadastrar(req.nome, req.cargaHorariaTotal, req.turno);
            ctx.status(201).json(paraMapa(curso));
        } catch (NegocioException e) {
            erro(ctx, e.getMessage());
        }
    }

    // PUT /api/cursos/{id}
    public static void atualizar(Context ctx) {
        try {
            int id = lerId(ctx);
            CursoRequest req = ctx.bodyAsClass(CursoRequest.class);
            ctx.json(paraMapa(service.atualizar(id, req.nome, req.cargaHorariaTotal, req.turno)));
        } catch (NegocioException e) {
            erro(ctx, e.getMessage());
        }
    }

    // DELETE /api/cursos/{id}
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

    private static Map<String, Object> paraMapa(Curso curso) {
        Map<String, Object> mapa = new LinkedHashMap<>();
        mapa.put("id", curso.getIdCurso());
        mapa.put("nome", curso.getNome());
        mapa.put("cargaHorariaTotal", curso.getCargaHorariaTotal());
        mapa.put("turno", curso.getTurno());
        return mapa;
    }

    private static void erro(Context ctx, String mensagem) {
        ctx.status(400).json(Map.of("erro", mensagem));
    }
}