package com.proyecto.backend.service;

import com.proyecto.backend.dto.PageResponse;
import com.proyecto.backend.entity.Instrumento;
import com.proyecto.backend.exception.BusinessException;
import com.proyecto.backend.exception.ResourceNotFoundException;
import com.proyecto.backend.repository.InstrumentoRepository;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@Transactional(readOnly = true)
public class InstrumentoService {

    private static final String[] CAMPOS_ORDEN = {"id", "codigo", "nombre", "stock", "precio"};

    private final InstrumentoRepository instrumentoRepository;

    public InstrumentoService(InstrumentoRepository instrumentoRepository) {
        this.instrumentoRepository = instrumentoRepository;
    }

    public List<Instrumento> listarTodos() {
        return instrumentoRepository.findAll(Sort.by("nombre"));
    }

    public PageResponse<Instrumento> paginar(@Nullable String buscar, Pageable pageable) {
        Pageable valido = Paginacion.validarOrden(pageable, CAMPOS_ORDEN);
        return PageResponse.de(instrumentoRepository.buscar(Paginacion.patronBusqueda(buscar), valido));
    }

    public Instrumento buscarPorId(Long id) {
        Instrumento encontrado = instrumentoRepository.findById(id).orElse(null);
        if (encontrado == null) {
            throw new ResourceNotFoundException("Instrumento no encontrado con id: " + id);
        }
        return encontrado;
    }

    @Transactional
    public Instrumento crear(Instrumento instrumento) {
        normalizar(instrumento);
        String codigo = Paginacion.requerido(instrumento.getCodigo(), "codigo");
        if (instrumentoRepository.existsByCodigoIgnoreCase(codigo)) {
            throw new BusinessException("Ya existe un instrumento con el codigo: " + codigo);
        }
        instrumento.setId(null); // el id lo genera la base de datos
        return instrumentoRepository.save(instrumento);
    }

    @Transactional
    public Instrumento actualizar(Long id, Instrumento datos) {
        Instrumento existente = buscarPorId(id);
        normalizar(datos);
        String codigo = Paginacion.requerido(datos.getCodigo(), "codigo");
        if (instrumentoRepository.existsByCodigoIgnoreCaseAndIdNot(codigo, id)) {
            throw new BusinessException("Ya existe otro instrumento con el codigo: " + codigo);
        }
        existente.setNombre(datos.getNombre());
        existente.setCodigo(codigo);
        existente.setStock(datos.getStock());
        existente.setPrecio(datos.getPrecio());
        return instrumentoRepository.save(existente);
    }

    /** No se permite eliminar un instrumento que esta asignado a sesiones. */
    @Transactional
    public void eliminar(Long id) {
        Instrumento existente = buscarPorId(id);
        int enUso = existente.getSesiones().size();
        if (enUso > 0) {
            throw new BusinessException("No se puede eliminar el instrumento porque esta asignado a "
                    + enUso + (enUso == 1 ? " sesion" : " sesiones"));
        }
        instrumentoRepository.delete(existente);
    }

    private static void normalizar(Instrumento instrumento) {
        instrumento.setNombre(Paginacion.recortar(instrumento.getNombre()));
        String codigo = Paginacion.recortar(instrumento.getCodigo());
        instrumento.setCodigo(codigo == null ? null : codigo.toUpperCase(Locale.ROOT));
    }
}
