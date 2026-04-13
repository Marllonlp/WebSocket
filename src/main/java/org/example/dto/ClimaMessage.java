package org.example.dto;

public record ClimaMessage(
        String cidade,
        double temperatura,
        String descricao,
        String horario
) {
}