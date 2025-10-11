package com.fiap.hospital.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.fiap.hospital.model.Consulta;
import com.fiap.hospital.model.Usuario;

@Repository
public interface ConsultaRepository extends JpaRepository<Consulta, Long> {
    
    @Query("SELECT c FROM Consulta c JOIN c.usuarios u WHERE u.id = :usuarioId")
    List<Consulta> findByUsuarioId(@Param("usuarioId") Long usuarioId);

    @Query("SELECT c FROM Consulta c JOIN c.usuarios u WHERE c.data = :horario AND u.id = :medico")
    List<Usuario> procurarHorarioAgendado(@Param("horario") LocalDateTime horario, @Param("medico") Long medico);

    @Query("SELECT c FROM Consulta c JOIN c.usuarios u WHERE u.id = :pacienteId AND u.papel.categoria = 'PACIENTE'")
    List<Consulta> findByPacienteId(@Param("pacienteId") Long pacienteId);

    @Query("SELECT c FROM Consulta c WHERE c.data >= :dataAtual ORDER BY c.data ASC")
    List<Consulta> findConsultasFuturas(@Param("dataAtual") LocalDateTime dataAtual);
}
