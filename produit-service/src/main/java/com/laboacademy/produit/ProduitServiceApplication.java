package com.laboacademy.produit;

import com.laboacademy.produit.model.Product;
import com.laboacademy.produit.repository.ProductRepository;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class ProduitServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProduitServiceApplication.class, args);
    }

    // Jeu de donnees de test au demarrage
    @Bean
    ApplicationRunner init(ProductRepository repository) {
        return args -> {
            repository.save(new Product(null, "Ordinateur portable", 750.0, 10));
            repository.save(new Product(null, "Souris sans fil", 25.0, 100));
            repository.save(new Product(null, "Clavier mecanique", 80.0, 50));
        };
    }
}
