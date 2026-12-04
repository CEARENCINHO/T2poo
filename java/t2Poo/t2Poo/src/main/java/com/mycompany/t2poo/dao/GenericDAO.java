/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.t2poo.dao;

import java.sql.SQLException;
import java.util.List;

/**
 *
 * @author johnm
 */


public interface GenericDAO<T> {

    void inserir(T obj) throws SQLException;

    void atualizar(T obj) throws SQLException;

    void excluir(int id) throws SQLException;

    T buscarPorId(int id) throws SQLException;

    List<T> listarTodos() throws SQLException;
}