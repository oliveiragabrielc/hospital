package com.fiap.hospital.model;

public enum EstadoConsulta {

    AGENDADA("Agendada"),
    CONFIRMADA("Confirmada"),
    CANCELADA("Cancelada"),
    REALIZADA("Realizada");

    private final String descricao;

    EstadoConsulta(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
