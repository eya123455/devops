package tn.esprit.backend.dto;

import tn.esprit.backend.entity.Projet;

public record ProjetDto(Long id, String sujet) {

    public Projet toEntity() {
        Projet entity = new Projet();
        entity.setId(id);
        entity.setSujet(sujet);
        return entity;
    }
}
