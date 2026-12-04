package com.mycompany.t2poo;

import com.mycompany.t2poo.view.AlunoController;
import com.mycompany.t2poo.view.CursoController;
import com.mycompany.t2poo.view.DisciplinaController;
import com.mycompany.t2poo.view.MatriculaController;
import com.mycompany.t2poo.view.ProfessorController;
import com.mycompany.t2poo.view.RelatorioController;
import com.mycompany.t2poo.view.TurmaController;
import io.javalin.Javalin;

public class T2Poo {
    public static void main(String[] args) {
        Javalin app = Javalin.create(config -> {
            config.routes.get("/", ctx -> ctx.result("SGA no ar!"));

            config.routes.get("/api/cursos", CursoController::listar);
            config.routes.get("/api/cursos/{id}", CursoController::buscar);
            config.routes.post("/api/cursos", CursoController::cadastrar);
            config.routes.put("/api/cursos/{id}", CursoController::atualizar);
            config.routes.delete("/api/cursos/{id}", CursoController::excluir);

            config.routes.get("/api/disciplinas", DisciplinaController::listar);
            config.routes.get("/api/disciplinas/{id}", DisciplinaController::buscar);
            config.routes.post("/api/disciplinas", DisciplinaController::cadastrar);
            config.routes.put("/api/disciplinas/{id}", DisciplinaController::atualizar);
            config.routes.delete("/api/disciplinas/{id}", DisciplinaController::excluir);
            config.routes.post("/api/disciplinas/{id}/pre-requisitos", DisciplinaController::adicionarPreRequisito);
            config.routes.delete("/api/disciplinas/{id}/pre-requisitos/{idRequisito}", DisciplinaController::removerPreRequisito);

            config.routes.get("/api/professores", ProfessorController::listar);
            config.routes.get("/api/professores/{id}", ProfessorController::buscar);
            config.routes.post("/api/professores", ProfessorController::cadastrar);
            config.routes.put("/api/professores/{id}", ProfessorController::atualizar);
            config.routes.delete("/api/professores/{id}", ProfessorController::excluir);

            config.routes.get("/api/turmas", TurmaController::listar);
            config.routes.get("/api/turmas/{id}", TurmaController::buscar);
            config.routes.post("/api/turmas", TurmaController::cadastrar);
            config.routes.put("/api/turmas/{id}", TurmaController::atualizar);
            config.routes.delete("/api/turmas/{id}", TurmaController::excluir);

            config.routes.get("/api/alunos", AlunoController::listar);
            config.routes.get("/api/alunos/{id}", AlunoController::buscar);
            config.routes.post("/api/alunos", AlunoController::cadastrar);
            config.routes.put("/api/alunos/{id}", AlunoController::atualizar);
            config.routes.put("/api/alunos/{id}/status", AlunoController::alterarStatus);
            config.routes.delete("/api/alunos/{id}", AlunoController::excluir);
            config.routes.get("/api/alunos/{idAluno}/historico", MatriculaController::historico);

            config.routes.post("/api/matriculas", MatriculaController::matricular);
            config.routes.get("/api/matriculas/{id}", MatriculaController::buscar);
            config.routes.put("/api/matriculas/{id}/notas", MatriculaController::lancarNotas);
            config.routes.put("/api/matriculas/{id}/exame", MatriculaController::lancarExame);

            config.routes.get("/api/relatorios/lotacao", RelatorioController::lotacao);
            config.routes.get("/api/relatorios/desempenho", RelatorioController::desempenho);
            config.routes.get("/api/relatorios/boletim/{idAluno}", RelatorioController::boletim);
        });
        app.start(7070);
        System.out.println("Servidor em http://localhost:7070");
    }
}