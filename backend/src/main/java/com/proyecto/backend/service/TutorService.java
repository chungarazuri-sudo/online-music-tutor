package com.proyecto.backend.service;

import com.proyecto.backend.dto.PageResponse;
import com.proyecto.backend.entity.Tutor;
import com.proyecto.backend.exception.ResourceNotFoundException;
import com.proyecto.backend.repository.TutorRepository;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@Transactional(readOnly = true)
public class TutorService {

    private static final String[] CAMPOS_ORDEN = {"id", "nombre", "especialidad", "telefono", "email"};

    private final TutorRepository tutorRepository;

    public TutorService(TutorRepository tutorRepository) {
        this.tutorRepository = tutorRepository;
    }

    public List<Tutor> listarTodos() {
        return tutorRepository.findAll(Sort.by("nombre"));
    }

    public PageResponse<Tutor> paginar(@Nullable String buscar, Pageable pageable) {
        Pageable valido = Paginacion.validarOrden(pageable, CAMPOS_ORDEN);
        return PageResponse.de(tutorRepository.buscar(Paginacion.patronBusqueda(buscar), valido));
    }

    public Tutor buscarPorId(Long id) {
        Tutor encontrado = tutorRepository.findById(id).orElse(null);
        if (encontrado == null) {
            throw new ResourceNotFoundException("Tutor no encontrado con id: " + id);
        }
        return encontrado;
    }

    @Transactional
    public Tutor crear(Tutor tutor) {
        normalizar(tutor);
        tutor.setId(null); // el id lo genera la base de datos
        return tutorRepository.save(tutor);
    }

    @Transactional
    public Tutor actualizar(Long id, Tutor datos) {
        Tutor existente = buscarPorId(id);
        normalizar(datos);
        existente.setNombre(datos.getNombre());
        existente.setEspecialidad(datos.getEspecialidad());
        existente.setTelefono(datos.getTelefono());
        existente.setEmail(datos.getEmail());
        return tutorRepository.save(existente);
    }

    /** Elimina el tutor y, en cascada, las sesiones que tenia asignadas. */
    @Transactional
    public void eliminar(Long id) {
        tutorRepository.delete(buscarPorId(id));
    }

    /** Quita espacios sobrantes; un correo vacio se guarda como null y en minusculas. */
    private static void normalizar(Tutor tutor) {
        tutor.setNombre(Paginacion.recortar(tutor.getNombre()));
        tutor.setEspecialidad(Paginacion.recortar(tutor.getEspecialidad()));
        tutor.setTelefono(Paginacion.recortar(tutor.getTelefono()));
        String email = Paginacion.recortar(tutor.getEmail());
        tutor.setEmail(email == null ? null : email.toLowerCase(Locale.ROOT));
    }
}
