package sv.edu.udb.reservas;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/** RNF01/RNF02: autenticación por rol, contraseñas con BCrypt, CSRF activo y sesión de 20 min. */
@Configuration
public class SecurityConfig {
    @Bean
    SecurityFilterChain filtros(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(a -> a
                .requestMatchers("/css/**", "/img/**", "/login", "/error", "/confirmar/**").permitAll()
                .requestMatchers("/admin/**").hasRole("ADMINISTRADOR")
                .requestMatchers("/clientes/**", "/reservas/**", "/espera/**", "/notificaciones/**").hasAnyRole("ADMINISTRADOR", "RECEPCIONISTA")
                .anyRequest().authenticated())
            .formLogin(f -> f.loginPage("/login").defaultSuccessUrl("/", true).permitAll())
            .logout(l -> l.logoutSuccessUrl("/login"));
        return http.build();
    }

    @Bean PasswordEncoder encoder() { return new BCryptPasswordEncoder(); }

    @Bean
    UserDetailsService usuarios(JdbcTemplate jdbc) {
        return correo -> {
            var lista = jdbc.query("""
                SELECT p.correo, u.clave_hash, r.nombre_rol FROM usuario u
                JOIN persona p ON p.id_persona = u.id_persona JOIN rol r ON r.id_rol = u.id_rol
                WHERE p.correo = ? AND u.estado = 'Activo'""",
                (rs, i) -> User.withUsername(rs.getString(1)).password(rs.getString(2))
                        .roles(rs.getString(3).toUpperCase()).build(), correo);
            if (lista.isEmpty()) throw new UsernameNotFoundException("Usuario no encontrado");
            return lista.get(0);
        };
    }
}
