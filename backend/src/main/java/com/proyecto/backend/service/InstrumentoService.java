package com.proyecto.backend.service;

import com.proyecto.backend.entity.Instrumento;
import com.proyecto.backend.exception.BusinessException;
import com.proyecto.backend.exception.ResourceNotFoundException;
import com.proyecto.backend.repository.InstrumentoRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class InstrumentoService {

    private final InstrumentoRepository instrumentoRepository;

    public InstrumentoService(InstrumentoRepository instrumentoRepository) {
        this.instrumentoRepository = instrumentoRepository;
    }

    public List<Instrumento> listarTodos() {
        return instrumentoRepository.findAll();
    }

    public Instrumento buscarPorId(Long id) {
        return instrumentoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Instrumento no encontrado con id: " + id));
    }

    public Instrumento crear(Instrumento instrumento) {
        if (instrumentoRepository.existsByCodigo(instrumento.getCodigo())) {
            throw new BusinessException("Ya existe un instrumento con el codigo: " + instrumento.getCodigo());
        }
        return instrumentoRepository.save(instrumento);
    }

    public Instrumento actualizar(Long id, Instrumento datos) {
        Instrumento existente = buscarPorId(id);
        existente.setNombre(datos.getNombre());
        existente.setCodigo(datos.getCodigo());
        existente.setStock(datos.getStock());
        existente.setPrecio(datos.getPrecio());
        return instrumentoRepository.save(existente);
    }

    public void eliminar(Long id) {
        Instrumento existente = buscarPorId(id);
        instrumentoRepository.delete(existente);
    }
}
