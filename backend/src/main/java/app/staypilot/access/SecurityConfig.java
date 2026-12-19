package app.staypilot.access;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;

@Configuration
class SecurityConfig {
    @Bean
    PasswordEncoder encoder() {
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    UserDetailsService users(JdbcClient db) {
        return login -> db.sql("SELECT password_hash FROM app_user WHERE login = ? AND active")
                .param(login).query(String.class).optional()
                .map(hash -> User.withUsername(login).password(hash).roles("STAFF").build())
                .orElseThrow(() -> new UsernameNotFoundException("Invalid login"));
    }

    @Bean
    SecurityFilterChain security(HttpSecurity http) throws Exception {
        String session = "/api/v1/session";
        return http
                .authorizeHttpRequests(auth -> auth
                        .dispatcherTypeMatchers(jakarta.servlet.DispatcherType.ERROR).permitAll()
                        .requestMatchers(HttpMethod.GET, "/", "/index.html", "/*.js", "/*.css",
                                "/favicon.ico", "/api/v1/ready", "/api/v1/csrf").permitAll()
                        .requestMatchers("/api/v1/**").authenticated()
                        .anyRequest().denyAll())
                .requestCache(cache -> cache.disable())
                .exceptionHandling(errors -> errors.authenticationEntryPoint(
                        (request, response, error) -> response.setStatus(401)))
                .formLogin(form -> form.loginProcessingUrl(session).usernameParameter("login")
                        .successHandler((request, response, user) -> response.setStatus(200))
                        .failureHandler((request, response, error) -> response.setStatus(401)))
                .logout(logout -> logout.logoutRequestMatcher(
                                PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.DELETE, session))
                        .deleteCookies("STAYPILOT_SESSION")
                        .logoutSuccessHandler((request, response, user) -> response.setStatus(204)))
                .build();
    }
}
