package com.pablo.dulceantojo.config;

import com.pablo.dulceantojo.repository.UsuarioRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;

@Configuration
public class SeguridadConfig {
    @Bean
    public PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }

    @Bean
    public UserDetailsService userDetailsService(UsuarioRepository usuarios) {
        return username -> usuarios.findByUsername(username)
            .map(usuario -> User.withUsername(usuario.getUsername())
                .password(usuario.getPassword())
                .disabled(!usuario.isActivo())
                .authorities(AuthorityUtils.createAuthorityList(usuario.getRoles().stream().map(rol -> "ROLE_" + rol.getNombre()).toArray(String[]::new)))
                .build())
            .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(auth -> auth
            .requestMatchers("/", "/css/**", "/js/**", "/img/**", "/login", "/registro/**",
                "/postres/catalogo", "/consultas/postres", "/acceso_denegado", "/error").permitAll()
            .requestMatchers("/carrito/**", "/pedidos/**").hasRole("CLIENTE")
            .requestMatchers("/postres/**", "/categorias/**", "/usuarios/**", "/consultas/reporte").hasRole("ADMIN")
            .anyRequest().authenticated())
            .formLogin(form -> form.loginPage("/login").usernameParameter("username").passwordParameter("password")
                .defaultSuccessUrl("/", true).failureUrl("/login?error=true").permitAll())
            .logout(logout -> logout.logoutUrl("/logout").logoutSuccessUrl("/?logout=true").permitAll())
            .exceptionHandling(ex -> ex.accessDeniedPage("/acceso_denegado"));
        return http.build();
    }
}
