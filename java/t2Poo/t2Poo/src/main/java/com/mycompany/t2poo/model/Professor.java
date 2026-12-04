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
public class Professor extends Pessoa{
    private int idProfessor;
    private String titulacao;
    private LocalDate dataAdmissao;
    
    
    
    public int getIdProfessor(){
        return idProfessor;
    }
    public void setIdProfessor(int idProfessor){
        this.idProfessor = idProfessor;
    }
    
    
    
    public String getTitulacao(){
        return titulacao;
    }
    public void setTitulacao(String titulacao){
        this.titulacao = titulacao;
    }
    
    
    
    public LocalDate getDataAdmissao(){
        return dataAdmissao;
    }
    public void setDataAdmissao(LocalDate dataAdmissao){
        this.dataAdmissao = dataAdmissao;
    }
    
    
    
    @Override
    public String getIdentificacao(){
        return titulacao + " " + getNome();
    }
    
}
