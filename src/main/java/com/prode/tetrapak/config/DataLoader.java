package com.prode.tetrapak.config;

import com.prode.tetrapak.entity.ConfiguracionPuntos;
import com.prode.tetrapak.entity.Pronostico;
import com.prode.tetrapak.entity.Usuario;
import com.prode.tetrapak.entity.UsuarioHabilitado;
import com.prode.tetrapak.entity.UsuarioRole;
import com.prode.tetrapak.repository.ConfiguracionPuntosRepository;
import com.prode.tetrapak.repository.PronosticoRepository;
import com.prode.tetrapak.repository.UsuarioHabilitadoRepository;
import com.prode.tetrapak.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

@Component
public class DataLoader implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataLoader.class);

    private final UsuarioHabilitadoRepository habilitadoRepo;
    private final ConfiguracionPuntosRepository configRepo;
    private final UsuarioRepository usuarioRepo;
    private final PronosticoRepository pronosticoRepo;
    private final PasswordEncoder passwordEncoder;

    public DataLoader(UsuarioHabilitadoRepository habilitadoRepo,
                      ConfiguracionPuntosRepository configRepo,
                      UsuarioRepository usuarioRepo,
                      PronosticoRepository pronosticoRepo,
                      PasswordEncoder passwordEncoder) {
        this.habilitadoRepo    = habilitadoRepo;
        this.configRepo        = configRepo;
        this.usuarioRepo       = usuarioRepo;
        this.pronosticoRepo    = pronosticoRepo;
        this.passwordEncoder   = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        seedUsuariosHabilitados();
        ensureWhitelistAdminAliases();
        seedConfiguracionPuntos();
        seedUsuariosFicticios();
    }

    /**
     * Si la BD ya existía antes del seed completo, igual permite nuevas combinaciones admin obligatorias.
     */
    private void ensureWhitelistAdminAliases() {
        asegurarHabilitado("1010", "admin@admin.com", "Administración");
        asegurarHabilitado("90001", "admin@abastecedor.com", "Administración");
    }

    private void asegurarHabilitado(String nroLegajo, String email, String sector) {
        String em = email.toLowerCase().trim();
        String leg = nroLegajo.trim();
        if (habilitadoRepo.findByNroLegajoAndEmail(leg, em).isPresent()) {
            return;
        }
        habilitadoRepo.save(crearHabilitado(leg, em, sector));
        log.info("Whitelist — entrada asegurada: legajo={} email={}", leg, em);
    }

    private void seedUsuariosHabilitados() {
        if (habilitadoRepo.count() > 0) {
            log.info("Usuarios habilitados ya cargados — se omite el seed.");
            return;
        }

        List<UsuarioHabilitado> usuarios = List.of(
            crearHabilitado("90001", "admin@abastecedor.com", "Administración"),
            crearHabilitado("1010", "admin@admin.com", "Administración"),
            crearHabilitado("10001", "juan.perez@empresa.com", "Norte"),
            crearHabilitado("10002", "maria.garcia@empresa.com", "Sur"),
            crearHabilitado("10003", "carlos.lopez@empresa.com", "Centro"),
            crearHabilitado("10004", "ana.martinez@empresa.com", "Este"),
            crearHabilitado("10005", "lucas.fernandez@empresa.com", "Oeste")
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

    private void seedUsuariosFicticios() {
        if (usuarioRepo.existsByEmail("seed01@prode.sim")) {
            log.info("Usuarios simulados ya cargados — se omite el seed.");
            return;
        }

        String[][] datos = {
            {"Lucía",      "Rodríguez"}, {"Matías",    "González"}, {"Valentina", "López"},
            {"Santiago",   "Martínez"},  {"Camila",    "García"},   {"Agustín",   "Fernández"},
            {"Florencia",  "Torres"},    {"Nicolás",   "Díaz"},     {"Martina",   "Ruiz"},
            {"Tomás",      "Pérez"},     {"Sofía",     "Sánchez"},  {"Facundo",   "Ramírez"},
            {"Julieta",    "Castro"},    {"Emiliano",  "Vargas"},   {"Romina",    "Moreno"},
            {"Leandro",    "Jiménez"},   {"Belén",     "Herrera"},  {"Gonzalo",   "Medina"},
            {"Natalia",    "Suárez"},    {"Bruno",     "Ortega"},   {"Celeste",   "Rojas"},
            {"Ignacio",    "Álvarez"},   {"Paula",     "Gómez"},    {"Cristian",  "Molina"},
            {"Macarena",   "Silva"}
        };

        String[] sectores = {"Norte", "Sur", "Centro", "Este", "Oeste", "Administración"};
        String encodedPass = passwordEncoder.encode("sim1234");
        Random rnd = new Random(2026);

        for (int i = 0; i < datos.length; i++) {
            String nombre   = datos[i][0];
            String apellido = datos[i][1];
            String email    = String.format("seed%02d@prode.sim", i + 1);
            String legajo   = String.format("SIM%03d", i + 1);
            String sector   = sectores[i % sectores.length];
            int targetScore = rnd.nextInt(30) + 1;  // 1–30 pts

            Usuario u = new Usuario();
            u.setNroLegajo(legajo);
            u.setEmail(email);
            u.setPassword(encodedPass);
            u.setDisplayName(nombre + " " + apellido);
            u.setSector(sector);
            u.setRole(UsuarioRole.USER);
            usuarioRepo.save(u);

            // Pronosticos que sumen exactamente targetScore
            // exactos (3pts) + ganadores (1pt) + fallos (0pts)
            int exactos   = targetScore / 3;
            int ganadores = targetScore % 3;
            int fallos    = 3 + (i % 5);  // 3–7 fallos para realismo

            List<Pronostico> pronosticos = new ArrayList<>();
            long baseId = 99000L + (i * 30L);
            int slot = 0;

            for (int j = 0; j < exactos; j++) {
                pronosticos.add(simPronostico(u, baseId + slot++, 2, 1, 3));
            }
            for (int j = 0; j < ganadores; j++) {
                pronosticos.add(simPronostico(u, baseId + slot++, 1, 0, 1));
            }
            for (int j = 0; j < fallos; j++) {
                pronosticos.add(simPronostico(u, baseId + slot++, 0, 0, 0));
            }

            pronosticoRepo.saveAll(pronosticos);
        }

        log.info("Seed simulado completado — 25 usuarios cargados con puntajes entre 1 y 30.");
    }

    private Pronostico simPronostico(Usuario usuario, long partidoId, int local, int visitante, int puntos) {
        Pronostico p = new Pronostico();
        p.setUsuario(usuario);
        p.setPartidoId(partidoId);
        p.setGolesLocal(local);
        p.setGolesVisitante(visitante);
        p.setPuntosOtorgados(puntos);
        p.setEvaluadoEn(LocalDateTime.now());
        p.setPartidoKickoffAt(OffsetDateTime.now().minusDays(1));
        return p;
    }

    private UsuarioHabilitado crearHabilitado(String nroLegajo, String email, String sector) {
        UsuarioHabilitado u = new UsuarioHabilitado();
        u.setNroLegajo(nroLegajo);
        u.setEmail(email.toLowerCase());
        u.setSector(sector);
        return u;
    }
}
