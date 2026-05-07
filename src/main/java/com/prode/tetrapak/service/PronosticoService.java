package com.prode.tetrapak.service;

import com.prode.tetrapak.dto.mundial.PartidoMundialDto;
import com.prode.tetrapak.dto.pronostico.PronosticoRequest;
import com.prode.tetrapak.dto.pronostico.PronosticoResponse;
import com.prode.tetrapak.entity.Pronostico;
import com.prode.tetrapak.entity.Usuario;
import com.prode.tetrapak.repository.ConfiguracionPuntosRepository;
import com.prode.tetrapak.repository.PronosticoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PronosticoService {

    private static final Logger log = LoggerFactory.getLogger(PronosticoService.class);

    // Defaults si no hay fila en la DB
    private static final int DEFAULT_EXACTO  = 5;
    private static final int DEFAULT_GANADOR = 2;
    private static final int DEFAULT_PENALES = 2;
    private static final int DEFAULT_FALLO   = 0;

    private final PronosticoRepository pronosticoRepository;
    private final ConfiguracionPuntosRepository configRepo;
    private final MundialApiService mundialApiService;

    public PronosticoService(PronosticoRepository pronosticoRepository,
                             ConfiguracionPuntosRepository configRepo,
                             MundialApiService mundialApiService) {
        this.pronosticoRepository = pronosticoRepository;
        this.configRepo = configRepo;
        this.mundialApiService = mundialApiService;
    }

    @Transactional
    public PronosticoResponse guardarOActualizar(Usuario usuario, PronosticoRequest req) {
        log.debug("Guardando pronóstico — usuarioId={}, partidoId={}, {}-{}",
                usuario.getId(), req.getPartidoId(), req.getGolesLocal(), req.getGolesVisitante());

        // Validación server-side: consulta el estado real del partido en la API del mundial
        if (partidoYaComenzo(req.getPartidoId())) {
            log.warn("Pronóstico rechazado — partido ya comenzó según API — usuarioId={}, partidoId={}",
                    usuario.getId(), req.getPartidoId());
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "El partido ya comenzó, no se puede cargar el pronóstico");
        }

        Pronostico pronostico = pronosticoRepository
                .findByUsuarioIdAndPartidoId(usuario.getId(), req.getPartidoId())
                .orElseGet(Pronostico::new);

        boolean esNuevo = pronostico.getId() == null;

        if (pronostico.getPuntosOtorgados() != null) {
            log.warn("Pronóstico rechazado — ya evaluado — usuarioId={}, partidoId={}",
                    usuario.getId(), req.getPartidoId());
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "El partido ya terminó y el pronóstico fue evaluado");
        }

        pronostico.setUsuario(usuario);
        pronostico.setPartidoId(req.getPartidoId());
        pronostico.setGolesLocal(req.getGolesLocal());
        pronostico.setGolesVisitante(req.getGolesVisitante());
        pronostico.setGanadorPenales(req.getGanadorPenales());
        if (req.getKickoffAt() != null && !req.getKickoffAt().isBlank()) {
            try {
                pronostico.setPartidoKickoffAt(OffsetDateTime.parse(req.getKickoffAt()));
            } catch (Exception ignored) {}
        }
        pronosticoRepository.save(pronostico);

        log.info("{} pronóstico — usuarioId={}, partidoId={}, resultado={}-{}, penales={}",
                esNuevo ? "Nuevo" : "Actualizado",
                usuario.getId(), req.getPartidoId(),
                req.getGolesLocal(), req.getGolesVisitante(),
                req.getGanadorPenales());

        return PronosticoResponse.from(pronostico);
    }

    public List<PronosticoResponse> obtenerMisPronosticos(Long usuarioId) {
        List<PronosticoResponse> lista = pronosticoRepository.findByUsuarioId(usuarioId).stream()
                .map(PronosticoResponse::from)
                .collect(Collectors.toList());
        log.debug("Pronósticos obtenidos — usuarioId={}, cantidad={}", usuarioId, lista.size());
        return lista;
    }

    /**
     * Evalúa todos los pronósticos pendientes de un partido finalizado.
     * Puntaje: EXACTO pts = resultado exacto, GANADOR pts = acertó ganador/empate,
     * +PENALES pts extra si acertó el ganador de penales. FALLO pts = falló.
     */
    @Transactional
    public int evaluarPartido(Long partidoId, int golesLocalReal, int golesVisitanteReal,
                              String ganadorPenalesReal) {
        List<Pronostico> pendientes = pronosticoRepository
                .findByPartidoIdAndPuntosOtorgadosIsNull(partidoId);

        if (pendientes.isEmpty()) {
            log.debug("Sin pronósticos pendientes para partidoId={}", partidoId);
            return 0;
        }

        int ptExacto  = puntos("EXACTO",  DEFAULT_EXACTO);
        int ptGanador = puntos("GANADOR", DEFAULT_GANADOR);
        int ptPenales = puntos("PENALES", DEFAULT_PENALES);
        int ptFallo   = puntos("FALLO",   DEFAULT_FALLO);

        for (Pronostico p : pendientes) {
            int pts = calcularPuntos(
                    p.getGolesLocal(), p.getGolesVisitante(),
                    golesLocalReal, golesVisitanteReal,
                    ptExacto, ptGanador, ptFallo);

            // Bonus por penales
            if (ganadorPenalesReal != null && p.getGanadorPenales() != null
                    && ganadorPenalesReal.equalsIgnoreCase(p.getGanadorPenales())) {
                pts += ptPenales;
            }

            p.setPuntosOtorgados(pts);
            p.setEvaluadoEn(java.time.LocalDateTime.now());
            log.debug("Evaluado — usuarioId={}, partidoId={}, pronóstico={}-{}, real={}-{}, penales={}, puntos={}",
                    p.getUsuario().getId(), partidoId,
                    p.getGolesLocal(), p.getGolesVisitante(),
                    golesLocalReal, golesVisitanteReal, ganadorPenalesReal, pts);
        }

        pronosticoRepository.saveAll(pendientes);
        log.info("Partido {} evaluado — {} pronósticos procesados (real: {}-{}, penales: {})",
                partidoId, pendientes.size(), golesLocalReal, golesVisitanteReal, ganadorPenalesReal);
        return pendientes.size();
    }

    private int calcularPuntos(int predLocal, int predVisitante,
                               int realLocal, int realVisitante,
                               int ptExacto, int ptGanador, int ptFallo) {
        if (predLocal == realLocal && predVisitante == realVisitante) return ptExacto;
        if (ganador(predLocal, predVisitante).equals(ganador(realLocal, realVisitante))) return ptGanador;
        return ptFallo;
    }

    private String ganador(int local, int visitante) {
        if (local > visitante) return "LOCAL";
        if (visitante > local) return "VISITANTE";
        return "EMPATE";
    }

    private int puntos(String clave, int defaultVal) {
        return configRepo.findByClave(clave)
                .map(c -> c.getValor())
                .orElse(defaultVal);
    }

    /**
     * Consulta la API del mundial para determinar si el partido ya comenzó o terminó.
     * Usa el estadoCorto del partido: solo "NS" (not started) y "TBD" permiten pronósticos.
     * Si la API no está disponible, retorna false (fail-open: permite el pronóstico).
     */
    private boolean partidoYaComenzo(Long partidoId) {
        try {
            return mundialApiService.obtenerTodosLosPartidos().stream()
                    .filter(p -> partidoId.equals(p.getId()))
                    .findFirst()
                    .map(p -> {
                        String estado = p.getEstadoCorto();
                        return estado != null && !"NS".equals(estado) && !"TBD".equals(estado);
                    })
                    .orElse(false);
        } catch (Exception e) {
            log.warn("No se pudo verificar estado del partido {} desde API: {}", partidoId, e.getMessage());
            return false; // fail-open: si la API falla, no bloqueamos el pronóstico
        }
    }
}
