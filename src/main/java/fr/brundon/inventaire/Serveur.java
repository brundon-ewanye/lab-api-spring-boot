package fr.brundon.inventaire;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record Serveur(
        Long id,
        @NotBlank(message = "le nom est obligatoire") String nom,
        @NotBlank(message = "le système est obligatoire") String os,
        @NotBlank(message = "l'environnement est obligatoire")
        @Pattern(regexp = "dev|recette|prod", message = "l'environnement doit valoir dev, recette ou prod")
        String environnement) {

    public Serveur avecId(long nouvelId) {
        return new Serveur(nouvelId, nom, os, environnement);
    }
}
