package co.edu.usta.schoolsports.config;

import co.edu.usta.schoolsports.adapter.in.rest.JavalinRestServer;
import co.edu.usta.schoolsports.adapter.in.rest.controller.EquipmentRestController;
import co.edu.usta.schoolsports.adapter.in.rest.controller.LoanRestController;
import co.edu.usta.schoolsports.adapter.in.rest.controller.ReportRestController;
import co.edu.usta.schoolsports.adapter.in.rest.controller.StudentRestController;
import co.edu.usta.schoolsports.adapter.out.pdf.OpenPdfReportGenerator;
import co.edu.usta.schoolsports.adapter.out.persistence.repository.JdbiEquipmentRepository;
import co.edu.usta.schoolsports.adapter.out.persistence.repository.JdbiLoanRepository;
import co.edu.usta.schoolsports.adapter.out.persistence.repository.JdbiStudentRepository;
import co.edu.usta.schoolsports.core.service.EquipmentService;
import co.edu.usta.schoolsports.core.service.LoanService;
import co.edu.usta.schoolsports.core.service.ReportService;
import co.edu.usta.schoolsports.core.service.StudentService;
import co.edu.usta.schoolsports.port.in.EquipmentUseCase;
import co.edu.usta.schoolsports.port.in.LoanUseCase;
import co.edu.usta.schoolsports.port.in.ReportUseCase;
import co.edu.usta.schoolsports.port.in.StudentUseCase;
import co.edu.usta.schoolsports.port.out.EquipmentRepositoryPort;
import co.edu.usta.schoolsports.port.out.LoanRepositoryPort;
import co.edu.usta.schoolsports.port.out.ReportGeneratorPort;
import co.edu.usta.schoolsports.port.out.StudentRepositoryPort;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.jdbi.v3.core.Jdbi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;
import java.time.Clock;
import java.time.ZoneId;

/**
 * Composition root: here (and only here) the adapters are connected to the
 * ports. The core classes have no Spring annotations; Spring creates them
 * through these @Bean methods.
 */
@Configuration
public class BeanConfiguration {

    // ---------------- infrastructure ----------------

    @Bean
    public Jdbi jdbi(DataSource dataSource) {
        return Jdbi.create(dataSource);
    }

    @Bean
    public Clock clock(@Value("${app.time-zone:America/Bogota}") String zone) {
        return Clock.system(ZoneId.of(zone));
    }

    // ---------------- output adapters (implement output ports) ----------------

    @Bean
    public StudentRepositoryPort studentRepository(Jdbi jdbi) {
        return new JdbiStudentRepository(jdbi);
    }

    @Bean
    public EquipmentRepositoryPort equipmentRepository(Jdbi jdbi) {
        return new JdbiEquipmentRepository(jdbi);
    }

    @Bean
    public LoanRepositoryPort loanRepository(Jdbi jdbi) {
        return new JdbiLoanRepository(jdbi);
    }

    @Bean
    public ReportGeneratorPort reportGenerator(@Value("${app.school-name}") String schoolName) {
        return new OpenPdfReportGenerator(schoolName);
    }

    // ---------------- core services (implement input ports) ----------------

    @Bean
    public StudentUseCase studentUseCase(StudentRepositoryPort studentRepository) {
        return new StudentService(studentRepository);
    }

    @Bean
    public EquipmentUseCase equipmentUseCase(EquipmentRepositoryPort equipmentRepository) {
        return new EquipmentService(equipmentRepository);
    }

    @Bean
    public LoanUseCase loanUseCase(LoanRepositoryPort loanRepository, StudentRepositoryPort studentRepository,
                                   EquipmentRepositoryPort equipmentRepository, Clock clock) {
        return new LoanService(loanRepository, studentRepository, equipmentRepository, clock);
    }

    @Bean
    public ReportUseCase reportUseCase(LoanRepositoryPort loanRepository, ReportGeneratorPort reportGenerator, Clock clock) {
        return new ReportService(loanRepository, reportGenerator, clock);
    }


    @Bean(initMethod = "start", destroyMethod = "stop")
    public JavalinRestServer javalinRestServer(@Value("${app.rest.port:7171}") int port,
                                               @Value("${app.rest.api-key}") String apiKey,
                                               ObjectMapper objectMapper,
                                               StudentUseCase studentUseCase,
                                               EquipmentUseCase equipmentUseCase,
                                               LoanUseCase loanUseCase,
                                               ReportUseCase reportUseCase) {
        return new JavalinRestServer(port, apiKey, objectMapper,
                new StudentRestController(studentUseCase),
                new EquipmentRestController(equipmentUseCase),
                new LoanRestController(loanUseCase),
                new ReportRestController(reportUseCase));
    }
}
