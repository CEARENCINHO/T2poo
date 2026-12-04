package com.mycompany.t2poo.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Matricula {

    private int idMatricula;
    private int idAluno;
    private int idTurma;
    private LocalDate dataMatricula;
    private BigDecimal n1;
    private BigDecimal n2;
    private BigDecimal exame;
    private int faltas;
    private BigDecimal mediaFinal;
    private String situacao;

    // Campos extras, usados so no historico (vem da vw_boletim)
    private String disciplina;
    private String semestre;

    public int getIdMatricula() { return idMatricula; }
    public void setIdMatricula(int idMatricula) { this.idMatricula = idMatricula; }

    public int getIdAluno() { return idAluno; }
    public void setIdAluno(int idAluno) { this.idAluno = idAluno; }

    public int getIdTurma() { return idTurma; }
    public void setIdTurma(int idTurma) { this.idTurma = idTurma; }

    public LocalDate getDataMatricula() { return dataMatricula; }
    public void setDataMatricula(LocalDate dataMatricula) { this.dataMatricula = dataMatricula; }

    public BigDecimal getN1() { return n1; }
    public void setN1(BigDecimal n1) { this.n1 = n1; }

    public BigDecimal getN2() { return n2; }
    public void setN2(BigDecimal n2) { this.n2 = n2; }

    public BigDecimal getExame() { return exame; }
    public void setExame(BigDecimal exame) { this.exame = exame; }

    public int getFaltas() { return faltas; }
    public void setFaltas(int faltas) { this.faltas = faltas; }

    public BigDecimal getMediaFinal() { return mediaFinal; }
    public void setMediaFinal(BigDecimal mediaFinal) { this.mediaFinal = mediaFinal; }

    public String getSituacao() { return situacao; }
    public void setSituacao(String situacao) { this.situacao = situacao; }

    public String getDisciplina() { return disciplina; }
    public void setDisciplina(String disciplina) { this.disciplina = disciplina; }

    public String getSemestre() { return semestre; }
    public void setSemestre(String semestre) { this.semestre = semestre; }
}