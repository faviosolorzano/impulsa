package com.tecsup.impulsa.controller;

import com.tecsup.impulsa.service.ContenidoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/contenido")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:3000"})
public class ContenidoController {

    @Autowired
    private ContenidoService contenidoService;

    // HU-15: Adaptar contenido por red social
    @GetMapping("/campana/{id}/adaptar")
    public ResponseEntity<?> adaptarContenido(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(contenidoService.adaptarContenidoPorRed(id));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // HU-16: Hashtags inteligentes
    @GetMapping("/campana/{id}/hashtags")
    public ResponseEntity<?> generarHashtags(@PathVariable Long id,
                                             @RequestParam(defaultValue = "Instagram") String red) {
        try {
            String hashtags = contenidoService.generarHashtags(id, red);
            return ResponseEntity.ok(Map.of("hashtags", hashtags, "redSocial", red));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // HU-17: Tono de voz consistente
    @GetMapping("/campana/{id}/tono")
    public ResponseEntity<?> obtenerTono(@PathVariable Long id) {
        try {
            String tono = contenidoService.obtenerTonoVoz(id);
            return ResponseEntity.ok(Map.of("tonoVoz", tono));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}