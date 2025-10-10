package com.fiap.hospital.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fiap.hospital.controller.record.AgendarConsulta;
import com.fiap.hospital.controller.record.CancelarConsulta;
import com.fiap.hospital.controller.record.EditarConsulta;
import com.fiap.hospital.model.Agenda;
import com.fiap.hospital.model.Consulta;
import com.fiap.hospital.model.EstadoAgendamento;
import com.fiap.hospital.model.Medico;
import com.fiap.hospital.repository.AgendaRepository;
import com.fiap.hospital.repository.ConsultaRepository;
import com.fiap.hospital.repository.MedicoRepository;
import com.fiap.hospital.repository.PacienteRepository;

import jakarta.transaction.Transactional;

@Service
public class ConsultaService {

    private ConsultaRepository consultaRepository;
    private MedicoRepository medicoRepository;
    private PacienteRepository pacienteRepository;
    private AgendaRepository agendaRepository;

    @Autowired
    public ConsultaService(ConsultaRepository consultaRepository, MedicoRepository medicoRepository,
            PacienteRepository pacienteRepository, AgendaRepository agendaRepository) {
        this.consultaRepository = consultaRepository;
        this.medicoRepository = medicoRepository;
        this.pacienteRepository = pacienteRepository;
        this.agendaRepository = agendaRepository;
    }

    @Transactional
    public void agendar(AgendarConsulta agendamento) {

        verificarConsulta(agendamento.medicoId(), agendamento.pacienteId(), agendamento.horarioConsulta());

        var medicoAtendente = medicoRepository.findById(agendamento.medicoId()).orElseThrow();

        var pacienteAtendido = pacienteRepository.findById(agendamento.pacienteId()).orElseThrow();

        Consulta consulta = consultaRepository
                .save(new Consulta(null, medicoAtendente.getAgenda(), pacienteAtendido, agendamento.horarioConsulta(),
                        EstadoAgendamento.AGENDADO));

        List<Consulta> lista = new ArrayList<>();

        lista.add(consulta);

        medicoAtendente.getAgenda().setConsulta(lista);

        agendaRepository.save(medicoAtendente.getAgenda());

    }

    @Transactional
    public void editar(EditarConsulta consultaAtualizada) {
        Consulta consulta = consultaRepository.findById(consultaAtualizada.consultaId())
                .orElseThrow(() -> new IllegalArgumentException("Consulta não Encontrada."));
        consulta.setDataHora(consultaAtualizada.horarioConsulta());
        consultaRepository.save(consulta);
    }

    @Transactional
    public void cancelar(CancelarConsulta consultaCancelada) {
        Consulta consulta = consultaRepository.findById(consultaCancelada.consultaId())
                .orElseThrow(() -> new IllegalArgumentException("Consulta não Encontrada."));
        if (consulta.getEstadoAgendamento().equals(EstadoAgendamento.AGENDADO)) {
            consulta.setEstadoAgendamento(EstadoAgendamento.CANCELADO);
        }
        consultaRepository.save(consulta);
    }

    public boolean verificarConsulta(Long medicoId, Long pacienteId, LocalDateTime horarioMarcacao) {

        Medico medico = medicoRepository.findById(medicoId)
                .orElseThrow(() -> new IllegalArgumentException("Médico não encontrado."));

        Long horarioVago = 0L;

        if (medico.getAgenda() == null) {
            Agenda agenda = new Agenda(null, medico, null);
            medico.setAgenda(agenda);
            agendaRepository.save(agenda);
            medicoRepository.save(medico);
        }
        if (medico.getAgenda().getConsulta() != null) {
            horarioVago = medico.getAgenda().getConsulta()
                    .stream()
                    .filter(cosulta -> cosulta.getDataHora().isEqual(horarioMarcacao))
                    .filter(consulta -> consulta.getEstadoAgendamento().equals(EstadoAgendamento.AGENDADO))
                    .count();
        }
        pacienteRepository.findById(pacienteId)
                .orElseThrow(() -> new IllegalArgumentException("Paciente não encontrado."));
        if (horarioVago != 0) {
            throw new IllegalArgumentException("Horário Não disponível.");
        }
        return true;
    }

}
