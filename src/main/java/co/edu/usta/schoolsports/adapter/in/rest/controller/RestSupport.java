package co.edu.usta.schoolsports.adapter.in.rest.controller;

import co.edu.usta.schoolsports.core.exception.DomainException;
import io.javalin.http.Context;

/** Small helpers shared by the REST controllers. */
final class RestSupport {

    private RestSupport() {
    }

    static Long pathId(Context ctx) {
        try {
            return Long.parseLong(ctx.pathParam("id"));
        } catch (NumberFormatException ex) {
            throw new DomainException("El id debe ser un número entero");
        }
    }

    static <T> T required(T value, String field) {
        if (value == null) {
            throw new DomainException("El campo '" + field + "' es obligatorio");
        }
        return value;
    }
}
