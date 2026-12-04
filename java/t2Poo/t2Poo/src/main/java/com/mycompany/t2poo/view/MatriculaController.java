package com.mycompany.t2poo.view;

import com.mycompany.t2poo.model.Matricula;
import com.mycompany.t2poo.service.MatriculaService;
import com.mycompany.t2poo.service.NegocioException;
import io.javalin.http.Context;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class MatriculaController {

    private static final MatriculaService service = new MatriculaService();

    // Formatos do JSON que o cliente envia
    public static class MatriculaRequest {
        public int idAluno;
        public int idTurma;
    }

    public static class NotasRequest {
        public BigDecimal n1;
        public BigDecimal n2;
        public int faltas;
    }

    public static class ExameRequest {
        public BigDecimal exame;
    }

    // POST /api/matriculas      corpo: {"idAluno": 7, "idTurma": 4}
    public static void matricular(Context ctx) {
        try {
            MatriculaRequest req = ctx.bodyAsClass(MatriculaRequest.class);
            Matricula m = service.matricular(req.idAluno, req.idTurma);
            ctx.status(201).json(paraMapa(m));
        } catch (NegocioException e) {
            erro(ctx, e.getMessage());
        }
    }

    // GET /api/matriculas/{id}
    public static void buscar(Context ctx) {
        try {
            ctx.json(paraMapa(service.buscar(lerId(ctx, "id"))));
        } catch (NegocioException e) {
            erro(ctx, e.getMessage());
        }
    }

    // PUT /api/matriculas/{id}/notas   corpo: {"n1": 5, "n2": 6, "faltas": 2}
    public static void lancarNotas(Context ctx) {
        try {
            int id = lerId(ctx, "id");
            NotasRequest req = ctx.bodyAsClass(NotasRequest.class);
            ctx.json(paraMapa(service.lancarNotas(id, req.n1, req.n2, req.faltas)));
        } catch (NegocioException e) {
            erro(ctx, e.getMessage());
        }
    }

    // PUT /api/matriculas/{id}/exame   corpo: {"exame": 6}
    public static void lancarExame(Context ctx) {
        try {
            int id = lerId(ctx, "id");
            ExameRequest req = ctx.bodyAsClass(ExameRequest.class);
            ctx.json(paraMapa(service.lancarExame(id, req.exame)));
        } catch (NegocioException e) {
            erro(ctx, e.getMessage());
        }
    }

    // GET /api/alunos/{idAluno}/historico
    public static void historico(Context ctx) {
        try {
            List<Map<String, Object>> resposta = new ArrayList<>();
            for (Matricula m : service.historico(lerId(ctx, "idAluno"))) {
                resposta.add(paraMapa(m));
            }
            ctx.json(resposta);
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

    private static Map<String, Object> paraMapa(Matricula m) {
        Map<String, Object> mapa = new LinkedHashMap<>();
        if (m.getIdMatricula() > 0) {
            mapa.put("id", m.getIdMatricula());
            mapa.put("idTurma", m.getIdTurma());
            mapa.put("dataMatricula", String.valueOf(m.getDataMatricula()));
        }
        mapa.put("idAluno", m.getIdAluno());
        if (m.getDisciplina() != null) {
            mapa.put("disciplina", m.getDisciplina());
            mapa.put("semestre", m.getSemestre());
        }
        mapa.put("n1", m.getN1());
        mapa.put("n2", m.getN2());
        mapa.put("exame", m.getExame());
        mapa.put("faltas", m.getFaltas());
        mapa.put("mediaFinal", m.getMediaFinal());
        mapa.put("situacao", m.getSituacao());
        return mapa;
    }

    private static void erro(Context ctx, String mensagem) {
        ctx.status(400).json(Map.of("erro", mensagem));
    }
}