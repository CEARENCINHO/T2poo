package com.mycompany.t2poo.model;

import java.util.ArrayList;
import java.util.List;

public class Disciplina {

    private int idDisciplina;
    private int idCurso;
    private String nome;
    private int cargaHoraria;
    private int periodo;
    private List<Integer> preRequisitos = new ArrayList<>();

    public int getIdDisciplina() {
        return idDisciplina;
    }

    public void setIdDisciplina(int idDisciplina) {
        this.idDisciplina = idDisciplina;
    }

    public int getIdCurso() {
        return idCurso;
    }

    public void setIdCurso(int idCurso) {
        this.idCurso = idCurso;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome da disciplina nao pode ser vazio.");
        }
        this.nome = nome.trim();
    }

    public int getCargaHoraria() {
        return cargaHoraria;
    }

    public void setCargaHoraria(int cargaHoraria) {
        if (cargaHoraria <= 0) {
            throw new IllegalArgumentException("A carga horaria deve ser maior que zero.");
        }
        this.cargaHoraria = cargaHoraria;
    }

    public int getPeriodo() {
        return periodo;
    }

    public void setPeriodo(int periodo) {
        if (periodo <= 0) {
            throw new IllegalArgumentException("O periodo deve ser maior que zero.");
        }
        this.periodo = periodo;
    }

    public List<Integer> getPreRequisitos() {
        return preRequisitos;
    }

    public void setPreRequisitos(List<Integer> preRequisitos) {
        this.preRequisitos = preRequisitos;
    }
}