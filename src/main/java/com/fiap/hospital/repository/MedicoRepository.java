package com.fiap.hospital.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.fiap.hospital.model.Medico;

@Repository
public interface MedicoRepository extends JpaRepository<Medico, Long> {
    
}
