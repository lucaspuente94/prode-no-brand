package com.prode.tetrapak.service;

import com.prode.tetrapak.dto.mundial.PartidoMundialDto;
import com.prode.tetrapak.dto.mundial.ResumenMundialDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Collections;
import java.util.List;

/**
 * Consume la API central del Mundial en localhost:8080/api/mundial.
 * Si la API no está disponible, retorna listas vacías para no romper el flujo.
 */
@Service
public class MundialApiService {

    private static final Logger log = LoggerFactory.getLogger(MundialApiService.class);

    private final RestClient restClient;
    private final String mundialApiUrl;
    private final String temporada;

    public MundialApiService(RestClient restClient,
                             @Value("${mundial-api.url}") String mundialApiUrl,
                             @Value("${mundial-api.temporada}") String temporada) {
        this.restClient = restClient;
        this.mundialApiUrl = mundialApiUrl;
        this.temporada = temporada;
    }

    public ResumenMundialDto obtenerResumen() {
        try {
            return restClient.get()
                    .uri(mundialApiUrl + "/api/mundial")
                    .header("X-Season", temporada)
                    .retrieve()
                    .body(ResumenMundialDto.class);
        } catch (RestClientException e) {
            log.error("No se pudo conectar con la API del mundial ({}): {}", mundialApiUrl, e.getMessage());
            return null;
        }
    }

    public List<PartidoMundialDto> obtenerTodosLosPartidos() {
        ResumenMundialDto resumen = obtenerResumen();
        if (resumen == null || resumen.getPartidos() == null) return Collections.emptyList();
        List<PartidoMundialDto> todos = resumen.getPartidos().getTodos();
        return todos != null ? todos : Collections.emptyList();
    }

    public List<PartidoMundialDto> obtenerPartidosFinalizados() {
        ResumenMundialDto resumen = obtenerResumen();
        if (resumen == null || resumen.getPartidos() == null) return Collections.emptyList();
        List<PartidoMundialDto> finalizados = resumen.getPartidos().getFinalizados();
        return finalizados != null ? finalizados : Collections.emptyList();
    }
}
