package com.prode.tetrapak.repository;

import com.prode.tetrapak.entity.ConfiguracionPuntos;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ConfiguracionPuntosRepository extends JpaRepository<ConfiguracionPuntos, Long> {

    Optional<ConfiguracionPuntos> findByClave(String clave);
}
