package tn.esprit.backend;

import org.junit.jupiter.api.Test;
import tn.esprit.backend.controller.*;
import tn.esprit.backend.dto.*;
import tn.esprit.backend.entity.*;
import tn.esprit.backend.repository.*;
import tn.esprit.backend.service.*;
import tn.esprit.backend.service.impl.*;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class CorrectionsSonarTest {

    @Test
    void dtosSontConvertisEnEntites() {
        EntrepriseDto entreprise = new EntrepriseDto(1L, "Esprit", "Tunis");
        assertEquals("Esprit", entreprise.toEntity().getNom());

        Equipe avec = new EquipeDto(2L, "A", "Java", entreprise).toEntity();
        assertEquals("Tunis", avec.getEntreprise().getAdresse());
        assertNull(new EquipeDto(3L, "B", "Web", null).toEntity().getEntreprise());

        assertEquals("DevOps", new ProjetDto(4L, "DevOps").toEntity().getSujet());

        LocalDate date = LocalDate.of(2026, 12, 8);
        ProjetDetaille detail = new ProjetDetailleDto(5L, "desc", "Spring", 10.0, date).toEntity();
        assertEquals(date, detail.getDateDebut());
    }

    @Test
    void controleursAjoutentEtModifient() {
        IEntrepriseService entreprises = mock(IEntrepriseService.class);
        EntrepriseController c1 = new EntrepriseController(entreprises);
        EntrepriseDto d1 = new EntrepriseDto(1L, "n", "a");
        c1.addEntreprise(d1);
        c1.updateEntreprise(d1);
        verify(entreprises).addEntreprise(any());
        verify(entreprises).updateEntreprise(any());

        IEquipeService equipes = mock(IEquipeService.class);
        EquipeController c2 = new EquipeController(equipes);
        EquipeDto d2 = new EquipeDto(1L, "n", "s", null);
        c2.addEquipe(d2);
        c2.updateEquipe(d2);
        verify(equipes).addEquipe(any());
        verify(equipes).updateEquipe(any());

        IProjetService projets = mock(IProjetService.class);
        ProjetController c3 = new ProjetController(projets);
        ProjetDto d3 = new ProjetDto(1L, "s");
        c3.addProjet(d3);
        c3.updateProjet(d3);
        verify(projets).addProjet(any());
        verify(projets).updateProjet(any());

        IProjetDetailleService details = mock(IProjetDetailleService.class);
        ProjetDetailleController c4 = new ProjetDetailleController(details);
        ProjetDetailleDto d4 = new ProjetDetailleDto(1L, "d", "t", 1.0, null);
        c4.addProjetDetaille(d4);
        c4.updateProjetDetaille(d4);
        verify(details).addProjetDetaille(any());
        verify(details).updateProjetDetaille(any());
    }

    @Test
    void affectationsDeLEquipe() {
        EquipeRepository equipes = mock(EquipeRepository.class);
        EntrepriseRepository entreprises = mock(EntrepriseRepository.class);
        ProjetRepository projets = mock(ProjetRepository.class);
        Equipe equipe = new Equipe();
        Entreprise entreprise = new Entreprise();
        Projet projet = new Projet();
        when(equipes.findById(1L)).thenReturn(Optional.of(equipe));
        when(entreprises.findById(2L)).thenReturn(Optional.of(entreprise));
        when(projets.findById(3L)).thenReturn(Optional.of(projet));
        EquipeServiceImpl service = new EquipeServiceImpl(equipes, entreprises, projets);

        service.assignEquipeToEntreprise(1L, 2L);
        service.assignEquipeToProjet(1L, 3L);

        assertSame(entreprise, equipe.getEntreprise());
        assertTrue(equipe.getProjets().contains(projet));
    }

    @Test
    void affectationDuProjetDetaille() {
        ProjetDetailleRepository details = mock(ProjetDetailleRepository.class);
        ProjetRepository projets = mock(ProjetRepository.class);
        ProjetDetaille detail = new ProjetDetaille();
        Projet projet = new Projet();
        when(details.findById(1L)).thenReturn(Optional.of(detail));
        when(projets.findById(2L)).thenReturn(Optional.of(projet));

        new ProjetDetailleServiceImpl(details, projets).assignProjetDetailleToProjet(1L, 2L);

        assertSame(projet, detail.getProjet());
    }
}
