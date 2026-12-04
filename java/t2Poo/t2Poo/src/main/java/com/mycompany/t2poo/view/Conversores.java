package com.mycompany.t2poo.view;

import com.mycompany.t2poo.service.NegocioException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class Conversores {

    private Conversores() {
    }

    public static LocalDate lerData(String texto, String campo) throws NegocioException {
        if (texto == null || texto.isBlank()) {
            throw new NegocioException("Informe " + campo + " no formato AAAA-MM-DD.");
        }
        try {
            return LocalDate.parse(texto.trim());
        } catch (DateTimeParseException e) {
            throw new NegocioException("Data invalida em " + campo + ". Use o formato AAAA-MM-DD.");
        }
    }
}