package com.mycompany.t2poo.model;

public class Turma {

    private int idTurma;
    private int idDisciplina;
    private int idProfessor;
    private String semestre;
    private int vagas;
    private int totalAulas;

    public int getIdTurma() {
        return idTurma;
    }

    public void setIdTurma(int idTurma) {
        this.idTurma = idTurma;
    }

    public int getIdDisciplina() {
        return idDisciplina;
    }

    public void setIdDisciplina(int idDisciplina) {
        this.idDisciplina = idDisciplina;
    }

    public int getIdProfessor() {
        return idProfessor;
    }

    public void setIdProfessor(int idProfessor) {
        this.idProfessor = idProfessor;
    }

    public String getSemestre() {
        return semestre;
    }

    public void setSemestre(String semestre) {
        if (semestre == null || !semestre.matches("\\d{4}\\.[12]")) {
            throw new IllegalArgumentException("Semestre deve ter o formato 2026.1 ou 2026.2.");
        }
        this.semestre = semestre;
    }

    public int getVagas() {
        return vagas;
    }

    public void setVagas(int vagas) {
        if (vagas <= 0) {
            throw new IllegalArgumentException("O numero de vagas deve ser maior que zero.");
        }
        this.vagas = vagas;
    }

    public int getTotalAulas() {
        return totalAulas;
    }

    public void setTotalAulas(int totalAulas) {
        if (totalAulas <= 0) {
            throw new IllegalArgumentException("O total de aulas deve ser maior que zero.");
        }
        this.totalAulas = totalAulas;
    }
}