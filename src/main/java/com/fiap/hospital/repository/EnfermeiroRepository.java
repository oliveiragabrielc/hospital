package com.fiap.hospital.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.fiap.hospital.model.Enfermeiro;

@Repository
public interface EnfermeiroRepository extends JpaRepository<Enfermeiro, Long> {
    
}
