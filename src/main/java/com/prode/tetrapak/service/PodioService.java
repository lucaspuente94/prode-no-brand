package com.prode.tetrapak.service;

import com.prode.tetrapak.entity.Podio;
import com.prode.tetrapak.entity.Usuario;
import com.prode.tetrapak.repository.PodioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class PodioService {

    private static final Logger log = LoggerFactory.getLogger(PodioService.class);

    private final PodioRepository podioRepository;

    public PodioService(PodioRepository podioRepository) {
        this.podioRepository = podioRepository;
    }

    @Transactional
    public Podio guardarOActualizar(Usuario usuario, Long primero, Long segundo, Long tercero) {
        boolean esNuevo = podioRepository.findByUsuarioId(usuario.getId()).isEmpty();
        Podio podio = podioRepository.findByUsuarioId(usuario.getId()).orElseGet(Podio::new);
        podio.setUsuario(usuario);
        podio.setPrimerEquipoId(primero);
        podio.setSegundoEquipoId(segundo);
        podio.setTercerEquipoId(tercero);
        Podio guardado = podioRepository.save(podio);

        log.info("{} podio — usuarioId={}, 1º={}, 2º={}, 3º={}",
                esNuevo ? "Nuevo" : "Actualizado",
                usuario.getId(), primero, segundo, tercero);

        return guardado;
    }

    public Optional<Podio> obtenerPorUsuario(Long usuarioId) {
        Optional<Podio> podio = podioRepository.findByUsuarioId(usuarioId);
        log.debug("Podio consultado — usuarioId={}, existe={}", usuarioId, podio.isPresent());
        return podio;
    }
}
