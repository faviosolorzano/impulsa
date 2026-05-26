package com.tecsup.impulsa.model;

import java.util.List;

public class CampanaResumen {

    private Campana campana;
    private List<HitoDetalle> hitos;
    private List<MensajeChat> mensajes;
    private int totalMensajes;
    private int hitosAprobados;

    public CampanaResumen(Campana campana, List<HitoDetalle> hitos, List<MensajeChat> mensajes) {
        this.campana = campana;
        this.hitos = hitos;
        this.mensajes = mensajes;
        this.totalMensajes = mensajes.size();
        this.hitosAprobados = (int) hitos.stream()
                .filter(h -> Boolean.TRUE.equals(h.getAprobadoPorUsuario()))
                .count();
    }

    public Campana getCampana() { return campana; }
    public List<HitoDetalle> getHitos() { return hitos; }
    public List<MensajeChat> getMensajes() { return mensajes; }
    public int getTotalMensajes() { return totalMensajes; }
    public int getHitosAprobados() { return hitosAprobados; }
}