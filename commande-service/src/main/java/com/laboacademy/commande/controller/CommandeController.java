package com.laboacademy.commande.controller;

import com.laboacademy.commande.client.ProduitClient;
import com.laboacademy.commande.dto.ProductDTO;
import com.laboacademy.commande.model.Commande;
import com.laboacademy.commande.repository.CommandeRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/commandes")
@AllArgsConstructor
@Tag(name = "Commandes", description = "Gestion des commandes avec appel Feign au service produit")
public class CommandeController {

    private final CommandeRepository repository;
    private final ProduitClient produitClient;

    @Operation(summary = "Creer une commande : verifie le stock, cree la commande et decremente le stock via Feign")
    @PostMapping
    public ResponseEntity<?> create(@RequestBody Commande commande) {

        // 1. Recuperer le produit concerne via Feign
        ProductDTO produit;
        try {
            produit = produitClient.getProductById(commande.getProductId());
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body("Produit introuvable (id=" + commande.getProductId() + ") ou service produit indisponible.");
        }

        if (produit == null) {
            return ResponseEntity.badRequest().body("Produit introuvable.");
        }

        // 2. Verifier le stock disponible
        if (produit.getQuantiteStock() < commande.getQuantite()) {
            return ResponseEntity.badRequest()
                    .body("Stock insuffisant. Disponible: " + produit.getQuantiteStock()
                            + ", demande: " + commande.getQuantite());
        }

        // 3. Decrementer le stock du produit via Feign (PUT)
        produit.setQuantiteStock(produit.getQuantiteStock() - commande.getQuantite());
        produitClient.updateProduct(produit.getId(), produit);

        // 4. Creer et enregistrer la commande
        commande.setId(null);
        commande.setDate(LocalDate.now());
        commande.setStatut("CONFIRMEE");
        Commande saved = repository.save(commande);

        return ResponseEntity.ok(saved);
    }

    @Operation(summary = "Recuperer une commande par son id")
    @GetMapping("/{id}")
    public ResponseEntity<Commande> getById(@PathVariable Long id) {
        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Lister toutes les commandes")
    @GetMapping
    public java.util.List<Commande> getAll() {
        return repository.findAll();
    }
}
