package com.prode.tetrapak.repository;

import com.prode.tetrapak.entity.UsuarioHabilitado;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioHabilitadoRepository extends JpaRepository<UsuarioHabilitado, Long> {

    Optional<UsuarioHabilitado> findByNroLegajoAndEmail(String nroLegajo, String email);

    boolean existsByNroLegajo(String nroLegajo);
}
