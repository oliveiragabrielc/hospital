package com.fiap.hospital.controller;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fiap.hospital.controller.record.AgendarConsulta;
import com.fiap.hospital.controller.record.CancelarConsulta;
import com.fiap.hospital.controller.record.EditarConsulta;
import com.fiap.hospital.service.ConsultaService;

@RestController
@RequestMapping("/agendamentos")
public class ConsultaController {

    public ConsultaService consultaService;

    public ConsultaController(ConsultaService consultaService) {
        this.consultaService = consultaService;
    }

    @PostMapping("/agendar")
    public void agendar(@RequestBody AgendarConsulta agendamento) {
        consultaService.agendar(agendamento);
    }

    @PutMapping("/editar")
    public void editar(EditarConsulta consulta) {
        consultaService.editar(consulta);

    }

    @DeleteMapping("/cancelar")
    public void deletar(CancelarConsulta consulta) {
        consultaService.cancelar(consulta);
    }
}
