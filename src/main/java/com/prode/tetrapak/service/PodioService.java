package com.prode.tetrapak.service;

import com.prode.tetrapak.entity.Podio;
import com.prode.tetrapak.entity.Usuario;
import com.prode.tetrapak.repository.PodioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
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
        Podio podio = podioRepository.findByUsuarioId(usuario.getId()).orElseGet(Podio::new);
        boolean esNuevo = podio.getId() == null;
        podio.setUsuario(usuario);
        podio.setPrimerEquipoId(primero);
        podio.setSegundoEquipoId(segundo);
        podio.setTercerEquipoId(tercero);
        // Si el usuario modifica su podio antes del cierre, se vuelve a evaluar contra el resultado real vigente.
        podio.setPuntosOtorgados(null);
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

    /**
     * Evalúa (y reevalúa) todos los podios contra el resultado real vigente del torneo.
     * Puntuación: 1º = 10 pts, 2º = 6 pts, 3º = 3 pts.
     *
     * @return cantidad de podios recalculados
     */
    @Transactional
    public int evaluarPodios(Long equipoPrimero, Long equipoSegundo, Long equipoTercero) {
        List<Podio> podios = podioRepository.findAll();
        if (podios.isEmpty()) {
            log.debug("Sin podios para evaluar");
            return 0;
        }

        for (Podio podio : podios) {
            int pts = 0;
            if (equipoPrimero != null && equipoPrimero.equals(podio.getPrimerEquipoId()))  pts += 10;
            if (equipoSegundo != null && equipoSegundo.equals(podio.getSegundoEquipoId())) pts += 6;
            if (equipoTercero != null && equipoTercero.equals(podio.getTercerEquipoId()))  pts += 3;
            podio.setPuntosOtorgados(pts);
        }

        podioRepository.saveAll(podios);
        log.info("Podios recalculados — {} usuarios, 1º={}, 2º={}, 3º={}",
                podios.size(), equipoPrimero, equipoSegundo, equipoTercero);
        return podios.size();
    }
}
