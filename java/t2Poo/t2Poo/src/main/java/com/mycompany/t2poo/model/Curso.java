package com.mycompany.t2poo.model;

public class Curso {

    private int idCurso;
    private String nome;
    private int cargaHorariaTotal;
    private String turno;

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
            throw new IllegalArgumentException("O nome do curso nao pode ser vazio.");
        }
        this.nome = nome.trim();
    }

    public int getCargaHorariaTotal() {
        return cargaHorariaTotal;
    }

    public void setCargaHorariaTotal(int cargaHorariaTotal) {
        if (cargaHorariaTotal <= 0) {
            throw new IllegalArgumentException("A carga horaria deve ser maior que zero.");
        }
        this.cargaHorariaTotal = cargaHorariaTotal;
    }

    public String getTurno() {
        return turno;
    }

    public void setTurno(String turno) {
        if (!"Matutino".equals(turno) && !"Vespertino".equals(turno) && !"Noturno".equals(turno)) {
            throw new IllegalArgumentException("Turno deve ser Matutino, Vespertino ou Noturno.");
        }
        this.turno = turno;
    }
}