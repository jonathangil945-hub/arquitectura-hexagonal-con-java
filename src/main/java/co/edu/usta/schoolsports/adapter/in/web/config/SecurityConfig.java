package co.edu.usta.schoolsports.adapter.in.web.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Authentication of the web views (user + password, two roles):
 *  - ADMIN   (coordinador de deportes): manages students and equipment, and everything else.
 *  - TEACHER (docente de educación física): lends, receives equipment and downloads reports.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/css/**", "/login", "/error", "/error/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/students/new", "/students/*/edit",
                        "/equipment/new", "/equipment/*/edit").hasRole("ADMIN")
                .requestMatchers(HttpMethod.POST, "/students", "/students/*",
                        "/equipment", "/equipment/*").hasRole("ADMIN")
                .anyRequest().authenticated())
            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/", true)
                .failureUrl("/login?error")
                .permitAll())
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .permitAll());
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService users(PasswordEncoder encoder,
                                    @Value("${app.security.admin.username}") String adminUser,
                                    @Value("${app.security.admin.password}") String adminPassword,
                                    @Value("${app.security.teacher.username}") String teacherUser,
                                    @Value("${app.security.teacher.password}") String teacherPassword) {
        return new InMemoryUserDetailsManager(
                User.withUsername(adminUser).password(encoder.encode(adminPassword)).roles("ADMIN").build(),
                User.withUsername(teacherUser).password(encoder.encode(teacherPassword)).roles("TEACHER").build());
    }
}
