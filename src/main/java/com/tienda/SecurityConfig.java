package com.tienda;

import com.tienda.controller.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    //Se definen las rutas que tiene el sistema y los roles que tienen acceso
    //Rutas públicas... todos tienen acceso
    public static final String[] PUBLIC_URLS = {
        "/", "/index", "/consultas/**", "/registro/**", "/carrito/**",
        "/login", "/acceso_denegado",
        "/fav/**", "/css/**", "/js/**", "/webjars/**"
    };
    //Rutas que tiene acceso el perfil USUARIO -autenticado-
    public static final String[] USUARIO_URLS = {
        "/facturar/carrito"
    };
    //Rutas que tiene acceso el perfil VENDEDOR o ADMIN
    public static final String[] VENDEDOR_OR_ADMIN_URLS = {
        "/categoria/listado", "/producto/listado", "/usuario/listado"
    };
    //Rutas que tiene acceso el perfil ADMIN
    public static final String[] ADMIN_URLS = {
        "/categoria/**", "/producto/**", "/usuario/**", "/admin/**"
    };

    //Se define el método que establece los niveles de autorización y autenticación...
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(request -> request
                .requestMatchers(PUBLIC_URLS).permitAll()
                .requestMatchers(USUARIO_URLS).hasRole("USUARIO")
                .requestMatchers(VENDEDOR_OR_ADMIN_URLS).hasAnyRole("VENDEDOR", "ADMIN")
                .requestMatchers(ADMIN_URLS).hasRole("ADMIN")
                .anyRequest().authenticated()
        ).formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .defaultSuccessUrl("/", true)
                .failureUrl("/login?error=true")
                .permitAll()
        ).logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout=true")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
        ).exceptionHandling(exceptions -> exceptions
                .accessDeniedPage("/acceso_denegado")
        ).sessionManagement(session -> session
                .maximumSessions(1)
                .maxSessionsPreventsLogin(false)
        );
        return http.build();
    }

    //Se crea un método para generar textos encriptados
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
    
    //Se crean 3 usuario con roles para el sistema
    @Bean
    public UserDetailsService users(PasswordEncoder passwordEncoder) {
        UserDetails usuario1 = User.builder().username("juan")
                .password(passwordEncoder.encode("123"))
                .roles("ADMIN")
                .build();
        
        UserDetails usuario2 = User.builder().username("rebeca")
                .password(passwordEncoder.encode("456"))
                .roles("VENDEDOR")
                .build();
        
        UserDetails usuario3 = User.builder().username("pedro")
                .password(passwordEncoder.encode("789"))
                .roles("USUARIO")
                .build();
        return new InMemoryUserDetailsManager(usuario1, usuario2, usuario3);
    }
    
}
