package co.edu.usta.schoolsports.adapter.in.rest;

import co.edu.usta.schoolsports.adapter.in.rest.controller.EquipmentRestController;
import co.edu.usta.schoolsports.adapter.in.rest.controller.LoanRestController;
import co.edu.usta.schoolsports.adapter.in.rest.controller.ReportRestController;
import co.edu.usta.schoolsports.adapter.in.rest.controller.StudentRestController;
import co.edu.usta.schoolsports.adapter.in.rest.dto.ErrorResponse;
import co.edu.usta.schoolsports.core.exception.DomainException;
import co.edu.usta.schoolsports.core.exception.NotFoundException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.javalin.Javalin;
import io.javalin.http.Context;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;

/**
 * Input adapter: REST API built with Javalin 7.
 * It runs on its own port (7171 by default) next to the Spring web views (8080).
 * Every route calls an input port; there is no business logic here.
 */
public class JavalinRestServer {

    private static final Logger log = LoggerFactory.getLogger(JavalinRestServer.class);
    private static final String API_KEY_HEADER = "X-API-KEY";

    private final int port;
    private final String apiKey;
    private final ObjectMapper objectMapper;
    private final StudentRestController students;
    private final EquipmentRestController equipment;
    private final LoanRestController loans;
    private final ReportRestController reports;
    private Javalin app;

    public JavalinRestServer(int port, String apiKey, ObjectMapper objectMapper,
                             StudentRestController students, EquipmentRestController equipment,
                             LoanRestController loans, ReportRestController reports) {
        this.port = port;
        this.apiKey = apiKey;
        this.objectMapper = objectMapper;
        this.students = students;
        this.equipment = equipment;
        this.loans = loans;
        this.reports = reports;
    }

    public void start() {
        app = Javalin.create(config -> {
            config.jetty.port = port;
            config.jsonMapper(new JacksonJsonMapper(objectMapper));

            // ---- simple API key protection for every /api route ----
            config.routes.before("/api/*", this::checkApiKey);

            // ---- routes ----
            config.routes.get("/", ctx -> ctx.redirect("/api"));
            config.routes.get("/api", this::index);
            config.routes.get("/api/health", ctx -> ctx.json(java.util.Map.of("status", "UP")));

            config.routes.get("/api/students", students::list);
            config.routes.get("/api/students/{id}", students::get);
            config.routes.post("/api/students", students::create);
            config.routes.put("/api/students/{id}", students::update);

            config.routes.get("/api/equipment", equipment::list);
            config.routes.get("/api/equipment/{id}", equipment::get);
            config.routes.post("/api/equipment", equipment::create);
            config.routes.put("/api/equipment/{id}", equipment::update);

            config.routes.get("/api/loans", loans::list);
            config.routes.get("/api/loans/overdue", loans::overdue);
            config.routes.get("/api/loans/{id}", loans::get);
            config.routes.post("/api/loans", loans::create);
            config.routes.patch("/api/loans/{id}/return", loans::giveBack);
            config.routes.patch("/api/loans/{id}/lost", loans::reportLost);

            config.routes.get("/api/reports/loans", reports::loans);
            config.routes.get("/api/reports/loans/{id}/receipt", reports::receipt);

            // ---- errors: domain exceptions become HTTP status codes ----
            config.routes.exception(InvalidApiKeyException.class, (e, ctx) -> error(ctx, 401, "Unauthorized", e.getMessage()));
            config.routes.exception(NotFoundException.class, (e, ctx) -> error(ctx, 404, "Not Found", e.getMessage()));
            config.routes.exception(DomainException.class, (e, ctx) -> error(ctx, 400, "Bad Request", e.getMessage()));
            config.routes.exception(JacksonJsonMapper.InvalidJsonException.class,
                    (e, ctx) -> error(ctx, 400, "Bad Request", e.getMessage()));
            config.routes.exception(Exception.class, (e, ctx) -> {
                log.error("Error inesperado en {} {}", ctx.method(), ctx.path(), e);
                error(ctx, 500, "Internal Server Error", "Ocurrió un error inesperado en el servidor");
            });
        }).start();
        log.info("API REST (Javalin) escuchando en http://localhost:{}/api", port);
    }

    public void stop() {
        if (app != null) {
            app.stop();
        }
    }

    private void checkApiKey(Context ctx) {
        if (ctx.path().equals("/api/health") || ctx.path().equals("/api") || ctx.path().equals("/api/")) {
            return;
        }
        if (!apiKey.equals(ctx.header(API_KEY_HEADER))) {
            throw new InvalidApiKeyException();
        }
    }

    /** GET /api (public): describes the API so it can be explored from the browser. */
    private void index(Context ctx) {
        java.util.Map<String, Object> info = new java.util.LinkedHashMap<>();
        info.put("name", "School sports equipment loans - REST API");
        info.put("auth", "Send the header " + API_KEY_HEADER + " in every request (except /api and /api/health)");
        info.put("endpoints", java.util.List.of(
                "GET    /api/health",
                "GET    /api/students",
                "GET    /api/students/{id}",
                "POST   /api/students",
                "PUT    /api/students/{id}",
                "GET    /api/equipment",
                "GET    /api/equipment/{id}",
                "POST   /api/equipment",
                "PUT    /api/equipment/{id}",
                "GET    /api/loans?status=ACTIVE|RETURNED|LOST",
                "GET    /api/loans/overdue",
                "GET    /api/loans/{id}",
                "POST   /api/loans",
                "PATCH  /api/loans/{id}/return",
                "PATCH  /api/loans/{id}/lost",
                "GET    /api/reports/loans?from=yyyy-MM-dd&to=yyyy-MM-dd&status=",
                "GET    /api/reports/loans/{id}/receipt"));
        ctx.json(info);
    }

    private static void error(Context ctx, int status, String error, String message) {
        ctx.status(status).json(new ErrorResponse(status, error, message, ctx.path(), LocalDateTime.now()));
    }

    /** Request without the right X-API-KEY header. */
    static class InvalidApiKeyException extends RuntimeException {
        InvalidApiKeyException() {
            super("Falta el encabezado " + API_KEY_HEADER + " o su valor no es correcto");
        }
    }
}
