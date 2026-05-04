package com.prode.tetrapak.repository;

import com.prode.tetrapak.entity.Podio;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface PodioRepository extends JpaRepository<Podio, Long> {
    Optional<Podio> findByUsuarioId(Long usuarioId);
}
