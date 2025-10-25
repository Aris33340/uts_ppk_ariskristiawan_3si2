package com.example.uts.config;

import com.fasterxml.jackson.datatype.hibernate6.Hibernate6Module;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JacksonConfig {

    @Bean
    public Hibernate6Module hibernate6Module() {
        // Modul ini akan mengajari Jackson cara menangani
        // objek proxy Hibernate (Lazy Loading) dengan benar
        return new Hibernate6Module();
    }
}
