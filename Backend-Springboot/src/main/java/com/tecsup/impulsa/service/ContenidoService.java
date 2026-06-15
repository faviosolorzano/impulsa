package com.tecsup.impulsa.service;

import com.tecsup.impulsa.model.Campana;
import com.tecsup.impulsa.model.ContenidoRedSocial;
import com.tecsup.impulsa.model.HitoDetalle;
import com.tecsup.impulsa.repository.CampanaRepository;
import com.tecsup.impulsa.repository.HitoDetalleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ContenidoService {

    @Autowired
    private CampanaRepository campanaRepository;

    @Autowired
    private HitoDetalleRepository hitoDetalleRepository;

    @Autowired
    private GeminiService geminiService;

    // HU-15: Adaptar contenido por red social
    public List<ContenidoRedSocial> adaptarContenidoPorRed(Long campanaId) {
        Campana campana = campanaRepository.findById(campanaId)
                .orElseThrow(() -> new RuntimeException("Campaña no encontrada"));

        List<HitoDetalle> hitos = hitoDetalleRepository
                .findByCampanaIdOrderByNumeroHitoAsc(campanaId);

        // Obtener contenido del hito 5 (publicaciones listas)
        String contenidoHito5 = hitos.stream()
                .filter(h -> h.getNumeroHito() == 5 && h.getContenido() != null)
                .map(HitoDetalle::getContenido)
                .findFirst()
                .orElse("No hay publicaciones generadas aún");

        String negocio = campana.getNegocio().getNombre();
        String descripcion = campana.getNegocio().getDescripcion();

        String prompt = "Eres Impulsa AI, experto en marketing digital. " +
                "Adapta el siguiente contenido para cada red social respetando " +
                "el formato, tono y limites de caracteres de cada plataforma. " +
                "Negocio: " + negocio + ". Descripcion: " + descripcion + ". " +
                "Contenido base generado: " + contenidoHito5.substring(0,
                Math.min(500, contenidoHito5.length())) + ". " +
                "Genera contenido adaptado para estas 4 redes con este formato exacto: " +
                "INSTAGRAM: (texto con emojis, max 2200 caracteres, hashtags al final) | " +
                "FACEBOOK: (texto conversacional, max 500 caracteres, llamada a la accion) | " +
                "TIKTOK: (texto juvenil y dinamico, hook al inicio, max 300 caracteres) | " +
                "WHATSAPP: (texto cercano y directo, sin hashtags, max 300 caracteres) | " +
                "Responde en español.";

        String respuestaGroq = geminiService.llamarGroq(prompt);

        return parsearContenidoPorRed(respuestaGroq, negocio);
    }

    private List<ContenidoRedSocial> parsearContenidoPorRed(String respuesta, String negocio) {
        List<ContenidoRedSocial> lista = new ArrayList<>();

        String[][] redes = {
                {"INSTAGRAM", "1080x1080px o 1080x1920px", "Reels 15-90 seg"},
                {"FACEBOOK", "1200x630px", "Videos hasta 240 min"},
                {"TIKTOK", "1080x1920px vertical", "Videos 15-60 seg"},
                {"WHATSAPP", "800x800px", "Videos hasta 16MB"}
        };

        for (String[] red : redes) {
            String nombre = red[0];
            String dimensiones = red[1];
            String duracion = red[2];

            String seccion = extraerSeccion(respuesta, nombre);

            ContenidoRedSocial contenido = new ContenidoRedSocial(
                    nombre,
                    seccion.isEmpty() ? "Contenido para " + nombre + " de " + negocio : seccion,
                    extraerHashtags(seccion),
                    extraerLlamadaAccion(seccion),
                    nombre.equals("TIKTOK") || nombre.equals("WHATSAPP") ? "Video/Imagen" : "Imagen/Video",
                    dimensiones,
                    duracion
            );
            lista.add(contenido);
        }

        return lista;
    }

    private String extraerSeccion(String texto, String redSocial) {
        if (texto == null || texto.isEmpty()) return "";
        int inicio = texto.indexOf(redSocial + ":");
        if (inicio == -1) return "";
        inicio += redSocial.length() + 1;
        int fin = texto.indexOf(" | ", inicio);
        if (fin == -1) fin = texto.length();
        return texto.substring(inicio, fin).trim();
    }

    private String extraerHashtags(String texto) {
        if (texto == null || texto.isEmpty()) return "";
        StringBuilder hashtags = new StringBuilder();
        String[] palabras = texto.split(" ");
        for (String palabra : palabras) {
            if (palabra.startsWith("#")) {
                hashtags.append(palabra).append(" ");
            }
        }
        return hashtags.toString().trim();
    }

    private String extraerLlamadaAccion(String texto) {
        if (texto == null || texto.isEmpty()) return "";
        String[] frases = {"visita", "compra", "llama", "contáctanos",
                "síguenos", "descubre", "aprovecha", "regístrate"};
        for (String frase : frases) {
            int idx = texto.toLowerCase().indexOf(frase);
            if (idx != -1) {
                int fin = Math.min(idx + 80, texto.length());
                return texto.substring(idx, fin).trim();
            }
        }
        return "Contáctanos para más información";
    }

    // HU-16: Hashtags inteligentes
    public String generarHashtags(Long campanaId, String redSocial) {
        Campana campana = campanaRepository.findById(campanaId)
                .orElseThrow(() -> new RuntimeException("Campaña no encontrada"));

        String prompt = "Eres un experto en marketing digital y SEO en redes sociales. " +
                "Genera hashtags inteligentes y optimizados para la siguiente publicacion. " +
                "Negocio: " + campana.getNegocio().getNombre() + ". " +
                "Industria: " + (campana.getNegocio().getIndustria() != null ?
                campana.getNegocio().getIndustria() : "general") + ". " +
                "Red social: " + redSocial + ". " +
                "Genera exactamente 30 hashtags divididos en 3 grupos: " +
                "1) 10 hashtags de alto volumen (muy populares), " +
                "2) 10 hashtags de volumen medio (nicho especifico), " +
                "3) 10 hashtags de bajo volumen (muy especificos del negocio). " +
                "Formato: solo los hashtags separados por espacios, sin explicaciones.";

        return geminiService.llamarGroq(prompt);
    }

    // HU-17: Tono de voz consistente
    public String obtenerTonoVoz(Long campanaId) {
        Campana campana = campanaRepository.findById(campanaId)
                .orElseThrow(() -> new RuntimeException("Campaña no encontrada"));

        String prompt = "Eres un experto en branding y comunicacion de marca. " +
                "Define el tono de voz ideal para el siguiente negocio. " +
                "Negocio: " + campana.getNegocio().getNombre() + ". " +
                "Descripcion: " + campana.getNegocio().getDescripcion() + ". " +
                (campana.getNegocio().getPublicoObjetivo() != null ?
                        "Publico objetivo: " + campana.getNegocio().getPublicoObjetivo() + ". " : "") +
                "Proporciona: " +
                "1) Tono principal (formal/informal/cercano/experto/divertido), " +
                "2) 5 adjetivos que definen la voz de la marca, " +
                "3) 3 frases que SI debe usar la marca, " +
                "4) 3 frases que NUNCA debe usar la marca, " +
                "5) Ejemplo de mensaje con el tono correcto. " +
                "Responde en español.";

        return geminiService.llamarGroq(prompt);
    }
}