package com.lostpet.backend;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.access.expression.SecurityExpressionHandler;
import org.springframework.security.access.hierarchicalroles.RoleHierarchy;
import org.springframework.security.access.hierarchicalroles.RoleHierarchyImpl;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.FilterInvocation;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.expression.DefaultWebSecurityExpressionHandler;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

@Configuration
class SecurityConfig {

    @Autowired
    private UserDetailsService userDetailsService;

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .cors(Customizer.withDefaults())
            .authorizeHttpRequests(
                request ->
                    request
                        .requestMatchers(
                            new AntPathRequestMatcher("/users", "POST")
                        )
                        .permitAll() // Allow POST requests to /user without authentication
                        .requestMatchers(
                            new AntPathRequestMatcher(
                                "/users/registration-confirm",
                                "GET"
                            )
                        )
                        .permitAll() // Allow POST requests to /user without authentication
                        .requestMatchers(
                            new AntPathRequestMatcher("/users", "GET")
                        )
                        .hasRole("ADMIN")
                        .requestMatchers(
                            new AntPathRequestMatcher("/users/**", "PUT")
                        )
                        .hasRole("ADMIN")
                        .requestMatchers(
                            new AntPathRequestMatcher("/requests", "GET")
                        )
                        .hasRole("ADMIN")
                        .requestMatchers(
                            new AntPathRequestMatcher("/requests", "POST")
                        )
                        .hasRole("ADMIN")
                        .anyRequest()
                        .authenticated() // Ensures all requests are authenticated.
            )
            .httpBasic(Customizer.withDefaults());
        return http.build();
    }

    @Bean
    public SecurityExpressionHandler<
        FilterInvocation
    > customWebSecurityExpressionHandler() {
        DefaultWebSecurityExpressionHandler expressionHandler =
            new DefaultWebSecurityExpressionHandler();
        expressionHandler.setRoleHierarchy(roleHierarchy());
        return expressionHandler;
    }

    @Bean
    public RoleHierarchy roleHierarchy() {
        RoleHierarchyImpl roleHierarchy = new RoleHierarchyImpl();
        String hierarchy = "ROLE_ADMIN > ROLE_STAFF \n ROLE_STAFF > ROLE_USER";
        roleHierarchy.setHierarchy(hierarchy);
        return roleHierarchy;
    }
}
