package com.serre.server.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/**
 * Charge les utilisateurs et leurs rôles (ADMINISTRATEUR / TECHNICIEN)
 * depuis le fichier de configuration users.properties.
 */
@Configuration
public class UsersConfig {

    @Value("${serre.users.file:classpath:users.properties}")
    private String usersFile;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService(ResourceLoader resourceLoader, PasswordEncoder encoder) throws Exception {
        Resource resource = resourceLoader.getResource(usersFile);
        Properties props = new Properties();
        try (InputStream is = resource.getInputStream()) {
            props.load(is);
        }

        List<UserDetails> users = new ArrayList<>();
        for (String username : props.stringPropertyNames()) {
            String[] parts = props.getProperty(username).split(",", 2);
            if (parts.length == 2) {
                String password = parts[0].trim();
                String role = parts[1].trim().toUpperCase();
                users.add(User.withUsername(username.trim())
                        .password(encoder.encode(password))
                        .roles(role)
                        .build());
            }
        }
        return new InMemoryUserDetailsManager(users);
    }
}
