package com.proyecto.backend;

import com.jayway.jsonpath.JsonPath;
import com.proyecto.backend.util.Nulos;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultMatcher;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Pruebas funcionales de la API completa (seguridad JWT, roles, paginacion y reglas de negocio)
 * sobre una base H2 en memoria. Ejecutar con: mvn test
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ApiIntegrationTest {

    private static final String JSON = MediaType.APPLICATION_JSON_VALUE;

    @Autowired
    private MockMvc mvc;

    private String tokenAdmin = "";

    @BeforeEach
    void iniciarSesionComoAdmin() throws Exception {
        tokenAdmin = login("admin", "admin123");
    }

    // ---------------------------------------------------------------- autenticacion

    @Test
    @DisplayName("Login correcto devuelve el token JWT y el rol")
    void loginCorrecto() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(JSON)
                        .content("{\"username\":\"admin\",\"password\":\"admin123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists())
                .andExpect(jsonPath("$.tipo").value("Bearer"))
                .andExpect(jsonPath("$.rol").value("ADMIN"))
                .andExpect(jsonPath("$.expiraEn").exists());
    }

    @Test
    @DisplayName("Login con contrasena incorrecta responde 401 en JSON")
    void loginIncorrecto() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(JSON)
                        .content("{\"username\":\"admin\",\"password\":\"mala\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Usuario o contrasena incorrectos"));
    }

    @Test
    @DisplayName("Sin token o con token invalido los endpoints protegidos responden 401")
    void sinTokenResponde401() throws Exception {
        mvc.perform(get("/api/cursos"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
        mvc.perform(get("/api/cursos").header("Authorization", "Bearer token.falso.123"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Swagger/OpenAPI es publico y declara el esquema bearerAuth (boton Authorize)")
    void swaggerPublicoConBearer() throws Exception {
        mvc.perform(get("/api-docs"))
                .andExpect(status().isOk())
                .andExpect(cuerpoContiene("bearerAuth"));
    }

    @Test
    @DisplayName("Los ejemplos de Swagger funcionan tal cual (Try it out -> Execute sin editar)")
    void ejemplosDeSwaggerFuncionan() throws Exception {
        crearCurso(tokenAdmin, "SWG-1", "ACTIVO");
        crearConId("/api/tutors", "{\"nombre\":\"Eva\",\"especialidad\":\"Canto\",\"telefono\":\"911111111\"}");
        crearConId("/api/instrumentos", "{\"codigo\":\"SWG-1\",\"nombre\":\"Metronomo\",\"stock\":2,\"precio\":30}");

        MvcResult docs = mvc.perform(get("/api-docs")).andExpect(status().isOk()).andReturn();
        String json = docs.getResponse().getContentAsString();

        for (String[] caso : new String[][] {
                {"/api/cursos", "post"}, {"/api/tutors", "post"}, {"/api/instrumentos", "post"},
                {"/api/sesiones", "post"}, {"/api/auth/registro", "post"}}) {
            Object ejemplo = JsonPath.read(json,
                    "$.paths['" + caso[0] + "']." + caso[1] + ".requestBody.content['application/json'].example");
            String cuerpo = new tools.jackson.databind.ObjectMapper().writeValueAsString(ejemplo);
            String ruta = Nulos.texto(caso[0]);
            mvc.perform(post(ruta).header("Authorization", bearer()).contentType(JSON).content(Nulos.noNulo(cuerpo)))
                    .andExpect(status().isCreated());
        }
    }

    // ---------------------------------------------------------------- roles

    @Test
    @DisplayName("Un USER puede registrar, pero al eliminar recibe 403")
    void userNoPuedeEliminar() throws Exception {
        mvc.perform(post("/api/auth/registro").contentType(JSON)
                        .content("{\"username\":\"maria\",\"password\":\"maria123\",\"email\":\"maria@test.com\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rol").value("USER"))
                .andExpect(jsonPath("$.password").doesNotExist());

        String tokenUser = login("maria", "maria123");
        long id = crearCurso(tokenUser, "ROL-1", "ACTIVO");

        mvc.perform(delete("/api/cursos/" + id).header("Authorization", "Bearer " + tokenUser))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
        mvc.perform(delete("/api/cursos/" + id).header("Authorization", bearer()))
                .andExpect(status().isNoContent());
    }

    // ---------------------------------------------------------------- CRUD y reglas de negocio

    @Test
    @DisplayName("CRUD de curso con validacion de codigo unico")
    void crudCurso() throws Exception {
        long id = crearCurso(tokenAdmin, "crud-1", "ACTIVO");
        mvc.perform(get("/api/cursos/" + id).header("Authorization", bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.codigoCurso").value("CRUD-1"));

        // Codigo repetido (sin importar mayusculas) -> 400
        mvc.perform(post("/api/cursos").header("Authorization", bearer()).contentType(JSON)
                        .content(cursoJson("Crud-1", "ACTIVO")))
                .andExpect(status().isBadRequest());

        // Al editar no se puede usar el codigo de otro curso -> 400
        long otro = crearCurso(tokenAdmin, "crud-2", "ACTIVO");
        mvc.perform(put("/api/cursos/" + otro).header("Authorization", bearer()).contentType(JSON)
                        .content(cursoJson("CRUD-1", "ACTIVO")))
                .andExpect(status().isBadRequest())
                .andExpect(cuerpoContiene("otro curso"));

        mvc.perform(delete("/api/cursos/" + id).header("Authorization", bearer())).andExpect(status().isNoContent());
        mvc.perform(get("/api/cursos/" + id).header("Authorization", bearer())).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("El id enviado en el cuerpo se ignora al crear (ejemplo de Swagger con id 0)")
    void crearIgnoraId() throws Exception {
        long id = crearConId("/api/tutors",
                "{\"id\":0,\"nombre\":\"Ana\",\"especialidad\":\"Piano\",\"telefono\":\"987654321\",\"email\":\"ana@test.com\"}");
        assertTrue(id > 0, "La base de datos debe generar el id");
    }

    @Test
    @DisplayName("Validaciones de campos responden 400 con el detalle")
    void validacionCampos() throws Exception {
        mvc.perform(post("/api/tutors").header("Authorization", bearer()).contentType(JSON)
                        .content("{\"nombre\":\"\",\"especialidad\":\"Piano\",\"telefono\":\"123\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details.length()").value(2));
        mvc.perform(post("/api/cursos").header("Authorization", bearer()).contentType(JSON)
                        .content("{\"nombre\":\"X\",\"estado\":\"NO_EXISTE\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Reglas de sesiones: curso inactivo, fecha realizada e instrumento en uso")
    void reglasSesion() throws Exception {
        long cursoInactivo = crearCurso(tokenAdmin, "SES-INA", "INACTIVO");
        long curso = crearCurso(tokenAdmin, "SES-ACT", "ACTIVO");
        long tutor = crearConId("/api/tutors",
                "{\"nombre\":\"Luis\",\"especialidad\":\"Violin\",\"telefono\":\"912345678\"}");
        long instrumento = crearConId("/api/instrumentos",
                "{\"codigo\":\"ses-inst\",\"nombre\":\"Atril\",\"stock\":3,\"precio\":20}");
        String unInstrumento = "[{\"id\":" + instrumento + "}]";

        // No se programan sesiones en cursos INACTIVOS
        mvc.perform(post("/api/sesiones").header("Authorization", bearer()).contentType(JSON)
                        .content(sesionJson(cursoInactivo, tutor, unInstrumento, "PENDIENTE", null)))
                .andExpect(status().isBadRequest())
                .andExpect(cuerpoContiene("INACTIVO"));

        // COMPLETADA sin fecha realizada -> 400
        mvc.perform(post("/api/sesiones").header("Authorization", bearer()).contentType(JSON)
                        .content(sesionJson(curso, tutor, unInstrumento, "COMPLETADA", null)))
                .andExpect(status().isBadRequest());

        // Fecha realizada anterior a la programada -> 400
        mvc.perform(post("/api/sesiones").header("Authorization", bearer()).contentType(JSON)
                        .content(sesionJson(curso, tutor, unInstrumento, "COMPLETADA", "2024-04-01")))
                .andExpect(status().isBadRequest());

        // Sesion valida; el instrumento repetido se guarda una sola vez
        String repetido = "[{\"id\":" + instrumento + "},{\"id\":" + instrumento + "}]";
        long sesion = crearConId("/api/sesiones", sesionJson(curso, tutor, repetido, "COMPLETADA", "2024-05-02"));
        mvc.perform(get("/api/sesiones/" + sesion).header("Authorization", bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.instrumentos.length()").value(1))
                .andExpect(jsonPath("$.curso.codigoCurso").value("SES-ACT"));

        // Un instrumento asignado a una sesion no se puede eliminar
        mvc.perform(delete("/api/instrumentos/" + instrumento).header("Authorization", bearer()))
                .andExpect(status().isBadRequest())
                .andExpect(cuerpoContiene("asignado"));

        mvc.perform(delete("/api/sesiones/" + sesion).header("Authorization", bearer()))
                .andExpect(status().isNoContent());
        mvc.perform(delete("/api/instrumentos/" + instrumento).header("Authorization", bearer()))
                .andExpect(status().isNoContent());
    }

    // ---------------------------------------------------------------- paginacion

    @Test
    @DisplayName("Paginacion de cursos: pagina, tamano, orden, busqueda y filtro por estado")
    void paginacionCursos() throws Exception {
        for (int i = 1; i <= 12; i++) {
            String codigo = "PAG-" + (i < 10 ? "0" + i : "" + i);
            crearCurso(tokenAdmin, codigo, i % 3 == 0 ? "EN_DESARROLLO" : "ACTIVO");
        }

        mvc.perform(get("/api/cursos/paginado?buscar=pag-&page=1&size=5&sort=codigoCurso,asc")
                        .header("Authorization", bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(5))
                .andExpect(jsonPath("$.content[0].codigoCurso").value("PAG-06"))
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.size").value(5))
                .andExpect(jsonPath("$.totalElements").value(12))
                .andExpect(jsonPath("$.totalPages").value(3))
                .andExpect(jsonPath("$.first").value(false))
                .andExpect(jsonPath("$.last").value(false))
                .andExpect(jsonPath("$.sort").value("codigoCurso,asc"));

        mvc.perform(get("/api/cursos/paginado?buscar=PAG&estado=EN_DESARROLLO").header("Authorization", bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(4));

        // El tamano maximo es 50 aunque pidan mas
        mvc.perform(get("/api/cursos/paginado?size=500").header("Authorization", bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size").value(50));

        // Ordenar por un campo no permitido -> 400 (no 500)
        mvc.perform(get("/api/cursos/paginado?sort=password,asc").header("Authorization", bearer()))
                .andExpect(status().isBadRequest())
                .andExpect(cuerpoContiene("No se puede ordenar"));
    }

    @Test
    @DisplayName("Los cuatro modulos exponen /paginado")
    void paginadoEnTodosLosModulos() throws Exception {
        for (String modulo : new String[] {"cursos", "tutors", "instrumentos", "sesiones"}) {
            mvc.perform(get("/api/" + modulo + "/paginado?page=0&size=3").header("Authorization", bearer()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content").isArray())
                    .andExpect(jsonPath("$.size").value(3));
        }
    }

    // ---------------------------------------------------------------- utilidades

    private String bearer() {
        return "Bearer " + tokenAdmin;
    }

    private static ResultMatcher cuerpoContiene(String texto) {
        return resultado -> {
            String cuerpo = resultado.getResponse().getContentAsString();
            assertTrue(cuerpo.contains(texto), "La respuesta deberia contener '" + texto + "': " + cuerpo);
        };
    }

    private String login(String username, String password) throws Exception {
        MvcResult res = mvc.perform(post("/api/auth/login").contentType(JSON)
                        .content("{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andReturn();
        String token = JsonPath.read(res.getResponse().getContentAsString(), "$.token");
        return Nulos.noNulo(token);
    }

    private long crearCurso(String token, String codigo, String estado) throws Exception {
        MvcResult res = mvc.perform(post("/api/cursos").header("Authorization", "Bearer " + token)
                        .contentType(JSON).content(cursoJson(codigo, estado)))
                .andExpect(status().isCreated())
                .andReturn();
        return idDe(res);
    }

    private long crearConId(String url, String json) throws Exception {
        MvcResult res = mvc.perform(post(url).header("Authorization", bearer()).contentType(JSON).content(json))
                .andExpect(status().isCreated())
                .andReturn();
        return idDe(res);
    }

    private static long idDe(MvcResult res) throws Exception {
        Number id = JsonPath.read(res.getResponse().getContentAsString(), "$.id");
        return Nulos.noNulo(id).longValue();
    }

    private static String cursoJson(String codigo, String estado) {
        return "{\"nombre\":\"Curso " + codigo + "\",\"descripcionCorto\":\"Descripcion\",\"codigoCurso\":\""
                + codigo + "\",\"fechaCreacion\":\"2024-01-15\",\"estado\":\"" + estado + "\"}";
    }

    private static String sesionJson(long curso, long tutor, String instrumentos, String estado,
                                     @Nullable String fechaRealizada) {
        String realizada = fechaRealizada == null ? "null" : "\"" + fechaRealizada + "\"";
        return "{\"descripcion\":\"Clase de prueba automatizada\",\"fechaProgramada\":\"2024-05-01\","
                + "\"fechaRealizada\":" + realizada + ",\"estado\":\"" + estado + "\",\"curso\":{\"id\":" + curso
                + "},\"tutor\":{\"id\":" + tutor + "},\"instrumentos\":" + instrumentos + "}";
    }
}
