package com.tecsup.impulsa.controller;

import com.tecsup.impulsa.model.*;
import com.tecsup.impulsa.service.CampanaService;
import com.tecsup.impulsa.service.NegocioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/campana")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:3000"})
public class CampanaController {

    @Autowired
    private CampanaService campanaService;

    @Autowired
    private NegocioService negocioService;

    @PostMapping("/iniciar")
    public ResponseEntity<?> iniciar(@AuthenticationPrincipal Usuario usuario,
                                     @RequestBody Map<String, String> body) {
        try {
            Negocio negocio = negocioService.buscarPorId(
                    Long.parseLong(body.get("negocioId"))
            );
            Campana campana = campanaService.iniciarCampana(
                    usuario, negocio, body.get("nombre")
            );
            return ResponseEntity.ok(campana);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/{id}/mensaje")
    public ResponseEntity<?> enviarMensaje(@PathVariable Long id,
                                           @RequestBody Map<String, String> body) {
        try {
            String respuesta = campanaService.procesarMensaje(id, body.get("mensaje"));
            return ResponseEntity.ok(Map.of("respuesta", respuesta));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/{id}/aprobar")
    public ResponseEntity<?> aprobarHito(@PathVariable Long id) {
        try {
            String respuesta = campanaService.aprobarHito(id);
            return ResponseEntity.ok(Map.of("respuesta", respuesta));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/en-progreso")
    public ResponseEntity<?> campanaEnProgreso(@AuthenticationPrincipal Usuario usuario) {
        Optional<Campana> campana = campanaService.buscarCampanaEnProgreso(usuario.getId());
        return campana.map(ResponseEntity::ok)
                .orElse(ResponseEntity.noContent().build());
    }

    @GetMapping
    public ResponseEntity<List<Campana>> listar(@AuthenticationPrincipal Usuario usuario) {
        return ResponseEntity.ok(campanaService.listarPorUsuario(usuario.getId()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> buscar(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(campanaService.buscarPorId(id));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/{id}/hitos")
    public ResponseEntity<List<HitoDetalle>> obtenerHitos(@PathVariable Long id) {
        return ResponseEntity.ok(campanaService.obtenerHitos(id));
    }

    @GetMapping("/{id}/mensajes")
    public ResponseEntity<List<MensajeChat>> obtenerMensajes(@PathVariable Long id) {
        return ResponseEntity.ok(campanaService.obtenerMensajes(id));
    }
}