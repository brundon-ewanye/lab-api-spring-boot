package fr.brundon.inventaire;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

class ServeurControllerTest {

    private final ServeurController controller = new ServeurController(new ServeurService());

    @Test
    void creerPuisTrouverRetourneLeMemeServeur() {
        Serveur cree = controller.creer(new Serveur(null, "web01", "Debian 13", "prod"));

        assertThat(controller.trouver(cree.id())).isEqualTo(cree);
    }

    @Test
    void trouverUnServeurInconnuRenvoie404() {
        assertThatThrownBy(() -> controller.trouver(99L))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(e -> ((ResponseStatusException) e).getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void supprimerUnServeurInconnuRenvoie404() {
        assertThatThrownBy(() -> controller.supprimer(99L))
                .isInstanceOf(ResponseStatusException.class);
    }
}
