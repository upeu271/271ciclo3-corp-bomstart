package com.upeu.bomstart.seguridad;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * S13: Spring Security es una cadena de FILTROS que se ejecuta antes que cualquier controlador.
 * Aquí se declara qué rutas son públicas, cuáles piden iniciar sesión y qué rol exige cada una.
 * Las reglas se evalúan EN ORDEN: la primera que coincide gana.
 */
@Configuration
public class SeguridadConfig {

    @Bean
    public SecurityFilterChain cadenaDeFiltros(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(rutas -> rutas
                // 1. Públicas: recursos estáticos, la página de login, la verificación y las páginas de error
                .requestMatchers("/css/**", "/js/**", "/img/**", "/login", "/estado", "/error").permitAll()
                // 2. Ver el catálogo: cualquier usuario con sesión (el vendedor lo necesita para vender)
                .requestMatchers(HttpMethod.GET, "/productos", "/categorias").hasAnyRole("ADMIN", "VENDEDOR")
                // 3. Modificar el catálogo, ver reportes y administrar usuarios: solo ADMIN
                .requestMatchers("/productos/**", "/categorias/**", "/reportes/**", "/usuarios/**").hasRole("ADMIN")
                // 4. Ventas: ADMIN y VENDEDOR
                .requestMatchers("/ventas/**").hasAnyRole("ADMIN", "VENDEDOR")
                // 5. Todo lo demás (por ejemplo, la página de inicio): basta con iniciar sesión
                .anyRequest().authenticated())
            .formLogin(login -> login
                .loginPage("/login")              // nuestra vista, no la de Spring
                .defaultSuccessUrl("/", false)    // vuelve a la página que pidió antes de iniciar sesión
                .failureUrl("/login?error")
                .permitAll())
            .logout(salir -> salir
                .logoutUrl("/logout")             // solo por POST (con token CSRF)
                .logoutSuccessUrl("/login?salir")
                .permitAll())
            .exceptionHandling(e -> e.accessDeniedPage("/acceso-denegado"))  // 403 con nuestra vista
            .sessionManagement(sesion -> sesion.invalidSessionUrl("/login?expirada"));
        // CSRF queda ACTIVADO (por defecto): cada formulario POST debe llevar el token _csrf.
        return http.build();
    }

    /** BCrypt: hash lento y con sal. Dos usuarios con la misma contraseña tienen hashes distintos. */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
