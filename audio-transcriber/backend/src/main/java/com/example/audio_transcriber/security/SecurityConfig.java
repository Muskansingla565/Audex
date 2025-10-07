//    package com.example.audio_transcriber.security;
//
//    import org.springframework.context.annotation.Bean;
//    import org.springframework.context.annotation.Configuration;
//    import org.springframework.beans.factory.annotation.Autowired;
//
//    import org.springframework.http.HttpMethod;
//    import org.springframework.security.authentication.AuthenticationManager;
//    import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
//
//    import org.springframework.security.config.annotation.web.builders.HttpSecurity;
//    import org.springframework.security.config.http.SessionCreationPolicy;
//
//    import org.springframework.security.web.SecurityFilterChain;
//    import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
//    import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
//
//    @Configuration
//    public class SecurityConfig {
//
//        private final JwtAuthenticationFilter jwtFilter;
//
//        @Autowired
//        public SecurityConfig(JwtAuthenticationFilter jwtFilter) {
//            this.jwtFilter = jwtFilter;
//        }
//
//        @Bean
//        public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
//            http.csrf(csrf -> csrf.disable())
//                    .authorizeHttpRequests(auth -> auth
//                            .requestMatchers("/api/auth/**").permitAll()  // allow signup & login
//                            .requestMatchers("/api/admin/**").hasRole("ADMIN")
//                            .requestMatchers("/api/user/**").hasAnyRole("USER","ADMIN")
//                            .requestMatchers(HttpMethod.POST, "/api/audio/upload").hasAnyRole("USER", "ADMIN")// any logged-in user can upload audio
//                            .anyRequest().authenticated()
//                    )
//                    .sessionManagement(sess -> sess.sessionCreationPolicy(SessionCreationPolicy.STATELESS));
//
//            // register JWT filter
//            http.addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);
//
//            return http.build();
//        }
//
//        // keep password encoder available for controllers/services
//        @Bean
//        public BCryptPasswordEncoder passwordEncoder() {
//            return new BCryptPasswordEncoder();
//        }
//
//        // keep the authentication manager bean (some parts may depend on it)
//        @Bean
//        public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
//            return authConfig.getAuthenticationManager();
//        }
//    }


package com.example.audio_transcriber.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.cors.CorsConfigurationSource;

import java.util.List;

@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtFilter;

    @Autowired
    public SecurityConfig(JwtAuthenticationFilter jwtFilter) {
        this.jwtFilter = jwtFilter;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .authorizeHttpRequests(auth -> auth
                        // allow everything (for now, while developing)
                        .anyRequest().permitAll()
                )
                .sessionManagement(sess -> sess.sessionCreationPolicy(SessionCreationPolicy.STATELESS));

        // keep JWT filter, but it won’t block since everything is permitted
        http.addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    // ✅ CORS config for frontend on port 5173
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("http://localhost:5173"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }
}
