package co.edu.usta.schoolsports.adapter.in.rest;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.javalin.json.JsonMapper;

import java.lang.reflect.Type;

/**
 * Lets Javalin read and write JSON with the same Jackson ObjectMapper that
 * Spring Boot already configures (Java dates as "yyyy-MM-dd", etc.).
 */
public class JacksonJsonMapper implements JsonMapper {

    private final ObjectMapper objectMapper;

    public JacksonJsonMapper(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public String toJsonString(Object obj, Type type) {
        try {
            return objectMapper.writerFor(objectMapper.constructType(type)).writeValueAsString(obj);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("No se pudo convertir la respuesta a JSON", ex);
        }
    }

    @Override
    public <T> T fromJsonString(String json, Type targetType) {
        try {
            return objectMapper.readValue(json, objectMapper.constructType(targetType));
        } catch (JsonProcessingException ex) {
            throw new InvalidJsonException("El cuerpo de la petición no es un JSON válido: " + ex.getOriginalMessage());
        }
    }

    /** Invalid JSON sent by the client: answered with HTTP 400. */
    public static class InvalidJsonException extends RuntimeException {
        public InvalidJsonException(String message) {
            super(message);
        }
    }
}
