package com.proyecto.backend.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Documentacion OpenAPI (Swagger UI en /swagger-ui.html).
 * Define el esquema "bearerAuth" para que aparezca el boton Authorize (candado):
 * se pega el token del login y Swagger lo envia como "Authorization: Bearer ..." en cada peticion.
 */
@Configuration
public class CustomSwaggerConfig {

    public static final String BEARER_AUTH = "bearerAuth";

        private static final String DESCRIPCION = """
            API REST del sistema STRINMING (ODS 9: Industria, Innovacion e Infraestructura).

            **Como probar los endpoints protegidos:**
            1. Ejecuta `POST /api/auth/login` con el usuario `admin` y su contraseña (la define la variable ADMIN_PASSWORD), o con una cuenta creada en `POST /api/auth/registro`.
            2. Copia el valor de `token` de la respuesta (sin comillas).
            3. Pulsa el boton **Authorize** (candado), pega el token y confirma.

            **Roles:** ADMIN puede todo; USER puede consultar, registrar y editar, pero no eliminar (403).

            **Paginacion:** los endpoints `/paginado` aceptan `page` (desde 0), `size` (1 a 50),
            `sort` (ej. `nombre,asc`) y `buscar` (texto libre).""";

    @Bean
    OpenAPI customOpenAPI() {
        Contact contacto = new Contact();
        contacto.setName("Grupo 02 - Proyecto Integrador");
        contacto.setUrl("https://online-music-tutor.netlify.app");
        Info info = new Info();
        info.setTitle("STRINMING API - Gestion de Tutorias Musicales");
        info.setDescription(DESCRIPCION);
        info.setVersion("3.0.0");
        info.setContact(contacto);

        SecurityScheme esquemaJwt = new SecurityScheme();
        esquemaJwt.setName(BEARER_AUTH);
        esquemaJwt.setType(SecurityScheme.Type.HTTP);
        esquemaJwt.setScheme("bearer");
        esquemaJwt.setBearerFormat("JWT");
        esquemaJwt.setDescription("Pega solo el token (sin la palabra Bearer).");

        Components componentes = new Components();
        componentes.addSecuritySchemes(BEARER_AUTH, esquemaJwt);

        SecurityRequirement requisito = new SecurityRequirement();
        requisito.addList(BEARER_AUTH);

        OpenAPI openApi = new OpenAPI();
        openApi.setInfo(info);
        openApi.setComponents(componentes);
        openApi.addSecurityItem(requisito);
        return openApi;
    }
}
