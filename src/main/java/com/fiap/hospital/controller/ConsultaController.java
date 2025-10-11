package com.fiap.hospital.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fiap.hospital.controller.record.AgendarConsulta;
import com.fiap.hospital.controller.record.CancelarConsulta;
import com.fiap.hospital.controller.record.EditarConsulta;
import com.fiap.hospital.model.Consulta;
import com.fiap.hospital.service.ConsultaService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/agendamentos")
@Tag(name = "Agendamentos", description = "API para gerenciamento de consultas médicas")
@SecurityRequirement(name = "basicAuth")
public class ConsultaController {

    private final ConsultaService consultaService;

    public ConsultaController(ConsultaService consultaService) {
        this.consultaService = consultaService;
    }

    @PostMapping("/agendar")
    @Operation(
        summary = "Agendar nova consulta",
        description = "Permite que enfermeiros agendem uma nova consulta. Requer 3 usuários: médico, enfermeiro e paciente."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Consulta agendada com sucesso"),
        @ApiResponse(responseCode = "400", description = "Dados inválidos ou horário indisponível"),
        @ApiResponse(responseCode = "401", description = "Não autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado - apenas enfermeiros")
    })
    public ResponseEntity<Consulta> agendar(
            @Valid @RequestBody AgendarConsulta agendamento) {
        try {
            Consulta consulta = consultaService.agendar(agendamento);
            return ResponseEntity.status(HttpStatus.CREATED).body(consulta);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
    }

    @PutMapping("/editar")
    @Operation(
        summary = "Editar consulta existente",
        description = "Permite que médicos editem o horário de uma consulta agendada."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Consulta editada com sucesso"),
        @ApiResponse(responseCode = "400", description = "Consulta não encontrada"),
        @ApiResponse(responseCode = "401", description = "Não autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado - apenas médicos")
    })
    public ResponseEntity<Consulta> editar(
            @Valid @RequestBody EditarConsulta consultaAtualizada) {
        try {
            Consulta consulta = consultaService.editar(consultaAtualizada);
            return ResponseEntity.ok(consulta);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
    }

    @PutMapping("/cancelar")
    @Operation(
        summary = "Cancelar consulta",
        description = "Permite que médicos e enfermeiros cancelem uma consulta agendada."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Consulta cancelada com sucesso"),
        @ApiResponse(responseCode = "400", description = "Consulta não encontrada"),
        @ApiResponse(responseCode = "401", description = "Não autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado - apenas médicos e enfermeiros")
    })
    public ResponseEntity<Consulta> cancelar(
            @Valid @RequestBody CancelarConsulta consultaCancelada) {
        try {
            Consulta consulta = consultaService.cancelar(consultaCancelada);
            return ResponseEntity.ok(consulta);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
    }

    @GetMapping("/historico")
    @Operation(
        summary = "Listar histórico de consultas",
        description = "Lista todas as consultas. Médicos e enfermeiros veem todas; pacientes veem apenas as suas."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista de consultas retornada com sucesso"),
        @ApiResponse(responseCode = "401", description = "Não autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado")
    })
    public ResponseEntity<List<Consulta>> historico() {
        try {
            List<Consulta> consultas = consultaService.minhasConsultas();
            return ResponseEntity.ok(consultas);
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
    }

    @GetMapping("/todas")
    @Operation(
        summary = "Listar todas as consultas",
        description = "Lista todas as consultas do sistema. Apenas médicos e enfermeiros."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista de consultas retornada com sucesso"),
        @ApiResponse(responseCode = "401", description = "Não autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado - apenas médicos e enfermeiros")
    })
    public ResponseEntity<List<Consulta>> listarTodas() {
        try {
            List<Consulta> consultas = consultaService.listarTodas();
            return ResponseEntity.ok(consultas);
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
    }

    @GetMapping("/futuras")
    @Operation(
        summary = "Listar consultas futuras",
        description = "Lista apenas consultas agendadas para datas futuras. Apenas médicos e enfermeiros."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista de consultas futuras retornada com sucesso"),
        @ApiResponse(responseCode = "401", description = "Não autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado - apenas médicos e enfermeiros")
    })
    public ResponseEntity<List<Consulta>> listarConsultasFuturas() {
        try {
            List<Consulta> consultas = consultaService.listarConsultasFuturas();
            return ResponseEntity.ok(consultas);
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
    }

    @GetMapping("/paciente/{pacienteId}")
    @Operation(
        summary = "Listar consultas por paciente",
        description = "Lista consultas de um paciente específico. Médicos e enfermeiros veem qualquer paciente; pacientes veem apenas as próprias."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista de consultas do paciente retornada com sucesso"),
        @ApiResponse(responseCode = "401", description = "Não autenticado"),
        @ApiResponse(responseCode = "403", description = "Acesso negado - paciente só pode ver suas próprias consultas")
    })
    public ResponseEntity<List<Consulta>> listarPorPaciente(
            @Parameter(description = "ID do paciente", required = true)
            @PathVariable Long pacienteId) {
        try {
            List<Consulta> consultas = consultaService.listarPorPaciente(pacienteId);
            return ResponseEntity.ok(consultas);
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
    }

    @GetMapping("/minhas")
    @Operation(
        summary = "Minhas consultas",
        description = "Lista todas as consultas do usuário autenticado (médico, enfermeiro ou paciente)."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista de consultas do usuário retornada com sucesso"),
        @ApiResponse(responseCode = "401", description = "Não autenticado")
    })
    public ResponseEntity<List<Consulta>> minhasConsultas() {
        try {
            List<Consulta> consultas = consultaService.minhasConsultas();
            return ResponseEntity.ok(consultas);
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
    }
}