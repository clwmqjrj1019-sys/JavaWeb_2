package com.example.demo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;

@Configuration  
@EnableWebSecurity  
@EnableMethodSecurity  
public class SecurityConfig {
    @Bean  
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
    @Bean  
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth  
            .requestMatchers("/", "/hello", "/detailed_web.html",
            "/login", "/signup", "/error").permitAll()
            .requestMatchers("/css/**", "/js/**", "/images/**", "/fonts/**").permitAll()
            .requestMatchers("/api/hello").permitAll()
            .requestMatchers("/admin/**",
            "/api/admin/**")
            .hasRole("ADMIN")
            .requestMatchers("/board", "/board/{id:\\d+}").permitAll()  
            .requestMatchers("/uploads/**").permitAll()  
            .requestMatchers("/ws").permitAll()  
            .anyRequest().authenticated())
            .formLogin(form -> form  
            .loginPage("/login")
            .defaultSuccessUrl("/")
            .failureUrl("/login?error")
            .permitAll())
            .logout(logout -> logout  
            .logoutUrl("/logout")  
            .logoutSuccessUrl("/login?logout")  
            .invalidateHttpSession(true)  
            .deleteCookies("JSESSIONID", "remember-me"))  
         
            .httpBasic(Customizer.withDefaults())  
            .csrf(csrf -> csrf.ignoringRequestMatchers("/api/**"))  
            .exceptionHandling(ex -> ex.defaultAuthenticationEntryPointFor(  
            new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED),  
            request -> request.getRequestURI().startsWith("/api/")));
        return http.build();
    }
}
