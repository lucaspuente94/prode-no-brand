package com.prode.tetrapak.controller;

import com.prode.tetrapak.dto.admin.AdminUsuarioListItemDto;
import com.prode.tetrapak.dto.admin.AdminUsuarioUpdateRequest;
import com.prode.tetrapak.service.AdminUsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/usuarios")
@Tag(name = "Administración — usuarios")
public class AdminUsuarioController {

    private final AdminUsuarioService adminUsuarioService;

    public AdminUsuarioController(AdminUsuarioService adminUsuarioService) {
        this.adminUsuarioService = adminUsuarioService;
    }

    @GetMapping
    @Operation(summary = "Listar todos los usuarios registrados")
    public ResponseEntity<List<AdminUsuarioListItemDto>> listar() {
        return ResponseEntity.ok(adminUsuarioService.listarTodos());
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar datos de un usuario")
    public ResponseEntity<AdminUsuarioListItemDto> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody AdminUsuarioUpdateRequest req) {
        return ResponseEntity.ok(adminUsuarioService.actualizar(id, req));
    }

    @PutMapping("/{id}/activo")
    @Operation(summary = "Habilitar o deshabilitar un usuario")
    public ResponseEntity<AdminUsuarioListItemDto> toggleActivo(@PathVariable Long id) {
        return ResponseEntity.ok(adminUsuarioService.toggleActivo(id));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar un usuario")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        adminUsuarioService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
