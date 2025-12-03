package com.rollerspeed.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

@Configuration
public class SecurityConfig {

    // Configuración de autorización: secciones públicas y rutas protegidas por rol.
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(
                    "/", "/home", "/mision", "/vision", "/valores", "/servicios", "/eventos", "/corporativo",
                    "/registro/**", "/clases/**", "/test/**",
                    "/css/**", "/js/**", "/images/**", "/webjars/**"
                ).permitAll()
                .requestMatchers("/admin", "/admin/**", "/admins", "/panel", "/dashboard").hasRole("ADMIN")
                .requestMatchers("/instructor", "/instructor/**", "/instructores", "/instructores/**").hasRole("INSTRUCTOR")
                .requestMatchers("/alumno", "/alumno/**", "/alumnos", "/alumnos/**").hasRole("ALUMNO")
                .anyRequest().authenticated()
            )
            // Login personalizado en español y logout con redirección
            .formLogin(login -> login
                .loginPage("/login")
                .successHandler(authenticationSuccessHandler())
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .permitAll()
            );

        return http.build();
    }

    // Usuarios en memoria para la Fase 1 (demo). Contraseñas con {noop} sin cifrar.
    @Bean
    public UserDetailsService userDetailsService() {
        UserDetails admin = User.withUsername("admin")
                .password("{noop}admin123")
                .roles("ADMIN")
                .build();

        UserDetails instructor = User.withUsername("instructor")
                .password("{noop}instructor123")
                .roles("INSTRUCTOR")
                .build();

        UserDetails alumno = User.withUsername("alumno")
                .password("{noop}alumno123")
                .roles("ALUMNO")
                .build();

        return new InMemoryUserDetailsManager(admin, instructor, alumno);
    }

    @Bean
    public AuthenticationSuccessHandler authenticationSuccessHandler() {
        return new CustomAuthSuccessHandler();
    }
}
