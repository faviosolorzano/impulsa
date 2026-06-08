package com.tecsup.impulsa.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class GeminiService {

    @Value("${gemini.api.key}")
    private String apiKey;

    @Value("${openai.api.key}")
    private String openAiApiKey;

    private static final String GEMINI_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent?key=";

    private static final String DALLE_URL =
            "https://api.openai.com/v1/images/generations";

    // ═══════════════════════════════════════════
    // CONTENIDO DE TEXTO - DOBLE LLAMADA GEMINI
    // ═══════════════════════════════════════════

    public String generarContenido(String mensajeUsuario, String contextoNegocio,
                                   String historialChat, int numeroHito) {
        String promptMejorado = mejorarPrompt(mensajeUsuario, contextoNegocio, numeroHito);
        String promptFinal = construirPromptFinal(promptMejorado, historialChat, numeroHito);
        return llamarGemini(promptFinal);
    }

    private String mejorarPrompt(String mensajeUsuario, String contextoNegocio, int numeroHito) {
        String prompt = "Eres un experto en marketing. Tu tarea es mejorar el siguiente mensaje " +
                "para generar un prompt detallado y efectivo para trabajar el hito " + numeroHito +
                " de un plan de marketing. " +
                "Contexto del negocio: " + contextoNegocio + ". " +
                "Mensaje del usuario: " + mensajeUsuario + ". " +
                "Si falta informacion, completala con suposiciones razonables. " +
                "Responde UNICAMENTE con el prompt mejorado, sin explicaciones.";
        return llamarGemini(prompt);
    }

    private String construirPromptFinal(String promptMejorado, String historial, int numeroHito) {

        String[] instruccionesHito = {
                "Genera un diagnostico completo del negocio que incluya: " +
                        "1) Analisis del publico objetivo con 2 buyer personas detallados (nombre, edad, ocupacion, habitos, puntos de dolor), " +
                        "2) Analisis FODA completo (minimo 4 puntos por cada cuadrante), " +
                        "3) Analisis de 3 competidores directos con fortalezas y debilidades, " +
                        "4) Propuesta de valor unica del negocio.",

                "Genera una propuesta de identidad de marca completa que incluya: " +
                        "1) Nombre de marca y slogan sugerido, " +
                        "2) Personalidad de marca (5 adjetivos que la definen), " +
                        "3) Tono de voz para comunicaciones (formal/informal/cercano/experto), " +
                        "4) Paleta de colores sugerida con 3 colores principales y sus codigos HEX, " +
                        "5) Tipografia recomendada (titulo y cuerpo), " +
                        "6) Valores de marca (minimo 3).",

                "Genera una estrategia de marketing completa que incluya: " +
                        "1) Canales recomendados (Instagram, Facebook, TikTok, WhatsApp, etc) con justificacion de por que cada uno, " +
                        "2) Frecuencia de publicacion por canal (ejemplo: Instagram 5 veces por semana), " +
                        "3) Tipo de contenido por canal (videos, fotos, historias, reels, etc), " +
                        "4) Horarios optimos de publicacion por canal, " +
                        "5) Presupuesto mensual sugerido por canal, " +
                        "6) KPIs para medir el exito (minimo 2 por canal).",

                "Genera un plan de contenidos detallado para 30 dias que incluya: " +
                        "1) Calendario semana a semana (4 semanas) con temas especificos por dia, " +
                        "2) Tipo de formato por publicacion (imagen, video, historia, reel, carrusel, etc), " +
                        "3) Descripcion breve del contenido de cada publicacion, " +
                        "4) Canal donde se publicara cada contenido, " +
                        "5) Objetivo de cada publicacion (engagement, ventas, awareness, fidelizacion).",

                "Genera publicaciones listas para usar que incluyan: " +
                        "1) 5 publicaciones completas para Instagram con texto, emojis, hashtags y descripcion de la imagen sugerida, " +
                        "2) 3 publicaciones para Facebook con texto largo y llamada a la accion clara, " +
                        "3) 3 ideas de contenido para TikTok con descripcion del video y audio sugerido, " +
                        "4) 2 mensajes para WhatsApp Business, " +
                        "5) Cada publicacion debe tener su llamada a la accion clara.",

                "Genera un resumen ejecutivo completo de la campana que incluya: " +
                        "1) Resumen de los 5 hitos anteriores en puntos clave, " +
                        "2) Cronograma de implementacion para las primeras 4 semanas, " +
                        "3) Metricas clave a monitorear (KPIs globales), " +
                        "4) Proximos pasos recomendados (minimo 5 acciones concretas), " +
                        "5) Mensaje motivador de cierre para el emprendedor."
        };

        String instruccion = instruccionesHito[numeroHito - 1];

        String alertaPublico = "";
        if (promptMejorado.toLowerCase().contains("no tengo") ||
                promptMejorado.toLowerCase().contains("no se") ||
                promptMejorado.toLowerCase().contains("no sé") ||
                promptMejorado.toLowerCase().contains("no conozco") ||
                promptMejorado.toLowerCase().contains("no he definido") ||
                promptMejorado.toLowerCase().contains("no definido") ||
                promptMejorado.toLowerCase().contains("no estoy seguro")) {
            alertaPublico = "IMPORTANTE: El usuario no tiene claro su publico objetivo. " +
                    "Antes de continuar con el hito, hazle 3 preguntas clave para ayudarlo " +
                    "a identificar a su cliente ideal (edad, estilo de vida, problema que resuelves). " +
                    "Una vez que responda, usa esa informacion para continuar. ";
        }

        return "Eres Impulsa AI, un asesor experto en marketing digital y branding. " +
                "REGLA ABSOLUTA: Si el mensaje NO esta relacionado con marketing, negocios o publicidad, " +
                "responde UNICAMENTE: 'Lo siento, soy un asesor de marketing y solo puedo ayudarte " +
                "con temas relacionados a tu negocio.' NO agregues nada mas. CORTA la respuesta ahi. " +
                "Estas trabajando en el Hito " + numeroHito + " de la campana de marketing. " +
                alertaPublico +
                instruccion +
                (historial != null && !historial.isEmpty() ?
                        " Historial previo: " + historial + ". " : "") +
                " Informacion del negocio y solicitud: " + promptMejorado + ". " +
                "Al finalizar evalua internamente si el hito esta completo. " +
                "Si esta completo, añade al final exactamente: [HITO_COMPLETO] " +
                "Genera una respuesta profesional, detallada y personalizada en español.";
    }

    // ═══════════════════════════════════════════
    // IMAGENES - DOBLE LLAMADA: GEMINI + DALL-E 3
    // ═══════════════════════════════════════════

    public String generarImagen(String descripcionNegocio, String tipoPublicacion) {
        try {
            // LLAMADA 1 - Gemini refina el prompt de la imagen
            String promptRefinado = refinarPromptImagen(descripcionNegocio, tipoPublicacion);

            // LLAMADA 2 - DALL-E 3 genera la imagen
            return llamarDallE(promptRefinado);

        } catch (Exception e) {
            return "Error al generar imagen: " + e.getMessage();
        }
    }

    private String refinarPromptImagen(String descripcionNegocio, String tipoPublicacion) {
        String prompt = "Eres un experto en diseño publicitario y marketing visual. " +
                "Crea un prompt detallado en ingles para generar una imagen publicitaria profesional con DALL-E. " +
                "Negocio: " + descripcionNegocio + ". " +
                "Tipo de publicacion: " + tipoPublicacion + ". " +
                "El prompt debe incluir: estilo visual, colores, elementos graficos, composicion y ambiente. " +
                "Responde UNICAMENTE con el prompt en ingles, sin explicaciones, maximo 100 palabras.";
        return llamarGemini(prompt);
    }

    private String llamarDallE(String promptRefinado) {
        try {
            RestTemplate restTemplate = new RestTemplate();

            String requestBody = "{"
                    + "\"model\": \"dall-e-3\","
                    + "\"prompt\": \"" + promptRefinado
                    .replace("\\", "\\\\")
                    .replace("\"", "'")
                    .replace("\n", " ")
                    .replace("\r", "")
                    + "\","
                    + "\"n\": 1,"
                    + "\"size\": \"1024x1024\","
                    + "\"response_format\": \"b64_json\""
                    + "}";

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + openAiApiKey);
            HttpEntity<String> entity = new HttpEntity<>(requestBody, headers);

            ResponseEntity<String> response = restTemplate.postForEntity(
                    DALLE_URL, entity, String.class
            );

            return extraerImagenDallE(response.getBody());

        } catch (Exception e) {
            return "Error al generar imagen con DALL-E: " + e.getMessage();
        }
    }

    private String extraerImagenDallE(String body) {
        if (body == null) return "Sin imagen";
        int idx = body.indexOf("\"b64_json\": \"") + 13;
        if (idx < 13) return "Sin imagen";
        int end = body.indexOf("\"", idx);
        if (end == -1) return "Sin imagen";
        return body.substring(idx, end);
    }

    // ═══════════════════════════════════════════
    // METODOS BASE
    // ═══════════════════════════════════════════

    public String llamarGemini(String prompt) {
        try {
            RestTemplate restTemplate = new RestTemplate();

            String requestBody = "{"
                    + "\"contents\": [{"
                    + "\"parts\": [{"
                    + "\"text\": \"" + prompt
                    .replace("\\", "\\\\")
                    .replace("\"", "'")
                    .replace("\n", " ")
                    .replace("\r", "") + "\""
                    + "}]"
                    + "}]"
                    + "}";

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<String> entity = new HttpEntity<>(requestBody, headers);

            ResponseEntity<String> response = restTemplate.postForEntity(
                    GEMINI_URL + apiKey, entity, String.class
            );

            return extraerTexto(response.getBody());

        } catch (Exception e) {
            return "Error al conectar con la IA: " + e.getMessage();
        }
    }

    private String extraerTexto(String body) {
        if (body == null) return "Sin respuesta";
        int textIndex = body.indexOf("\"text\": \"") + 9;
        if (textIndex < 9) return "Sin respuesta";

        StringBuilder result = new StringBuilder();
        int i = textIndex;
        while (i < body.length()) {
            char c = body.charAt(i);
            if (c == '\\' && i + 1 < body.length()) {
                char next = body.charAt(i + 1);
                if (next == 'n') { result.append('\n'); i += 2; continue; }
                if (next == '"') { result.append('"'); i += 2; continue; }
                if (next == '\\') { result.append('\\'); i += 2; continue; }
                if (next == '*') { result.append('*'); i += 2; continue; }
                if (next == 't') { result.append('\t'); i += 2; continue; }
            }
            if (c == '"') break;
            result.append(c);
            i++;
        }

        String texto = result.toString().trim();
        return texto.isEmpty() ? "Sin respuesta" : texto;
    }
}