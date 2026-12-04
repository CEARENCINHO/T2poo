package com.mycompany.t2poo.view;

import com.mycompany.t2poo.model.Turma;
import com.mycompany.t2poo.service.NegocioException;
import com.mycompany.t2poo.service.TurmaService;
import io.javalin.http.Context;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class TurmaController {

    private static final TurmaService service = new TurmaService();

    public static class TurmaRequest {
        public int idDisciplina;
        public int idProfessor;
        public String semestre;
        public int vagas;
        public int totalAulas;
    }

    // GET /api/turmas   ou   GET /api/turmas?semestre=2026.2
    public static void listar(Context ctx) {
        try {
            List<Map<String, Object>> resposta = new ArrayList<>();
            for (Turma t : service.listar(ctx.queryParam("semestre"))) {
                resposta.add(paraMapa(t));
            }
            ctx.json(resposta);
        } catch (NegocioException e) {
            erro(ctx, e.getMessage());
        }
    }

    // GET /api/turmas/{id}
    public static void buscar(Context ctx) {
        try {
            ctx.json(paraMapa(service.buscar(lerId(ctx))));
        } catch (NegocioException e) {
            erro(ctx, e.getMessage());
        }
    }

    // POST /api/turmas
    // corpo: {"idDisciplina":1, "idProfessor":1, "semestre":"2026.2", "vagas":30, "totalAulas":40}
    public static void cadastrar(Context ctx) {
        try {
            TurmaRequest req = ctx.bodyAsClass(TurmaRequest.class);
            Turma t = service.cadastrar(req.idDisciplina, req.idProfessor, req.semestre,
                    req.vagas, req.totalAulas);
            ctx.status(201).json(paraMapa(t));
        } catch (NegocioException e) {
            erro(ctx, e.getMessage());
        }
    }

    // PUT /api/turmas/{id}
    public static void atualizar(Context ctx) {
        try {
            int id = lerId(ctx);
            TurmaRequest req = ctx.bodyAsClass(TurmaRequest.class);
            ctx.json(paraMapa(service.atualizar(id, req.idDisciplina, req.idProfessor, req.semestre,
                    req.vagas, req.totalAulas)));
        } catch (NegocioException e) {
            erro(ctx, e.getMessage());
        }
    }

    // DELETE /api/turmas/{id}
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

    private static Map<String, Object> paraMapa(Turma t) {
        Map<String, Object> mapa = new LinkedHashMap<>();
        mapa.put("id", t.getIdTurma());
        mapa.put("idDisciplina", t.getIdDisciplina());
        mapa.put("idProfessor", t.getIdProfessor());
        mapa.put("semestre", t.getSemestre());
        mapa.put("vagas", t.getVagas());
        mapa.put("totalAulas", t.getTotalAulas());
        return mapa;
    }

    private static void erro(Context ctx, String mensagem) {
        ctx.status(400).json(Map.of("erro", mensagem));
    }
}