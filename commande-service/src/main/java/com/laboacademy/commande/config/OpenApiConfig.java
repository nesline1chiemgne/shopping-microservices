package com.laboacademy.commande.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI commandeOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("API Service Commande")
                        .description("Microservice de gestion des commandes (appel Feign vers le service produit) - LABO ACADEMY Sarl")
                        .version("1.0.0")
                        .contact(new Contact().name("LABO ACADEMY").email("contact@laboacademy.com")));
    }
}
