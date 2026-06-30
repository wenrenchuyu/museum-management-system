package com.museum.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private JwtAuthFilter jwtAuthFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .cors(cors -> {}) // 启用跨域（由 CorsConfig 提供具体配置）
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                // 登录接口公开
                .requestMatchers("/api/auth/login").permitAll()
                // 朝代下拉列表：所有认证用户
                .requestMatchers(HttpMethod.GET, "/api/dynasties/**").authenticated()
                // 看板 GET：所有认证用户
                .requestMatchers(HttpMethod.GET, "/api/dashboard/**").authenticated()
                // 文物：GET 所有用户，POST/PUT/DELETE 仅 admin
                .requestMatchers(HttpMethod.GET, "/api/artifacts/**").authenticated()
                .requestMatchers(HttpMethod.POST, "/api/artifacts/**").hasRole("MUSEUM_ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/artifacts/**").hasRole("MUSEUM_ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/artifacts/**").hasRole("MUSEUM_ADMIN")
                // 展厅：GET 所有用户，写操作仅 admin
                .requestMatchers(HttpMethod.GET, "/api/halls/**").authenticated()
                .requestMatchers(HttpMethod.POST, "/api/halls/**").hasRole("MUSEUM_ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/halls/**").hasRole("MUSEUM_ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/halls/**").hasRole("MUSEUM_ADMIN")
                // 借展：GET 所有用户，写操作仅 admin
                .requestMatchers(HttpMethod.GET, "/api/borrow/**").authenticated()
                .requestMatchers(HttpMethod.POST, "/api/borrow/**").hasRole("MUSEUM_ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/borrow/**").hasRole("MUSEUM_ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/borrow/**").hasRole("MUSEUM_ADMIN")
                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
