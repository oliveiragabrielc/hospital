package com.fiap.hospital.model;

public enum Categoria {
    MEDICO("Médico"),
    ENFERMEIRO("Enfermeiro"),
    PACIENTE("Paciente");

    private final String descricao;

    Categoria(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
