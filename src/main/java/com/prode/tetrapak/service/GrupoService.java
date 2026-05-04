package com.prode.tetrapak.service;

import com.prode.tetrapak.dto.mundial.PartidoMundialDto;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Calcula la letra de grupo (A, B, C...) para cada equipo a partir de los fixtures.
 *
 * Lógica: los equipos que juegan entre sí en fase de grupos pertenecen al mismo grupo.
 * Usamos Union-Find para agruparlos y luego asignamos letras por orden cronológico.
 */
@Service
public class GrupoService {

    /**
     * @param partidos lista completa de partidos
     * @return mapa teamId → groupLetter ("A", "B", ...)
     */
    public Map<Long, String> calcularGrupos(List<PartidoMundialDto> partidos) {
        List<PartidoMundialDto> faseGrupos = partidos.stream()
                .filter(p -> p.getRonda() != null && p.getRonda().startsWith("Fase de Grupos"))
                .filter(p -> p.getEquipoLocal() != null && p.getEquipoVisitante() != null)
                .collect(Collectors.toList());

        if (faseGrupos.isEmpty()) return Collections.emptyMap();

        // Union-Find
        Map<Long, Long> parent = new HashMap<>();
        for (PartidoMundialDto p : faseGrupos) {
            Long local = p.getEquipoLocal().getId();
            Long visitante = p.getEquipoVisitante().getId();
            parent.putIfAbsent(local, local);
            parent.putIfAbsent(visitante, visitante);
            union(parent, local, visitante);
        }

        // Agrupar equipos por raíz
        Map<Long, List<Long>> grupos = new HashMap<>();
        for (Long teamId : parent.keySet()) {
            grupos.computeIfAbsent(find(parent, teamId), k -> new ArrayList<>()).add(teamId);
        }

        // Fecha más temprana de cada grupo (para ordenar A, B, C...)
        Map<Long, String> fechaMasTempranaByRoot = new HashMap<>();
        for (PartidoMundialDto p : faseGrupos) {
            if (p.getFecha() == null || p.getEquipoLocal() == null) continue;
            Long root = find(parent, p.getEquipoLocal().getId());
            String fecha = p.getFecha();
            fechaMasTempranaByRoot.merge(root, fecha, (a, b) -> a.compareTo(b) <= 0 ? a : b);
        }

        // Ordenar grupos por fecha y asignar letras A, B, C...
        List<Long> rootsOrdenados = grupos.keySet().stream()
                .sorted(Comparator.comparing(r -> fechaMasTempranaByRoot.getOrDefault(r, "9999")))
                .collect(Collectors.toList());

        Map<Long, String> teamToGroup = new HashMap<>();
        char letra = 'A';
        for (Long root : rootsOrdenados) {
            String groupLetter = String.valueOf(letra++);
            for (Long teamId : grupos.get(root)) {
                teamToGroup.put(teamId, groupLetter);
            }
        }

        return teamToGroup;
    }

    private Long find(Map<Long, Long> parent, Long x) {
        if (!parent.get(x).equals(x)) {
            parent.put(x, find(parent, parent.get(x)));
        }
        return parent.get(x);
    }

    private void union(Map<Long, Long> parent, Long x, Long y) {
        Long rx = find(parent, x);
        Long ry = find(parent, y);
        if (!rx.equals(ry)) parent.put(rx, ry);
    }
}
