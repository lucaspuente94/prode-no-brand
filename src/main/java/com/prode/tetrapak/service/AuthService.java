package com.prode.tetrapak.service;

import com.prode.tetrapak.dto.auth.AuthResponse;
import com.prode.tetrapak.dto.auth.LoginRequest;
import com.prode.tetrapak.dto.auth.RegistroRequest;
import com.prode.tetrapak.entity.Usuario;
import com.prode.tetrapak.entity.UsuarioHabilitado;
import com.prode.tetrapak.repository.UsuarioHabilitadoRepository;
import com.prode.tetrapak.repository.UsuarioRepository;
import com.prode.tetrapak.security.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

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
        String nroDoc = req.getNroDocumento().trim();
        log.info("Intento de registro — email='{}', nroDocumento='{}'", email, nroDoc);

        // Validar contraseñas
        if (!req.getPassword().equals(req.getPasswordRepetir())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Las contraseñas no coinciden");
        }

        // Validar whitelist
        UsuarioHabilitado habilitado = habilitadoRepository
                .findByNroDocumentoAndEmail(nroDoc, email)
                .orElseThrow(() -> {
                    log.warn("Registro rechazado — combinación nroDocumento/email no habilitada: '{}/{}'", nroDoc, email);
                    return new ResponseStatusException(HttpStatus.FORBIDDEN,
                            "No estás habilitado para participar. Verificá tu número de documento y email corporativo.");
                });

        if (usuarioRepository.existsByEmail(email)) {
            log.warn("Registro rechazado — email ya registrado: '{}'", email);
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El email ya está registrado");
        }

        String displayName = (req.getNombre().trim() + " " + req.getApellido().trim()).trim();

        Usuario usuario = new Usuario();
        usuario.setNroDocumento(nroDoc);
        usuario.setEmail(email);
        usuario.setPassword(passwordEncoder.encode(req.getPassword()));
        usuario.setDisplayName(displayName);
        usuario.setSector(habilitado.getSector()); // sector siempre viene del whitelist
        usuarioRepository.save(usuario);

        log.info("Usuario registrado — id={}, email='{}', sector='{}'",
                usuario.getId(), email, usuario.getSector());

        String token = jwtUtil.generarToken(usuario.getId(), usuario.getEmail());
        return new AuthResponse(token, usuario.getId(), usuario.getEmail(),
                usuario.getDisplayName(), usuario.getSector());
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

        log.info("Login exitoso — id={}, email='{}'", usuario.getId(), email);
        String token = jwtUtil.generarToken(usuario.getId(), usuario.getEmail());
        return new AuthResponse(token, usuario.getId(), usuario.getEmail(),
                usuario.getDisplayName(), usuario.getSector());
    }

    public Usuario obtenerUsuarioActual(String email) {
        return usuarioRepository.findByEmail(email)
                .orElseThrow(() -> {
                    log.error("Usuario autenticado no encontrado en DB — email='{}'", email);
                    return new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado");
                });
    }
}
