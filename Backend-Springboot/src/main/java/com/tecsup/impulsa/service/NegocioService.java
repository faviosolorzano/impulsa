package com.tecsup.impulsa.service;

import com.tecsup.impulsa.model.Negocio;
import com.tecsup.impulsa.model.Usuario;
import com.tecsup.impulsa.repository.NegocioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class NegocioService {

    @Autowired
    private NegocioRepository negocioRepository;

    public Negocio crear(Usuario usuario, String nombre, String descripcion,
                         String industria, String publicoObjetivo) {
        Negocio negocio = new Negocio();
        negocio.setUsuario(usuario);
        negocio.setNombre(nombre);
        negocio.setDescripcion(descripcion);
        negocio.setIndustria(industria);
        negocio.setPublicoObjetivo(publicoObjetivo);
        return negocioRepository.save(negocio);
    }

    public List<Negocio> listarPorUsuario(Long usuarioId) {
        return negocioRepository.findByUsuarioId(usuarioId);
    }

    public Negocio buscarPorId(Long id) {
        return negocioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Negocio no encontrado"));
    }

    public Negocio actualizar(Long id, String nombre, String descripcion,
                              String industria, String publicoObjetivo) {
        Negocio negocio = buscarPorId(id);
        negocio.setNombre(nombre);
        negocio.setDescripcion(descripcion);
        negocio.setIndustria(industria);
        negocio.setPublicoObjetivo(publicoObjetivo);
        return negocioRepository.save(negocio);
    }
}