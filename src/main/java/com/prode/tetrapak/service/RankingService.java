package com.prode.tetrapak.service;

import com.prode.tetrapak.dto.ranking.RankingItemDto;
import com.prode.tetrapak.entity.Podio;
import com.prode.tetrapak.entity.Usuario;
import com.prode.tetrapak.repository.PodioRepository;
import com.prode.tetrapak.repository.PronosticoRepository;
import com.prode.tetrapak.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
        List<Usuario> usuarios = usuarioRepository.findAll();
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

    private RankingItemDto construirItem(Usuario usuario) {
        RankingItemDto item = new RankingItemDto();
        item.setUserId(usuario.getId());
        item.setDisplayName(usuario.getDisplayName());
        item.setSector(usuario.getSector());

        int puntosPartidos = pronosticoRepository.sumPuntosByUsuarioId(usuario.getId());
        int exactos = pronosticoRepository.countByUsuarioIdAndPuntosOtorgados(usuario.getId(), 3);
        int ganador = pronosticoRepository.countByUsuarioIdAndPuntosOtorgados(usuario.getId(), 1);
        int total = pronosticoRepository.findByUsuarioId(usuario.getId()).size();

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
