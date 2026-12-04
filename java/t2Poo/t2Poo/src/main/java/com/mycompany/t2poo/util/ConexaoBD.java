/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.t2poo.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class ConexaoBD {

    private static final Properties props = new Properties();

    static {
        try (InputStream in = ConexaoBD.class.getResourceAsStream("/db.properties")) {
            props.load(in);
        } catch (IOException | NullPointerException e) {
            throw new ExceptionInInitializerError("Não foi possível ler db.properties");
        }
    }

    private ConexaoBD() {}

    public static Connection getConexao() throws SQLException {
        return DriverManager.getConnection(
                props.getProperty("db.url"),
                props.getProperty("db.user"),
                props.getProperty("db.password"));
    }
}