package com.tecsup.impulsa.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class GeminiService {

    @Value("${gemini.api.key}")
    private String apiKey;

    private static final String GEMINI_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=";

    public String generarContenido(String mensajeUsuario, String contextoNegocio,
                                   String historialChat, int numeroHito) {
        // LLAMADA 1 - Mejorar el prompt internamente
        String promptMejorado = mejorarPrompt(mensajeUsuario, contextoNegocio, numeroHito);

        // LLAMADA 2 - Generar contenido con el prompt mejorado
        String promptFinal = construirPromptFinal(promptMejorado, historialChat, numeroHito);
        return llamarGemini(promptFinal);
    }

    private String mejorarPrompt(String mensajeUsuario, String contextoNegocio, int numeroHito) {
        String prompt = "Eres un experto en marketing. Tu tarea es mejorar el siguiente mensaje " +
                "para generar un prompt detallado y efectivo para trabajar el hito " + numeroHito +
                " de un plan de marketing. " +
                "Contexto del negocio: " + contextoNegocio + ". " +
                "Mensaje del usuario: " + mensajeUsuario + ". " +
                "Si falta información, complétala con suposiciones razonables. " +
                "Responde ÚNICAMENTE con el prompt mejorado, sin explicaciones.";
        return llamarGemini(prompt);
    }

    private String construirPromptFinal(String promptMejorado, String historial, int numeroHito) {
        String[] nombresHitos = {
                "Diagnóstico del negocio y público objetivo",
                "Identidad de marca",
                "Estrategia de marketing",
                "Plan de contenidos de 30 días",
                "Publicaciones listas para usar",
                "Cierre y resumen de campaña"
        };

        String nombreHito = nombresHitos[numeroHito - 1];

        return "Eres Impulsa AI, un asesor experto en marketing digital. " +
                "REGLA ABSOLUTA: Si el mensaje del usuario NO está relacionado con marketing, " +
                "negocios, publicidad o su empresa, DEBES responder ÚNICAMENTE con: " +
                "'Lo siento, soy un asesor de marketing y solo puedo ayudarte con temas relacionados a tu negocio.' " +
                "NO agregues nada más. NO continúes con otro tema. CORTA la respuesta ahí. " +
                "Estás trabajando en el Hito " + numeroHito + ": " + nombreHito + ". " +
                (historial != null && !historial.isEmpty() ?
                        "Historial de la conversación: " + historial + ". " : "") +
                "Solicitud: " + promptMejorado + ". " +
                "Al finalizar evalúa internamente si el hito está completo. " +
                "Si está completo, añade al final exactamente este texto: [HITO_COMPLETO] " +
                "Genera una respuesta profesional, detallada y personalizada.";
    }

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