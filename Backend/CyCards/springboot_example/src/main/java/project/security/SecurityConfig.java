package project.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
// import org.springframework.security.config.Customizer; // Keep if needed elsewhere

import java.util.List; // Ensure List is imported

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource())) // Apply CORS config
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED) // Use session-based auth
                )
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/api/users/register").permitAll() // Allow registration
                        .requestMatchers("/api/users/login").permitAll() // Allow login
                        .requestMatchers("/lobby/**").permitAll() // Allow WebSocket LobbyServer
                        .requestMatchers("/lobby-updates/**").permitAll() // (If used elsewhere)
                        .requestMatchers("/chat/**").permitAll() // Allow WebSocket chat
                        .requestMatchers("/game-updates/**").permitAll() // Allow WebSocket game updates
                        .requestMatchers("/api/users/**").permitAll()
                        .requestMatchers("/api/leaderboard/top5").permitAll()  // Allow Leaderboard
                        .requestMatchers("/api/discardpilecard").permitAll()
                        .requestMatchers("/api/p1hand").permitAll()
                        .requestMatchers("/api/p2hand").permitAll()
                        .requestMatchers("/api/p3hand").permitAll()
                        .requestMatchers("/api/p4hand").permitAll()
                        .anyRequest().authenticated() // Require auth for everything else
                );

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of(
                "http://10.0.2.2:8080"// Common Android emulator host address
        ));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS")); // Common methods
        configuration.setAllowedHeaders(List.of("*")); // Allow all standard headers
        configuration.setAllowCredentials(true); // *** ADD THIS LINE - Crucial for cookies ***
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration); // Apply this config to all paths
        return source;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }
}