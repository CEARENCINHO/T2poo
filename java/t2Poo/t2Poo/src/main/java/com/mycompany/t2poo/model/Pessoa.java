/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.t2poo.model;

/**
 *
 * @author johnm
 */
public abstract class Pessoa {
    private String nome;
    private String cpf;
    private String email;
    
    public String getNome(){
        return nome;
    }
    public void setNome(String nome){
        if (nome == null || nome.isBlank()){
            throw new IllegalArgumentException("Esse atributo não pode ser vazio!");
        }
        this.nome = nome.trim();
    }
        
    
    
    public String getCPF(){
        return cpf;
    }
    public void setCPF(String cpf){
        if (cpf == null || !cpf.matches("\\d{11}")){
            throw new IllegalArgumentException("Esse atributo não pode ser vazio!");
        }
        this.cpf = cpf;
    }
    
    
    
    public String getEmail(){
        return email;
    }
    public void setEmail(String email){
        if (email == null || !email.contains("@")){
            throw new IllegalArgumentException("Esse atributo não pode ser vazio!");
        }
        this.email = email;
    }
    
    public abstract String getIdentificacao();
}
    
