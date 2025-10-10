package com.fiap.hospital.controller.record;

import java.time.LocalDateTime;

public record AgendarConsulta(Long medicoId,
        Long pacienteId,
        LocalDateTime horarioConsulta) {

}
