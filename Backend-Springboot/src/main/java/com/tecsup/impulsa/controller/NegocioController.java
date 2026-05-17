package com.tecsup.impulsa.controller;

import com.tecsup.impulsa.model.Negocio;
import com.tecsup.impulsa.model.Usuario;
import com.tecsup.impulsa.service.NegocioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/negocio")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:3000"})
public class NegocioController {

    @Autowired
    private NegocioService negocioService;

    @PostMapping
    public ResponseEntity<?> crear(@AuthenticationPrincipal Usuario usuario,
                                   @RequestBody Map<String, String> body) {
        try {
            Negocio negocio = negocioService.crear(
                    usuario,
                    body.get("nombre"),
                    body.get("descripcion"),
                    body.get("industria"),
                    body.get("publicoObjetivo")
            );
            return ResponseEntity.ok(negocio);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<List<Negocio>> listar(@AuthenticationPrincipal Usuario usuario) {
        return ResponseEntity.ok(negocioService.listarPorUsuario(usuario.getId()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> buscar(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(negocioService.buscarPorId(id));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@PathVariable Long id,
                                        @RequestBody Map<String, String> body) {
        try {
            Negocio negocio = negocioService.actualizar(
                    id,
                    body.get("nombre"),
                    body.get("descripcion"),
                    body.get("industria"),
                    body.get("publicoObjetivo")
            );
            return ResponseEntity.ok(negocio);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}