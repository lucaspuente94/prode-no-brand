package com.prode.tetrapak.config;

import com.prode.tetrapak.entity.ConfiguracionPuntos;
import com.prode.tetrapak.entity.UsuarioHabilitado;
import com.prode.tetrapak.repository.ConfiguracionPuntosRepository;
import com.prode.tetrapak.repository.UsuarioHabilitadoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class DataLoader implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataLoader.class);

    private final UsuarioHabilitadoRepository habilitadoRepo;
    private final ConfiguracionPuntosRepository configRepo;

    public DataLoader(UsuarioHabilitadoRepository habilitadoRepo,
                      ConfiguracionPuntosRepository configRepo) {
        this.habilitadoRepo = habilitadoRepo;
        this.configRepo = configRepo;
    }

    @Override
    public void run(String... args) {
        seedUsuariosHabilitados();
        seedConfiguracionPuntos();
    }

    private void seedUsuariosHabilitados() {
        if (habilitadoRepo.count() > 0) {
            log.info("Usuarios habilitados ya cargados — se omite el seed.");
            return;
        }

        List<UsuarioHabilitado> usuarios = List.of(
            crearHabilitado("12345678", "juan.perez@empresa.com", "Norte"),
            crearHabilitado("87654321", "maria.garcia@empresa.com", "Sur"),
            crearHabilitado("11223344", "carlos.lopez@empresa.com", "Centro"),
            crearHabilitado("44332211", "ana.martinez@empresa.com", "Este"),
            crearHabilitado("55667788", "lucas.fernandez@empresa.com", "Oeste")
        );

        habilitadoRepo.saveAll(usuarios);
        log.info("Seed completado — {} usuarios habilitados cargados.", usuarios.size());
    }

    private void seedConfiguracionPuntos() {
        if (configRepo.count() > 0) {
            log.info("Configuración de puntos ya cargada — se omite el seed.");
            return;
        }

        Map<String, Integer> puntos = Map.of(
            "EXACTO",  5,
            "GANADOR", 2,
            "PENALES", 2,
            "FALLO",   0
        );

        puntos.forEach((clave, valor) -> {
            ConfiguracionPuntos config = new ConfiguracionPuntos();
            config.setClave(clave);
            config.setValor(valor);
            configRepo.save(config);
        });

        log.info("Configuración de puntos cargada — EXACTO=5, GANADOR=2, PENALES=2, FALLO=0.");
    }

    private UsuarioHabilitado crearHabilitado(String nroDoc, String email, String sector) {
        UsuarioHabilitado u = new UsuarioHabilitado();
        u.setNroDocumento(nroDoc);
        u.setEmail(email.toLowerCase());
        u.setSector(sector);
        return u;
    }
}
