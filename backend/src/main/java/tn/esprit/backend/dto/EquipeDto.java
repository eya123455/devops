package tn.esprit.backend.dto;

import tn.esprit.backend.entity.Equipe;

public record EquipeDto(Long id, String nom, String specialite, EntrepriseDto entreprise) {

    public Equipe toEntity() {
        Equipe entity = new Equipe();
        entity.setId(id);
        entity.setNom(nom);
        entity.setSpecialite(specialite);
        entity.setEntreprise(entreprise == null ? null : entreprise.toEntity());
        return entity;
    }
}
