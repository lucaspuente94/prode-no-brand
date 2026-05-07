package com.prode.tetrapak.repository;

import com.prode.tetrapak.entity.Pronostico;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface PronosticoRepository extends JpaRepository<Pronostico, Long> {

    List<Pronostico> findByUsuarioId(Long usuarioId);

    Optional<Pronostico> findByUsuarioIdAndPartidoId(Long usuarioId, Long partidoId);

    List<Pronostico> findByPartidoId(Long partidoId);

    /** Pronósticos de un partido que aún no fueron evaluados */
    List<Pronostico> findByPartidoIdAndPuntosOtorgadosIsNull(Long partidoId);

    /** Suma de puntos de un usuario (solo evaluados) */
    @Query("SELECT COALESCE(SUM(p.puntosOtorgados), 0) FROM Pronostico p WHERE p.usuario.id = :usuarioId AND p.puntosOtorgados IS NOT NULL")
    int sumPuntosByUsuarioId(Long usuarioId);

    /** Pronósticos con puntaje >= minPuntos (para contar exactos: >= 5, incluye bonus penales) */
    @Query("SELECT COUNT(p) FROM Pronostico p WHERE p.usuario.id = :usuarioId AND p.puntosOtorgados >= :minPuntos")
    int countByUsuarioIdAndPuntosOtorgadosGreaterThanEqual(Long usuarioId, int minPuntos);

    /** Pronósticos con puntaje en rango [minPuntos, maxPuntos) (para contar ganadores: [2, 5)) */
    @Query("SELECT COUNT(p) FROM Pronostico p WHERE p.usuario.id = :usuarioId AND p.puntosOtorgados >= :minPuntos AND p.puntosOtorgados < :maxPuntos")
    int countByUsuarioIdAndPuntosOtorgadosBetween(Long usuarioId, int minPuntos, int maxPuntos);

    /** Total de pronósticos evaluados de un usuario */
    int countByUsuarioIdAndPuntosOtorgadosIsNotNull(Long usuarioId);

    /** Total de pronósticos cargados (evaluados + pendientes) */
    int countByUsuarioId(Long usuarioId);
}
