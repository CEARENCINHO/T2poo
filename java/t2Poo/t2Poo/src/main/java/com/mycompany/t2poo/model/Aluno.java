/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.t2poo.model;
import java.time.LocalDate;
/**
 *
 * @author johnm
 */
public class Aluno extends Pessoa {
    private int idAluno;
    private String ra;
    private LocalDate dataNascimento;
    private int idCurso;
    private String status = "Ativo";
    
    public int getIDAluno(){
        return idAluno;
    }
    public void setIDAluno(int idAluno){
        this.idAluno = idAluno;
    }
    
    
    
    public String getRa(){
        return ra;
    }
    public void setRa(String ra){
        this.ra = ra;
    }
    
    
    
    public LocalDate getDataNascimento(){
        return dataNascimento;
    }
    public void setDataNascimento(LocalDate dataNascimento){
        this.dataNascimento = dataNascimento;
    }
    
    
    
    public int getIdCurso(){
        return idCurso;
    }
    public void setIdCurso(int idCurso){
        this.idCurso = idCurso;
    }
    
    
    
    public String getStatus(){
        return status;
    }
    public void setStatus(String status){
        if(!"Ativo".equals(status) && !"Trancado".equals(status) && !"Formado".equals(status)){
            throw new IllegalArgumentException("Status deve ser Ativo, Trancado ou Formado.");
        }
        this.status = status;
    }
    
    
    
    @Override
    public String getIdentificacao(){
        return "RA" + ra;
    }
}
