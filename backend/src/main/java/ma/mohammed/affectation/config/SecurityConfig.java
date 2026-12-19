package ma.mohammed.affectation.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;

import java.security.SecureRandom;

/**
 * Un seul compte administrateur, défini par APP_USERNAME / APP_PASSWORD.
 * Sans mot de passe configuré, un mot de passe aléatoire est généré et affiché dans les logs au démarrage.
 */
@Configuration
public class SecurityConfig {
    private static final Logger log = LoggerFactory.getLogger(SecurityConfig.class);

    @Bean
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    @Bean
    public UserDetailsService users(PasswordEncoder encoder,
                                    @Value("${app.security.username:admin}") String username,
                                    @Value("${app.security.password:}") String password) {
        String pwd = password;
        if (pwd == null || pwd.trim().isEmpty()) {
            pwd = randomPassword();
            log.warn("\n\n  Aucun mot de passe configuré (APP_PASSWORD).\n  Connexion : utilisateur « {} », mot de passe « {} »\n"
                   + "  Ce mot de passe change à chaque démarrage : définis APP_PASSWORD pour le fixer.\n", username, pwd);
        }
        return new InMemoryUserDetailsManager(
            User.withUsername(username).password(encoder.encode(pwd)).roles("ADMIN").build());
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeRequests(a -> a.anyRequest().authenticated())
            .httpBasic(b -> b.realmName("Affectation voitures"))
            // Angular lit le cookie XSRF-TOKEN et renvoie l'en-tête X-XSRF-TOKEN automatiquement.
            .csrf(c -> c.csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse()))
            .headers(h -> h.frameOptions().sameOrigin());
        return http.build();
    }

    private static String randomPassword() {
        String chars = "abcdefghjkmnpqrstuvwxyzABCDEFGHJKLMNPQRSTUVWXYZ23456789";
        SecureRandom r = new SecureRandom();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 14; i++) sb.append(chars.charAt(r.nextInt(chars.length())));
        return sb.toString();
    }
}
