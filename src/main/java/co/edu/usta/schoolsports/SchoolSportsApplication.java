package co.edu.usta.schoolsports;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point. Starts:
 *  - the HTML views (Spring MVC + Thymeleaf) on http://localhost:8080
 *  - the REST API (Javalin) on http://localhost:7171/api
 */
@SpringBootApplication
public class SchoolSportsApplication {

    public static void main(String[] args) {
        SpringApplication.run(SchoolSportsApplication.class, args);
    }
}
