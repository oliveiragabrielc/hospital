package com.fiap.hospital.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.fiap.hospital.configuration.CustomUserDetails;
import com.fiap.hospital.controller.record.AgendarConsulta;
import com.fiap.hospital.controller.record.CancelarConsulta;
import com.fiap.hospital.controller.record.EditarConsulta;
import com.fiap.hospital.model.Categoria;
import com.fiap.hospital.model.Consulta;
import com.fiap.hospital.model.EstadoConsulta;
import com.fiap.hospital.model.Usuario;
import com.fiap.hospital.repository.ConsultaRepository;
import com.fiap.hospital.repository.UsuarioRepository;

import jakarta.transaction.Transactional;

@Service
public class ConsultaService {

    private UsuarioRepository usuarioRepository;
    private ConsultaRepository consultaRepository;

    public ConsultaService(UsuarioRepository usuarioRepository, ConsultaRepository consultaRepository) {
        this.usuarioRepository = usuarioRepository;
        this.consultaRepository = consultaRepository;
    }

    @Transactional
    public Consulta agendar(AgendarConsulta agendamento) {

        validarAcessoMedicoOuEnfermeiro();

        List<Usuario> usuarios = usuarioRepository.findAllById(agendamento.usuarioIds());

        if (usuarios.size() != 3) {
            throw new IllegalArgumentException("Alguns usuários não foram encontrados");
        }
        Usuario medico = usuarios.stream().filter(u -> u.getCategoria() == Categoria.MEDICO).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Medico não encontrado"));
        horarioDisponivel(medico.getId(),
                agendamento.horarioConsulta());

        Consulta consulta = new Consulta();
        consulta.setUsuarios(usuarios);
        consulta.setData(agendamento.horarioConsulta());
        consulta.setStatus(EstadoConsulta.AGENDADA);

        Consulta consultaSalva = consultaRepository.save(consulta);

        return consultaSalva;
    }

    @Transactional
    public Consulta editar(EditarConsulta consultaAtualizada) {
        Consulta consulta = consultaRepository.findById(consultaAtualizada.consultaId())
                .orElseThrow(() -> new IllegalArgumentException("Consulta não Encontrada."));
        consulta.setData(consultaAtualizada.horarioConsulta());
        return consultaRepository.save(consulta);
    }

    @Transactional
    public Consulta cancelar(CancelarConsulta consultaCancelada) {
        Consulta consulta = consultaRepository.findById(consultaCancelada.consultaId())
                .orElseThrow(() -> new IllegalArgumentException("Consulta não Encontrada."));
        if (consulta.getStatus().equals(EstadoConsulta.AGENDADA)) {
            consulta.setStatus(EstadoConsulta.CANCELADA);
        }
        return consultaRepository.save(consulta);
    }

    public List<Consulta> listarTodas() {
        validarAcessoMedicoOuEnfermeiro();
        return consultaRepository.findAll();
    }

    public List<Consulta> listarConsultasFuturas() {
        validarAcessoMedicoOuEnfermeiro();
        return consultaRepository.findConsultasFuturas(LocalDateTime.now());
    }

    public List<Consulta> listarPorPaciente(Long pacienteId) {
        CustomUserDetails userDetails = recuperarUsuarioAutenticado();
        Categoria tipoPapel = userDetails.getUsuario().getCategoria();

        if (tipoPapel == Categoria.PACIENTE && !userDetails.getUserId().equals(pacienteId)) {
            throw new AccessDeniedException("Você só pode visualizar suas próprias consultas");
        }

        return consultaRepository.findByPacienteId(pacienteId);
    }

    public List<Consulta> minhasConsultas() {
        CustomUserDetails userDetails = recuperarUsuarioAutenticado();
        return consultaRepository.findByUsuarioId(userDetails.getUserId());
    }

    private boolean horarioDisponivel(Long medicoId, LocalDateTime horarioMarcacao) {

        int horarioVago = consultaRepository.procurarHorarioAgendado(horarioMarcacao, medicoId).size();
        if (horarioVago != 0) {
            throw new IllegalArgumentException("Horário Não disponível.");
        }
        return true;
    }

    private CustomUserDetails recuperarUsuarioAutenticado() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof CustomUserDetails) {
            return (CustomUserDetails) principal;
        }
        throw new AccessDeniedException("Usuário não autenticado");
    }

    private void validarAcessoMedicoOuEnfermeiro() {
        CustomUserDetails userDetails = recuperarUsuarioAutenticado();
        Categoria tipoPapel = userDetails.getUsuario().getCategoria();

        if (tipoPapel != Categoria.MEDICO && tipoPapel != Categoria.ENFERMEIRO) {
            throw new AccessDeniedException("Acesso negado. Apenas médicos e enfermeiros podem realizar esta ação");
        }
    }

}