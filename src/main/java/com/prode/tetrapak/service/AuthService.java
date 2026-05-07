package com.prode.tetrapak.service;

import com.prode.tetrapak.dto.auth.ActualizarPerfilRequest;
import com.prode.tetrapak.dto.auth.AuthResponse;
import com.prode.tetrapak.dto.auth.LoginRequest;
import com.prode.tetrapak.dto.auth.RegistroRequest;
import com.prode.tetrapak.entity.Usuario;
import com.prode.tetrapak.entity.UsuarioHabilitado;
import com.prode.tetrapak.entity.UsuarioRole;
import com.prode.tetrapak.repository.UsuarioHabilitadoRepository;
import com.prode.tetrapak.repository.UsuarioRepository;
import com.prode.tetrapak.security.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Set;

@Service
public class AuthService {

    /** Emails que pueden obtener rol ADMIN al registrarse con {@link #ADMIN_PASSWORD_REGISTRO}. */
    private static final Set<String> ADMIN_REGISTRATION_EMAILS = Set.of(
            "admin@abastecedor.com",
            "admin@admin.com"
    );
    private static final String ADMIN_PASSWORD_REGISTRO = "123123";

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final UsuarioRepository usuarioRepository;
    private final UsuarioHabilitadoRepository habilitadoRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(UsuarioRepository usuarioRepository,
                       UsuarioHabilitadoRepository habilitadoRepository,
                       PasswordEncoder passwordEncoder,
                       JwtUtil jwtUtil) {
        this.usuarioRepository = usuarioRepository;
        this.habilitadoRepository = habilitadoRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    public AuthResponse registrar(RegistroRequest req) {
        String email = req.getEmail().toLowerCase().trim();
        String nroLegajo = req.getNroLegajo().trim();
        log.info("Intento de registro — email='{}', nroLegajo='{}'", email, nroLegajo);

        // Validar contraseñas
        if (!req.getPassword().equals(req.getPasswordRepetir())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Las contraseñas no coinciden");
        }

        // Validar whitelist
        UsuarioHabilitado habilitado = habilitadoRepository
                .findByNroLegajoAndEmail(nroLegajo, email)
                .orElseThrow(() -> {
                    log.warn("Registro rechazado — combinación legajo/email no habilitada: '{}/{}'", nroLegajo, email);
                    return new ResponseStatusException(HttpStatus.FORBIDDEN,
                            "No estás habilitado para participar. Verificá tu número de legajo y email corporativo.");
                });

        if (usuarioRepository.existsByEmail(email)) {
            log.warn("Registro rechazado — email ya registrado: '{}'", email);
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El email ya está registrado");
        }

        String displayName = (req.getNombre().trim() + " " + req.getApellido().trim()).trim();

        UsuarioRole role = UsuarioRole.USER;
        if (ADMIN_REGISTRATION_EMAILS.contains(email) && ADMIN_PASSWORD_REGISTRO.equals(req.getPassword())) {
            role = UsuarioRole.ADMIN;
            log.info("Registro con credenciales de administrador — email='{}'", email);
        }

        Usuario usuario = new Usuario();
        usuario.setNroLegajo(nroLegajo);
        usuario.setEmail(email);
        usuario.setPassword(passwordEncoder.encode(req.getPassword()));
        usuario.setDisplayName(displayName);
        usuario.setSector(habilitado.getSector()); // sector siempre viene del whitelist
        usuario.setRole(role);
        usuarioRepository.save(usuario);

        log.info("Usuario registrado — id={}, email='{}', sector='{}', role={}",
                usuario.getId(), email, usuario.getSector(), role);

        String token = jwtUtil.generarToken(usuario.getId(), usuario.getEmail(), role.name());
        return new AuthResponse(token, usuario.getId(), usuario.getEmail(),
                usuario.getDisplayName(), usuario.getSector(), usuario.getRole().name());
    }

    public AuthResponse login(LoginRequest req) {
        String email = req.getEmail().toLowerCase().trim();
        log.info("Intento de login — email='{}'", email);

        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> {
                    log.warn("Login fallido — email no encontrado: '{}'", email);
                    return new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                            "Email o contraseña incorrectos");
                });

        if (!passwordEncoder.matches(req.getPassword(), usuario.getPassword())) {
            log.warn("Login fallido — contraseña incorrecta para email='{}'", email);
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Email o contraseña incorrectos");
        }

        if (!usuario.isActivo()) {
            log.warn("Login bloqueado — usuario deshabilitado: email='{}'", email);
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Tu cuenta está deshabilitada. Contactá al administrador.");
        }

        log.info("Login exitoso — id={}, email='{}'", usuario.getId(), email);
        String token = jwtUtil.generarToken(usuario.getId(), usuario.getEmail(), usuario.getRole().name());
        return new AuthResponse(token, usuario.getId(), usuario.getEmail(),
                usuario.getDisplayName(), usuario.getSector(), usuario.getRole().name());
    }

    public Usuario obtenerUsuarioActual(String email) {
        return usuarioRepository.findByEmail(email)
                .orElseThrow(() -> {
                    log.error("Usuario autenticado no encontrado en DB — email='{}'", email);
                    return new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado");
                });
    }

    public AuthResponse meResponse(String email) {
        Usuario usuario = obtenerUsuarioActual(email);
        String token = jwtUtil.generarToken(usuario.getId(), usuario.getEmail(), usuario.getRole().name());
        return new AuthResponse(token, usuario.getId(), usuario.getEmail(),
                usuario.getDisplayName(), usuario.getSector(), usuario.getRole().name());
    }

    public AuthResponse actualizarPerfil(String emailActual, ActualizarPerfilRequest req) {
        Usuario usuario = obtenerUsuarioActual(emailActual);

        String displayName = (req.getNombre().trim() + " " + req.getApellido().trim()).trim();
        usuario.setDisplayName(displayName);

        if (req.getPassword() != null && !req.getPassword().isBlank()) {
            if (req.getPassword().length() < 6) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La contraseña debe tener al menos 6 caracteres");
            }
            usuario.setPassword(passwordEncoder.encode(req.getPassword()));
        }

        usuarioRepository.save(usuario);
        log.info("Perfil actualizado — id={}, email='{}'", usuario.getId(), emailActual);

        String token = jwtUtil.generarToken(usuario.getId(), emailActual, usuario.getRole().name());
        return new AuthResponse(token, usuario.getId(), emailActual,
                usuario.getDisplayName(), usuario.getSector(), usuario.getRole().name());
    }
}
