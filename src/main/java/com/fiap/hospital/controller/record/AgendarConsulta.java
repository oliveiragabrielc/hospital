package com.fiap.hospital.controller.record;

import java.time.LocalDateTime;
import java.util.List;

public record AgendarConsulta(List<Long> usuarioIds,
        LocalDateTime horarioConsulta) {

}
