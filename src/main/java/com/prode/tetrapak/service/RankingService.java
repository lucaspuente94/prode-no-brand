package com.prode.tetrapak.service;

import com.prode.tetrapak.dto.ranking.RankingItemDto;
import com.prode.tetrapak.dto.stats.UserStatsResponse;
import com.prode.tetrapak.entity.Podio;
import com.prode.tetrapak.entity.Usuario;
import com.prode.tetrapak.repository.PodioRepository;
import com.prode.tetrapak.repository.PronosticoRepository;
import com.prode.tetrapak.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class RankingService {

    private static final Logger log = LoggerFactory.getLogger(RankingService.class);

    private final UsuarioRepository usuarioRepository;
    private final PronosticoRepository pronosticoRepository;
    private final PodioRepository podioRepository;

    public RankingService(UsuarioRepository usuarioRepository,
                          PronosticoRepository pronosticoRepository,
                          PodioRepository podioRepository) {
        this.usuarioRepository = usuarioRepository;
        this.pronosticoRepository = pronosticoRepository;
        this.podioRepository = podioRepository;
    }

    public List<RankingItemDto> calcularRankingPorSector(String sector) {
        List<Usuario> usuarios = usuarioRepository.findAll().stream()
                .filter(Usuario::isActivo)
                .filter(u -> sector.equalsIgnoreCase(u.getSector()))
                .collect(Collectors.toList());
        log.debug("Calculando ranking de sector '{}' para {} usuarios", sector, usuarios.size());

        List<RankingItemDto> ranking = usuarios.stream()
                .map(this::construirItem)
                .sorted(Comparator.comparingInt(RankingItemDto::getTotalPuntos).reversed())
                .collect(Collectors.toList());

        for (int i = 0; i < ranking.size(); i++) {
            ranking.get(i).setPosicion(i + 1);
        }

        return ranking;
    }

    public List<RankingItemDto> calcularRanking() {
        List<Usuario> usuarios = usuarioRepository.findAll().stream()
                .filter(Usuario::isActivo)
                .collect(Collectors.toList());
        log.debug("Calculando ranking para {} usuarios", usuarios.size());

        List<RankingItemDto> ranking = usuarios.stream()
                .map(this::construirItem)
                .sorted(Comparator.comparingInt(RankingItemDto::getTotalPuntos).reversed())
                .collect(Collectors.toList());

        for (int i = 0; i < ranking.size(); i++) {
            ranking.get(i).setPosicion(i + 1);
        }

        if (!ranking.isEmpty()) {
            RankingItemDto primero = ranking.get(0);
            log.info("Ranking calculado — {} usuarios, líder: '{}' con {} pts",
                    ranking.size(), primero.getDisplayName(), primero.getTotalPuntos());
        } else {
            log.info("Ranking calculado — sin usuarios registrados");
        }

        return ranking;
    }

    public UserStatsResponse calcularStatsUsuario(String email) {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + email));

        int puntosPartidos = pronosticoRepository.sumPuntosByUsuarioId(usuario.getId());
        int exactos  = pronosticoRepository.countByUsuarioIdAndPuntosOtorgadosGreaterThanEqual(usuario.getId(), PT_EXACTO_MIN);
        int acertados = pronosticoRepository.countByUsuarioIdAndPuntosOtorgadosBetween(usuario.getId(), PT_GANADOR_MIN, PT_EXACTO_MIN);
        int evaluados = pronosticoRepository.countByUsuarioIdAndPuntosOtorgadosIsNotNull(usuario.getId());
        int errados  = Math.max(0, evaluados - exactos - acertados);
        int total    = pronosticoRepository.countByUsuarioId(usuario.getId());

        Optional<Podio> podio = podioRepository.findByUsuarioId(usuario.getId());
        int puntosPodio = podio.map(p -> p.getPuntosOtorgados() != null ? p.getPuntosOtorgados() : 0).orElse(0);

        UserStatsResponse stats = new UserStatsResponse();
        stats.setTotalPuntos(puntosPartidos + puntosPodio);
        stats.setExactos(exactos);
        stats.setAcertados(acertados);
        stats.setErrados(errados);
        stats.setTotalPronosticos(total);
        return stats;
    }

    // Umbral para "exacto": puntaje base 5 (puede ser más con bonus de penales)
    private static final int PT_EXACTO_MIN  = 5;
    // Umbral para "ganador": entre 2 (inclusive) y 5 (exclusive), puede incluir bonus de penales
    private static final int PT_GANADOR_MIN = 2;

    private RankingItemDto construirItem(Usuario usuario) {
        RankingItemDto item = new RankingItemDto();
        item.setUserId(usuario.getId());
        item.setDisplayName(usuario.getDisplayName());
        item.setSector(usuario.getSector());

        int puntosPartidos = pronosticoRepository.sumPuntosByUsuarioId(usuario.getId());
        // Exacto: puntaje >= 5 (exacto base, o exacto + bonus penales)
        int exactos = pronosticoRepository.countByUsuarioIdAndPuntosOtorgadosGreaterThanEqual(
                usuario.getId(), PT_EXACTO_MIN);
        // Ganador: puntaje en [2, 5) — acertó ganador/empate sin resultado exacto
        int ganador = pronosticoRepository.countByUsuarioIdAndPuntosOtorgadosBetween(
                usuario.getId(), PT_GANADOR_MIN, PT_EXACTO_MIN);
        int total = pronosticoRepository.countByUsuarioId(usuario.getId());

        item.setPronosticosExactos(exactos);
        item.setPronosticosGanador(ganador);
        item.setPronosticosTotales(total);

        Optional<Podio> podio = podioRepository.findByUsuarioId(usuario.getId());
        int puntosPodio = podio.map(p -> p.getPuntosOtorgados() != null ? p.getPuntosOtorgados() : 0).orElse(0);
        item.setPuntosPodio(podio.map(Podio::getPuntosOtorgados).orElse(null));
        item.setTotalPuntos(puntosPartidos + puntosPodio);

        return item;
    }
}
