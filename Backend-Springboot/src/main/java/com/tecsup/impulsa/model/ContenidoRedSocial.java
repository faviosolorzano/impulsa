package com.tecsup.impulsa.model;

public class ContenidoRedSocial {

    private String redSocial;
    private String texto;
    private String hashtags;
    private String llamadaAccion;
    private String formatoRecomendado;
    private String dimensionesImagen;
    private String duracionVideo;

    public ContenidoRedSocial() {}

    public ContenidoRedSocial(String redSocial, String texto, String hashtags,
                              String llamadaAccion, String formatoRecomendado,
                              String dimensionesImagen, String duracionVideo) {
        this.redSocial = redSocial;
        this.texto = texto;
        this.hashtags = hashtags;
        this.llamadaAccion = llamadaAccion;
        this.formatoRecomendado = formatoRecomendado;
        this.dimensionesImagen = dimensionesImagen;
        this.duracionVideo = duracionVideo;
    }

    public String getRedSocial() { return redSocial; }
    public void setRedSocial(String redSocial) { this.redSocial = redSocial; }
    public String getTexto() { return texto; }
    public void setTexto(String texto) { this.texto = texto; }
    public String getHashtags() { return hashtags; }
    public void setHashtags(String hashtags) { this.hashtags = hashtags; }
    public String getLlamadaAccion() { return llamadaAccion; }
    public void setLlamadaAccion(String llamadaAccion) { this.llamadaAccion = llamadaAccion; }
    public String getFormatoRecomendado() { return formatoRecomendado; }
    public void setFormatoRecomendado(String f) { this.formatoRecomendado = f; }
    public String getDimensionesImagen() { return dimensionesImagen; }
    public void setDimensionesImagen(String d) { this.dimensionesImagen = d; }
    public String getDuracionVideo() { return duracionVideo; }
    public void setDuracionVideo(String d) { this.duracionVideo = d; }
}