package com.tecsup.impulsa.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class GeminiService {

    @Value("${groq.api.key}")
    private String groqApiKey;

    @Value("${openai.api.key}")
    private String openAiApiKey;

    private static final String GROQ_URL =
            "https://api.groq.com/openai/v1/chat/completions";

    private static final String DALLE_URL =
            "https://api.openai.com/v1/images/generations";

    private static final String GROQ_MODEL = "llama-3.3-70b-versatile";

    // ═══════════════════════════════════════════
    // CONTENIDO DE TEXTO - DOBLE LLAMADA GROQ
    // ═══════════════════════════════════════════

    public String generarContenido(String mensajeUsuario, String contextoNegocio,
                                   String historialChat, int numeroHito) {
        // LLAMADA 1 - Groq mejora el prompt internamente
        String promptMejorado = mejorarPrompt(mensajeUsuario, contextoNegocio, numeroHito);

        // LLAMADA 2 - Groq genera el contenido con el prompt mejorado
        String promptFinal = construirPromptFinal(promptMejorado, historialChat, numeroHito);
        return llamarGroq(promptFinal);
    }

    private String mejorarPrompt(String mensajeUsuario, String contextoNegocio, int numeroHito) {
        String prompt = "Eres un experto en marketing. Tu tarea es mejorar el siguiente mensaje " +
                "para generar un prompt detallado y efectivo para trabajar el hito " + numeroHito +
                " de un plan de marketing. " +
                "Contexto del negocio: " + contextoNegocio + ". " +
                "Mensaje del usuario: " + mensajeUsuario + ". " +
                "Si falta informacion, completala con suposiciones razonables. " +
                "Responde UNICAMENTE con el prompt mejorado, sin explicaciones.";
        return llamarGroq(prompt);
    }

    private String construirPromptFinal(String promptMejorado, String historial, int numeroHito) {

        String[] instruccionesHito = {
                "Genera un diagnostico completo del negocio que incluya: " +
                        "1) Analisis del publico objetivo con 2 buyer personas detallados, " +
                        "2) Analisis FODA completo (minimo 4 puntos por cuadrante), " +
                        "3) Analisis de 3 competidores directos, " +
                        "4) Propuesta de valor unica del negocio.",

                "Genera una propuesta de identidad de marca completa que incluya: " +
                        "1) Nombre de marca y slogan sugerido, " +
                        "2) Personalidad de marca (5 adjetivos), " +
                        "3) Tono de voz para comunicaciones, " +
                        "4) Paleta de colores con 3 colores y sus codigos HEX, " +
                        "5) Tipografia recomendada, " +
                        "6) Valores de marca (minimo 3).",

                "Genera una estrategia de marketing completa que incluya: " +
                        "1) Canales recomendados con justificacion, " +
                        "2) Frecuencia de publicacion por canal, " +
                        "3) Tipo de contenido por canal, " +
                        "4) Horarios optimos de publicacion, " +
                        "5) Presupuesto mensual sugerido, " +
                        "6) KPIs para medir el exito.",

                "Genera un plan de contenidos para 30 dias que incluya: " +
                        "1) Calendario semana a semana con temas por dia, " +
                        "2) Tipo de formato por publicacion, " +
                        "3) Descripcion breve de cada publicacion, " +
                        "4) Canal donde se publicara, " +
                        "5) Objetivo de cada publicacion.",

                "Genera publicaciones listas para usar que incluyan: " +
                        "1) 5 publicaciones para Instagram con texto, emojis y hashtags, " +
                        "2) 3 publicaciones para Facebook con llamada a la accion, " +
                        "3) 3 ideas para TikTok con descripcion del video, " +
                        "4) 2 mensajes para WhatsApp Business, " +
                        "5) Llamada a la accion clara en cada publicacion.",

                "Genera un resumen ejecutivo de la campana que incluya: " +
                        "1) Resumen de los 5 hitos en puntos clave, " +
                        "2) Cronograma de implementacion para 4 semanas, " +
                        "3) Metricas clave a monitorear, " +
                        "4) Proximos pasos recomendados, " +
                        "5) Mensaje motivador de cierre."
        };

        String instruccion = instruccionesHito[numeroHito - 1];

        String alertaPublico = "";
        if (promptMejorado.toLowerCase().contains("no tengo") ||
                promptMejorado.toLowerCase().contains("no se") ||
                promptMejorado.toLowerCase().contains("no sé") ||
                promptMejorado.toLowerCase().contains("no conozco") ||
                promptMejorado.toLowerCase().contains("no he definido") ||
                promptMejorado.toLowerCase().contains("no estoy seguro")) {
            alertaPublico = "IMPORTANTE: El usuario no tiene claro su publico objetivo. " +
                    "Hazle 3 preguntas clave para identificar a su cliente ideal. " +
                    "Una vez que responda, usa esa informacion para continuar. ";
        }

        return "Eres Impulsa AI, un asesor experto en marketing digital y branding. " +
                "REGLA ABSOLUTA: Si el mensaje NO esta relacionado con marketing, negocios o publicidad, " +
                "responde UNICAMENTE: 'Lo siento, soy un asesor de marketing y solo puedo ayudarte " +
                "con temas relacionados a tu negocio.' NO agregues nada mas. " +
                "Estas trabajando en el Hito " + numeroHito + " de la campana de marketing. " +
                alertaPublico +
                instruccion +
                (historial != null && !historial.isEmpty() ?
                        " Historial previo: " + historial + ". " : "") +
                " Informacion del negocio y solicitud: " + promptMejorado + ". " +
                "Al finalizar evalua si el hito esta completo. " +
                "Si esta completo, añade al final exactamente: [HITO_COMPLETO] " +
                "Genera una respuesta profesional y detallada en español.";
    }

    // ═══════════════════════════════════════════
    // IMAGENES - DOBLE LLAMADA: GROQ + DALL-E 3
    // ═══════════════════════════════════════════

    public String generarImagen(String descripcionNegocio, String tipoPublicacion) {
        try {
            // LLAMADA 1 - Groq refina el prompt de la imagen
            String promptRefinado = refinarPromptImagen(descripcionNegocio, tipoPublicacion);

            // LLAMADA 2 - DALL-E 3 genera la imagen
            return llamarDallE(promptRefinado);

        } catch (Exception e) {
            return "Error al generar imagen: " + e.getMessage();
        }
    }

    private String refinarPromptImagen(String descripcionNegocio, String tipoPublicacion) {
        String prompt = "Eres un experto en diseño publicitario. " +
                "Crea un prompt detallado en ingles para generar una imagen publicitaria con DALL-E. " +
                "Negocio: " + descripcionNegocio + ". " +
                "Tipo: " + tipoPublicacion + ". " +
                "Incluye: estilo visual, colores, composicion y ambiente. " +
                "Responde UNICAMENTE con el prompt en ingles, maximo 100 palabras.";
        return llamarGroq(prompt);
    }

    private String llamarDallE(String promptRefinado) {
        try {
            RestTemplate restTemplate = new RestTemplate();

            String requestBody = "{"
                    + "\"model\": \"gpt-image-1\","
                    + "\"prompt\": \"" + promptRefinado
                    .replace("\\", "\\\\")
                    .replace("\"", "'")
                    .replace("\n", " ")
                    .replace("\r", "")
                    + "\","
                    + "\"n\": 1,"
                    + "\"size\": \"1024x1024\","
                    + "\"output_format\": \"png\""
                    + "}";

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + openAiApiKey);
            HttpEntity<String> entity = new HttpEntity<>(requestBody, headers);

            ResponseEntity<String> response = restTemplate.postForEntity(
                    DALLE_URL, entity, String.class
            );

            return extraerBase64GptImage(response.getBody());

        } catch (Exception e) {
            return "Error al generar imagen con DALL-E: " + e.getMessage();
        }
    }

    private String extraerBase64GptImage(String body) {
        if (body == null) return "Sin imagen";
        int idx = body.indexOf("\"b64_json\": \"") + 13;
        if (idx < 13) {
            // Intentar con formato sin espacio
            idx = body.indexOf("\"b64_json\":\"") + 12;
            if (idx < 12) return "Sin imagen";
        }
        int end = body.indexOf("\"", idx);
        if (end == -1) return "Sin imagen";
        return body.substring(idx, end);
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
    // METODOS BASE - GROQ
    // ═══════════════════════════════════════════

    public String llamarGroq(String prompt) {
        try {
            RestTemplate restTemplate = new RestTemplate();

            String requestBody = "{"
                    + "\"model\": \"" + GROQ_MODEL + "\","
                    + "\"messages\": [{"
                    + "\"role\": \"user\","
                    + "\"content\": \"" + prompt
                    .replace("\\", "\\\\")
                    .replace("\"", "'")
                    .replace("\n", " ")
                    .replace("\r", "")
                    + "\""
                    + "}],"
                    + "\"max_tokens\": 4000,"
                    + "\"temperature\": 0.7"
                    + "}";

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + groqApiKey);
            HttpEntity<String> entity = new HttpEntity<>(requestBody, headers);

            ResponseEntity<String> response = restTemplate.postForEntity(
                    GROQ_URL, entity, String.class
            );

            return extraerTextoGroq(response.getBody());

        } catch (Exception e) {
            return "Error al conectar con la IA: " + e.getMessage();
        }
    }

    // Mantener compatibilidad con llamadas existentes
    public String llamarGemini(String prompt) {
        return llamarGroq(prompt);
    }

    private String extraerTextoGroq(String body) {
        if (body == null) return "Sin respuesta";

        // Buscar "content":"texto" o "content": "texto"
        String[] patrones = {"\"content\":\"", "\"content\": \""};

        int idx = -1;
        int offset = 0;

        for (String patron : patrones) {
            idx = body.indexOf(patron);
            if (idx != -1) {
                offset = patron.length();
                break;
            }
        }

        if (idx == -1) return "Sin respuesta";

        idx += offset;

        StringBuilder result = new StringBuilder();
        int i = idx;
        while (i < body.length()) {
            char c = body.charAt(i);
            if (c == '\\' && i + 1 < body.length()) {
                char next = body.charAt(i + 1);
                if (next == 'n') { result.append('\n'); i += 2; continue; }
                if (next == '"') { result.append('"'); i += 2; continue; }
                if (next == '\\') { result.append('\\'); i += 2; continue; }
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