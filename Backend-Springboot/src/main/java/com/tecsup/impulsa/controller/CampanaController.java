package com.tecsup.impulsa.controller;

import com.tecsup.impulsa.model.*;
import com.tecsup.impulsa.service.CampanaService;
import com.tecsup.impulsa.service.NegocioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.tecsup.impulsa.repository.ImagenGeneradaRepository;

@RestController
@RequestMapping("/api/campana")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:3000"})
public class CampanaController {

    @Autowired
    private CampanaService campanaService;

    @Autowired
    private NegocioService negocioService;

    @Autowired
    private ImagenGeneradaRepository imagenGeneradaRepository;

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

    // HU-12: Resumen completo de campaña para retomar
    @GetMapping("/{id}/resumen")
    public ResponseEntity<?> obtenerResumen(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(campanaService.obtenerResumenCompleto(id));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // HU-12: Historial de campañas con resumen de cada una
    @GetMapping("/historial")
    public ResponseEntity<?> historial(@AuthenticationPrincipal Usuario usuario) {
        try {
            List<Campana> campanas = campanaService.listarPorUsuario(usuario.getId());
            List<Map<String, Object>> historial = new ArrayList<>();
            for (Campana c : campanas) {
                List<HitoDetalle> hitos = campanaService.obtenerHitos(c.getId());
                long aprobados = hitos.stream()
                        .filter(h -> Boolean.TRUE.equals(h.getAprobadoPorUsuario()))
                        .count();
                Map<String, Object> item = new HashMap<>();
                item.put("id", c.getId());
                item.put("nombre", c.getNombre());
                item.put("estado", c.getEstado());
                item.put("hitoActual", c.getHitoActual());
                item.put("hitosAprobados", aprobados);
                item.put("totalHitos", 6);
                item.put("negocio", c.getNegocio().getNombre());
                item.put("creadoEn", c.getCreatedAt());
                historial.add(item);
            }
            return ResponseEntity.ok(historial);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // HU-13: Analisis de competencia
    @GetMapping("/{id}/competencia")
    public ResponseEntity<?> analizarCompetencia(@PathVariable Long id) {
        try {
            String analisis = campanaService.analizarCompetencia(id);
            return ResponseEntity.ok(Map.of("analisis", analisis));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // HU-14: Generar imagen con IA para publicacion
    @PostMapping("/{id}/generar-imagen")
    public ResponseEntity<?> generarImagen(@PathVariable Long id,
                                           @RequestBody Map<String, String> body) {
        try {
            String tipo = body.getOrDefault("tipo", "post de Instagram");
            Map<String, String> resultado = campanaService.generarImagenPublicacion(id, tipo);
            return ResponseEntity.ok(resultado);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Obtener imágenes generadas de una campaña
    @GetMapping("/{id}/imagenes")
    public ResponseEntity<?> obtenerImagenes(@PathVariable Long id) {
        try {
            List<ImagenGenerada> imagenes = imagenGeneradaRepository
                    .findByCampanaIdOrderByCreatedAtDesc(id);
            return ResponseEntity.ok(imagenes);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}