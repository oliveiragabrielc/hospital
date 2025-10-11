package com.fiap.hospital.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.fiap.hospital.model.Categoria;
import com.fiap.hospital.model.Consulta;
import com.fiap.hospital.model.Usuario;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByNome(String nome);

    @Query("SELECT u FROM Usuario u WHERE u.papel.categoria = :categoria")
    List<Usuario> findByCategoriaPapel(@Param("categoria") Categoria categoria);

    @Query("SELECT u FROM Usuario u JOIN u.papel p WHERE p.categoria = :categoria")
    List<Usuario> findUsuariosByPapelCategoria(@Param("categoria") Categoria categoria);


}
