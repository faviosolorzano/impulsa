package com.tecsup.impulsa.service;

import com.tecsup.impulsa.model.*;
import com.tecsup.impulsa.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import com.tecsup.impulsa.model.CampanaResumen;
import java.util.Map;
import java.util.HashMap;
@Service
public class CampanaService {

    @Autowired
    private CampanaRepository campanaRepository;

    @Autowired
    private HitoDetalleRepository hitoDetalleRepository;

    @Autowired
    private MensajeChatRepository mensajeChatRepository;

    @Autowired
    private CloudinaryService cloudinaryService;

    @Autowired
    private GeminiService geminiService;

    @Autowired
    private ImagenGeneradaRepository imagenGeneradaRepository;

    private static final String[] NOMBRES_HITOS = {
            "Diagnóstico del negocio",
            "Identidad de marca",
            "Estrategia de marketing",
            "Plan de contenidos",
            "Publicaciones listas",
            "Cierre de campaña"
    };

    @Transactional
    public Campana iniciarCampana(Usuario usuario, Negocio negocio, String nombre) {
        Campana campana = new Campana();
        campana.setUsuario(usuario);
        campana.setNegocio(negocio);
        campana.setNombre(nombre);
        campana.setHitoActual(1);
        campana.setEstado(Campana.Estado.EN_PROGRESO);
        campanaRepository.save(campana);

        for (int i = 1; i <= 6; i++) {
            HitoDetalle hito = new HitoDetalle();
            hito.setCampana(campana);
            hito.setNumeroHito(i);
            hito.setNombreHito(NOMBRES_HITOS[i - 1]);
            hito.setEstado(i == 1 ? HitoDetalle.Estado.EN_PROGRESO : HitoDetalle.Estado.PENDIENTE);
            hito.setIteraciones(0);
            hitoDetalleRepository.save(hito);
        }

        return campana;
    }

    @Transactional
    public String procesarMensaje(Long campanaId, String mensajeUsuario) {
        Campana campana = campanaRepository.findById(campanaId)
                .orElseThrow(() -> new RuntimeException("Campaña no encontrada"));

        int hitoActual = campana.getHitoActual();

        guardarMensaje(campana, hitoActual, RolMensaje.USUARIO, mensajeUsuario, false);

        String contextoNegocio = "Negocio: " + campana.getNegocio().getNombre() +
                ". Descripción: " + campana.getNegocio().getDescripcion() +
                (campana.getNegocio().getIndustria() != null ?
                        ". Industria: " + campana.getNegocio().getIndustria() : "") +
                (campana.getNegocio().getPublicoObjetivo() != null ?
                        ". Público objetivo: " + campana.getNegocio().getPublicoObjetivo() : "");

        String historial = construirHistorial(campanaId, hitoActual);

        String respuesta = geminiService.generarContenido(
                mensajeUsuario, contextoNegocio, historial, hitoActual
        );

        boolean hitoCompleto = respuesta.contains("[HITO_COMPLETO]");
        String respuestaLimpia = respuesta.replace("[HITO_COMPLETO]", "").trim();

        guardarMensaje(campana, hitoActual, RolMensaje.IA, respuestaLimpia, false);

        HitoDetalle hito = hitoDetalleRepository
                .findByCampanaIdAndNumeroHito(campanaId, hitoActual)
                .orElseThrow();
        hito.setContenido(respuestaLimpia);
        hito.setIteraciones(hito.getIteraciones() + 1);
        hitoDetalleRepository.save(hito);

        if (hitoCompleto) {
            String pregunta = "\n\n---\nHe completado el " +
                    NOMBRES_HITOS[hitoActual - 1] + ".\n" +
                    "¿Estás satisfecho con este resultado o deseas hacer algún ajuste?";
            respuestaLimpia += pregunta;
        }

        return respuestaLimpia;
    }

    @Transactional
    public String aprobarHito(Long campanaId) {
        Campana campana = campanaRepository.findById(campanaId)
                .orElseThrow(() -> new RuntimeException("Campaña no encontrada"));

        int hitoActual = campana.getHitoActual();

        HitoDetalle hito = hitoDetalleRepository
                .findByCampanaIdAndNumeroHito(campanaId, hitoActual)
                .orElseThrow();
        hito.setEstado(HitoDetalle.Estado.APROBADO);
        hito.setAprobadoPorUsuario(true);
        hitoDetalleRepository.save(hito);

        if (hitoActual >= 6) {
            campana.setEstado(Campana.Estado.COMPLETADA);
            campanaRepository.save(campana);
            return "Felicitaciones! Tu campaña de marketing está completa.";
        }

        int siguienteHito = hitoActual + 1;
        campana.setHitoActual(siguienteHito);
        campanaRepository.save(campana);

        HitoDetalle siguienteHitoDetalle = hitoDetalleRepository
                .findByCampanaIdAndNumeroHito(campanaId, siguienteHito)
                .orElseThrow();
        siguienteHitoDetalle.setEstado(HitoDetalle.Estado.EN_PROGRESO);
        hitoDetalleRepository.save(siguienteHitoDetalle);

        return "Perfecto! Avanzamos al Hito " + siguienteHito +
                ": " + NOMBRES_HITOS[siguienteHito - 1] + ".\n" +
                "Cuentame mas sobre tu negocio para comenzar.";
    }

    public Optional<Campana> buscarCampanaEnProgreso(Long usuarioId) {
        return campanaRepository.findFirstByUsuarioIdAndEstadoOrderByCreatedAtDesc(
                usuarioId, Campana.Estado.EN_PROGRESO
        );
    }

    public List<Campana> listarPorUsuario(Long usuarioId) {
        return campanaRepository.findByUsuarioId(usuarioId);
    }

    public Campana buscarPorId(Long id) {
        return campanaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Campaña no encontrada"));
    }

    public List<HitoDetalle> obtenerHitos(Long campanaId) {
        return hitoDetalleRepository.findByCampanaIdOrderByNumeroHitoAsc(campanaId);
    }

    public List<MensajeChat> obtenerMensajes(Long campanaId) {
        return mensajeChatRepository.findByCampanaIdAndEsInternoFalseOrderByCreatedAtAsc(campanaId);
    }

    private void guardarMensaje(Campana campana, int hitoNumero,
                                RolMensaje rol, String contenido, boolean esInterno) {
        MensajeChat mensaje = new MensajeChat();
        mensaje.setCampana(campana);
        mensaje.setHitoNumero(hitoNumero);
        mensaje.setRol(rol);
        mensaje.setContenido(contenido);
        mensaje.setEsInterno(esInterno);
        mensajeChatRepository.save(mensaje);
    }

    private String construirHistorial(Long campanaId, int hitoActual) {
        List<MensajeChat> mensajes = mensajeChatRepository
                .findByCampanaIdAndHitoNumeroOrderByCreatedAtAsc(campanaId, hitoActual);

        return mensajes.stream()
                .filter(m -> !m.getEsInterno())
                .map(m -> m.getRol().name() + ": " + m.getContenido())
                .collect(Collectors.joining("\n"));
    }

    public CampanaResumen obtenerResumenCompleto(Long campanaId) {
        Campana campana = campanaRepository.findById(campanaId)
                .orElseThrow(() -> new RuntimeException("Campaña no encontrada"));
        List<HitoDetalle> hitos = hitoDetalleRepository
                .findByCampanaIdOrderByNumeroHitoAsc(campanaId);
        List<MensajeChat> mensajes = mensajeChatRepository
                .findByCampanaIdAndEsInternoFalseOrderByCreatedAtAsc(campanaId);
        return new CampanaResumen(campana, hitos, mensajes);
    }

    // HU-13: Analisis de competencia
    public String analizarCompetencia(Long campanaId) {
        Campana campana = campanaRepository.findById(campanaId)
                .orElseThrow(() -> new RuntimeException("Campaña no encontrada"));

        String prompt = "Eres Impulsa AI, un asesor experto en marketing digital y branding. " +
                "Analiza la competencia para el siguiente negocio y proporciona: " +
                "1) Identificacion de 5 competidores directos tipicos en este rubro con sus caracteristicas principales, " +
                "2) Analisis de fortalezas y debilidades de cada competidor, " +
                "3) Oportunidades de diferenciacion para este negocio, " +
                "4) Estrategias recomendadas para destacar frente a la competencia, " +
                "5) Propuesta de posicionamiento unico en el mercado. " +
                "Negocio: " + campana.getNegocio().getNombre() + ". " +
                "Descripcion: " + campana.getNegocio().getDescripcion() + ". " +
                (campana.getNegocio().getIndustria() != null ?
                        "Industria: " + campana.getNegocio().getIndustria() + ". " : "") +
                (campana.getNegocio().getPublicoObjetivo() != null ?
                        "Publico objetivo: " + campana.getNegocio().getPublicoObjetivo() + ". " : "") +
                "Genera un analisis profesional, detallado y accionable en español.";

        return geminiService.llamarGemini(prompt);
    }

    // HU-14: Generacion de imagen con contexto completo de la campaña
    public Map<String, String> generarImagenPublicacion(Long campanaId, String tipoPublicacion) {
        Campana campana = campanaRepository.findById(campanaId)
                .orElseThrow(() -> new RuntimeException("Campaña no encontrada"));

        List<HitoDetalle> hitos = hitoDetalleRepository
                .findByCampanaIdOrderByNumeroHitoAsc(campanaId);

        // Construir contexto completo
        StringBuilder contexto = new StringBuilder();
        contexto.append("NEGOCIO: ").append(campana.getNegocio().getNombre()).append(". ");
        contexto.append("DESCRIPCION: ").append(campana.getNegocio().getDescripcion()).append(". ");

        if (campana.getNegocio().getIndustria() != null)
            contexto.append("INDUSTRIA: ").append(campana.getNegocio().getIndustria()).append(". ");
        if (campana.getNegocio().getPublicoObjetivo() != null)
            contexto.append("PUBLICO OBJETIVO: ").append(campana.getNegocio().getPublicoObjetivo()).append(". ");

        for (HitoDetalle hito : hitos) {
            if (hito.getContenido() != null && !hito.getContenido().isEmpty()) {
                if (hito.getNumeroHito() == 1) {
                    String resumen = hito.getContenido().length() > 500 ?
                            hito.getContenido().substring(0, 500) : hito.getContenido();
                    contexto.append("DIAGNOSTICO: ").append(resumen).append(". ");
                }
                if (hito.getNumeroHito() == 2) {
                    String resumen = hito.getContenido().length() > 500 ?
                            hito.getContenido().substring(0, 500) : hito.getContenido();
                    contexto.append("IDENTIDAD DE MARCA: ").append(resumen).append(". ");
                }
                if (hito.getNumeroHito() == 5) {
                    String resumen = hito.getContenido().length() > 300 ?
                            hito.getContenido().substring(0, 300) : hito.getContenido();
                    contexto.append("TONO DE PUBLICACIONES: ").append(resumen).append(". ");
                }
            }
        }
        contexto.append("TIPO DE IMAGEN SOLICITADA: ").append(tipoPublicacion).append(".");

        // LLAMADA 1: Gemini refina el prompt
        // LLAMADA 2: DALL-E genera la imagen en base64
        String imagenBase64 = geminiService.generarImagen(contexto.toString(), tipoPublicacion);

        // LLAMADA 3: Subir imagen a Cloudinary y obtener URL permanente
        String imagenUrl = cloudinaryService.subirImagen(
                imagenBase64,
                "campana-" + campanaId
        );

        // Guardar URL en el hito 5
        HitoDetalle hito5 = hitos.stream()
                .filter(h -> h.getNumeroHito() == 5)
                .findFirst()
                .orElse(null);

        if (hito5 != null && imagenUrl != null) {
            String contenidoActual = hito5.getContenido() != null ? hito5.getContenido() : "";
            hito5.setContenido(contenidoActual + "\n\n[IMAGEN_URL]: " + imagenUrl);
            hitoDetalleRepository.save(hito5);
        }

        // Guardar URL en tabla imagenes_generadas
        if (imagenUrl != null) {
            ImagenGenerada imagen = new ImagenGenerada();
            imagen.setCampana(campana);
            imagen.setUrlCloudinary(imagenUrl);
            imagen.setTipoPublicacion(tipoPublicacion);
            imagen.setRedSocial(
                    tipoPublicacion.contains("Instagram") ? "INSTAGRAM" :
                            tipoPublicacion.contains("Facebook") ? "FACEBOOK" :
                            tipoPublicacion.contains("TikTok") ? "TIKTOK" : "GENERAL"
            );
            imagenGeneradaRepository.save(imagen);
        }

        Map<String, String> resultado = new HashMap<>();
        resultado.put("imagenUrl", imagenUrl != null ? imagenUrl : "Error al subir imagen");
        resultado.put("imagenBase64", imagenBase64);
        resultado.put("tipo", tipoPublicacion);
        resultado.put("negocio", campana.getNegocio().getNombre());
        return resultado;
    }


}