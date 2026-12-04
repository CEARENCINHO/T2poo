package com.mycompany.t2poo.view;

import com.mycompany.t2poo.service.NegocioException;
import com.mycompany.t2poo.service.RelatorioService;
import io.javalin.http.Context;
import java.util.Map;

public class RelatorioController {

    private static final RelatorioService service = new RelatorioService();

    // GET /api/relatorios/lotacao
    public static void lotacao(Context ctx) {
        try {
            ctx.json(service.lotacaoTurmas());
        } catch (NegocioException e) {
            erro(ctx, e.getMessage());
        }
    }

    // GET /api/relatorios/desempenho
    public static void desempenho(Context ctx) {
        try {
            ctx.json(service.desempenhoTurmas());
        } catch (NegocioException e) {
            erro(ctx, e.getMessage());
        }
    }

    // GET /api/relatorios/boletim/{idAluno}
    public static void boletim(Context ctx) {
        try {
            int idAluno = Integer.parseInt(ctx.pathParam("idAluno"));
            ctx.json(service.boletim(idAluno));
        } catch (NumberFormatException e) {
            erro(ctx, "Id de aluno invalido.");
        } catch (NegocioException e) {
            erro(ctx, e.getMessage());
        }
    }

    private static void erro(Context ctx, String mensagem) {
        ctx.status(400).json(Map.of("erro", mensagem));
    }
}