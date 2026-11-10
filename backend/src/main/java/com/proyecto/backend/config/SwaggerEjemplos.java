package com.proyecto.backend.config;

import com.proyecto.backend.entity.Curso;
import com.proyecto.backend.entity.Instrumento;
import com.proyecto.backend.entity.SesionAprendizaje;
import com.proyecto.backend.entity.Tutor;
import com.proyecto.backend.enums.EstadoCurso;
import com.proyecto.backend.repository.CursoRepository;
import com.proyecto.backend.repository.InstrumentoRepository;
import com.proyecto.backend.repository.SesionAprendizajeRepository;
import com.proyecto.backend.repository.TutorRepository;
import com.proyecto.backend.util.Nulos;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.parameters.Parameter;
import io.swagger.v3.oas.models.parameters.RequestBody;
import org.jspecify.annotations.Nullable;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Ejemplos de Swagger que funcionan al pulsar "Try it out" -> "Execute" sin editar nada:
 * <ul>
 *   <li>Los codigos unicos (curso, instrumento, usuario) se generan nuevos en cada carga de la pagina,
 *       asi no chocan con registros existentes.</li>
 *   <li>Las sesiones usan ids de curso, tutor e instrumento que existen en la base de datos.</li>
 *   <li>El parametro {id} de GET y PUT trae el id del registro mas reciente (normalmente el recien creado).</li>
 * </ul>
 * Requiere springdoc.cache.disabled=true para recalcularse en cada carga.
 */
@Component
public class SwaggerEjemplos implements OpenApiCustomizer {

    private final CursoRepository cursoRepository;
    private final TutorRepository tutorRepository;
    private final InstrumentoRepository instrumentoRepository;
    private final SesionAprendizajeRepository sesionRepository;

    public SwaggerEjemplos(CursoRepository cursoRepository, TutorRepository tutorRepository,
                           InstrumentoRepository instrumentoRepository,
                           SesionAprendizajeRepository sesionRepository) {
        this.cursoRepository = cursoRepository;
        this.tutorRepository = tutorRepository;
        this.instrumentoRepository = instrumentoRepository;
        this.sesionRepository = sesionRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public void customise(@Nullable OpenAPI openApi) {
        if (openApi == null) {
            return;
        }
        String sufijo = Long.toString(System.currentTimeMillis() % 2_000_000_000L, 36).toUpperCase(Locale.ROOT);
        LocalDate hoy = Nulos.noNulo(LocalDate.now());

        Long cursoId = idCurso();
        Long tutorId = idDe(tutorRepository.findAll(Sort.by(Sort.Direction.DESC, "id")).stream().findFirst().map(Tutor::getId).orElse(null));
        Long instrumentoId = idDe(instrumentoRepository.findAll(Sort.by(Sort.Direction.DESC, "id")).stream().findFirst()
                .map(Instrumento::getId).orElse(null));
        Long sesionId = idDe(sesionRepository.findAll(Sort.by(Sort.Direction.DESC, "id")).stream().findFirst()
                .map(SesionAprendizaje::getId).orElse(null));

        // ---- Autenticacion
        cuerpo(openApi, "/api/auth/registro", PathItem.HttpMethod.POST, mapa(
                "username", "usuario" + sufijo.toLowerCase(Locale.ROOT),
                "password", "usuario123",
                "email", "usuario" + sufijo.toLowerCase(Locale.ROOT) + "@strinming.com"));

        // ---- Cursos
        cuerpo(openApi, "/api/cursos", PathItem.HttpMethod.POST, curso("CUR-" + sufijo, hoy));
        cuerpo(openApi, "/api/cursos/{id}", PathItem.HttpMethod.PUT, curso("CUR-" + sufijo + "-E", hoy));
        idEjemplo(openApi, "/api/cursos/{id}", cursoId);

        // ---- Tutors
        Map<String, Object> tutor = mapa("nombre", "Juan Perez", "especialidad", "Guitarra clasica",
                "telefono", "987654321", "email", "juan.perez@strinming.com");
        cuerpo(openApi, "/api/tutors", PathItem.HttpMethod.POST, tutor);
        cuerpo(openApi, "/api/tutors/{id}", PathItem.HttpMethod.PUT, tutor);
        idEjemplo(openApi, "/api/tutors/{id}", tutorId);

        // ---- Instrumentos
        cuerpo(openApi, "/api/instrumentos", PathItem.HttpMethod.POST, instrumento("INS-" + sufijo));
        cuerpo(openApi, "/api/instrumentos/{id}", PathItem.HttpMethod.PUT, instrumento("INS-" + sufijo + "-E"));
        idEjemplo(openApi, "/api/instrumentos/{id}", instrumentoId);

        // ---- Sesiones: referencias a registros que existen
        Map<String, Object> sesion = mapa(
                "descripcion", "Clase de practica de acordes y ritmo",
                "fechaProgramada", hoy.plusDays(7).toString(),
                "estado", "PENDIENTE",
                "curso", mapa("id", cursoId),
                "tutor", mapa("id", tutorId),
                "instrumentos", List.of(mapa("id", instrumentoId)));
        cuerpo(openApi, "/api/sesiones", PathItem.HttpMethod.POST, sesion);
        cuerpo(openApi, "/api/sesiones/{id}", PathItem.HttpMethod.PUT, sesion);
        idEjemplo(openApi, "/api/sesiones/{id}", sesionId);
    }

    private Long idCurso() {
        Curso curso = cursoRepository.findFirstByEstadoNotOrderByIdDesc(EstadoCurso.INACTIVO).orElse(null);
        return idDe(curso == null ? null : curso.getId());
    }

    /** Si la tabla esta vacia se usa 1 como referencia. */
    private static Long idDe(@Nullable Long id) {
        if (id == null) {
            return 1L;
        }
        return id;
    }

    private static Map<String, Object> curso(String codigo, LocalDate hoy) {
        return mapa("nombre", "Guitarra para principiantes", "descripcionCorto", "Acordes basicos y ritmo",
                "codigoCurso", codigo, "fechaCreacion", hoy.toString(), "estado", "ACTIVO");
    }

    private static Map<String, Object> instrumento(String codigo) {
        return mapa("codigo", codigo, "nombre", "Afinador Korg", "stock", 20, "precio", 15.5);
    }

    private static Map<String, Object> mapa(Object... claveValor) {
        Map<String, Object> mapa = new LinkedHashMap<>();
        for (int i = 0; i + 1 < claveValor.length; i += 2) {
            mapa.put(String.valueOf(claveValor[i]), claveValor[i + 1]);
        }
        return mapa;
    }

    /** Reemplaza el ejemplo del cuerpo JSON de una operacion. */
    private static void cuerpo(OpenAPI openApi, String ruta, PathItem.HttpMethod metodo, Map<String, Object> ejemplo) {
        Operation operacion = operacion(openApi, ruta, metodo);
        if (operacion == null) {
            return;
        }
        RequestBody body = operacion.getRequestBody();
        if (body == null || body.getContent() == null) {
            return;
        }
        MediaType json = body.getContent().get("application/json");
        if (json != null) {
            json.setExample(ejemplo);
        }
    }

    /** Pone un id existente como ejemplo del parametro {id} en GET y PUT (no en DELETE, por seguridad). */
    private static void idEjemplo(OpenAPI openApi, String ruta, Long id) {
        idEjemplo(operacion(openApi, ruta, PathItem.HttpMethod.GET), id);
        idEjemplo(operacion(openApi, ruta, PathItem.HttpMethod.PUT), id);
    }

    private static void idEjemplo(@Nullable Operation operacion, Long id) {
        if (operacion == null || operacion.getParameters() == null) {
            return;
        }
        for (Parameter parametro : operacion.getParameters()) {
            if ("id".equals(parametro.getName())) {
                parametro.setExample(id);
                parametro.setDescription("Id de un registro existente (el mas reciente)");
            }
        }
    }

    private static @Nullable Operation operacion(OpenAPI openApi, String ruta, PathItem.HttpMethod metodo) {
        if (openApi.getPaths() == null) {
            return null;
        }
        PathItem item = openApi.getPaths().get(ruta);
        if (item == null) {
            return null;
        }
        return item.readOperationsMap().get(metodo);
    }
}
