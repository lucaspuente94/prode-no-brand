package com.prode.tetrapak.service;

import com.prode.tetrapak.dto.admin.AdminUsuarioListItemDto;
import com.prode.tetrapak.dto.admin.AdminUsuarioUpdateRequest;
import com.prode.tetrapak.entity.Usuario;
import com.prode.tetrapak.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AdminUsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminUsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<AdminUsuarioListItemDto> listarTodos() {
        return usuarioRepository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    private AdminUsuarioListItemDto toDto(Usuario u) {
        return new AdminUsuarioListItemDto(
                u.getId(),
                u.getNroLegajo(),
                u.getEmail(),
                u.getDisplayName(),
                u.getSector(),
                u.getRole() != null ? u.getRole().name() : "USER",
                u.isActivo());
    }

    public AdminUsuarioListItemDto actualizar(Long id, AdminUsuarioUpdateRequest req) {
        Usuario u = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));

        String email = req.getEmail().toLowerCase().trim();
        String legajo = req.getNroLegajo().trim();

        if (usuarioRepository.existsByEmailAndIdNot(email, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe otro usuario con ese email");
        }
        if (usuarioRepository.existsByNroLegajoAndIdNot(legajo, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe otro usuario con ese legajo");
        }

        String displayName = (req.getNombre().trim() + " " + req.getApellido().trim()).trim();
        u.setEmail(email);
        u.setNroLegajo(legajo);
        u.setDisplayName(displayName);

        if (req.tieneNuevaPassword()) {
            if (req.getPassword().length() < 6) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "La contraseña debe tener al menos 6 caracteres");
            }
            u.setPassword(passwordEncoder.encode(req.getPassword()));
        }

        usuarioRepository.save(u);
        return toDto(u);
    }

    public AdminUsuarioListItemDto toggleActivo(Long id) {
        Usuario u = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
        u.setActivo(!u.isActivo());
        usuarioRepository.save(u);
        return toDto(u);
    }

    public void eliminar(Long id) {
        if (!usuarioRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado");
        }
        usuarioRepository.deleteById(id);
    }
}
