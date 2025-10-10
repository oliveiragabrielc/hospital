package com.fiap.hospital.model;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "consulta")
public class Consulta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "agenda_id")
    private Agenda agenda;

    @ManyToOne
    @JoinColumn(name = "paciente_id")
    private Paciente paciente;
    private LocalDateTime dataHora;
    private EstadoAgendamento estadoAgendamento;

    public Consulta() {
    }



    public Consulta(Long id, Agenda agenda, Paciente paciente, LocalDateTime dataHora,
            EstadoAgendamento estadoAgendamento) {
        this.id = id;
        this.agenda = agenda;
        this.paciente = paciente;
        this.dataHora = dataHora;
        this.estadoAgendamento = estadoAgendamento;
    }



    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Agenda getAgenda() {
        return agenda;
    }

    public void setAgenda(Agenda agenda) {
        this.agenda = agenda;
    }

    public Paciente getPaciente() {
        return paciente;
    }

    public void setPaciente(Paciente paciente) {
        this.paciente = paciente;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public void setDataHora(LocalDateTime dataHora) {
        this.dataHora = dataHora;
    }

    public EstadoAgendamento getEstadoAgendamento() {
        return estadoAgendamento;
    }

    public void setEstadoAgendamento(EstadoAgendamento estadoAgendamento) {
        this.estadoAgendamento = estadoAgendamento;
    }

    

}