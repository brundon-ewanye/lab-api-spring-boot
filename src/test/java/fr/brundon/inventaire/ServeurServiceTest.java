package fr.brundon.inventaire;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ServeurServiceTest {

    private final ServeurService service = new ServeurService();

    @Test
    void creerAttribueDesIdentifiantsCroissants() {
        Serveur premier = service.creer(new Serveur(null, "web01", "Debian 13", "prod"));
        Serveur second = service.creer(new Serveur(null, "db01", "Rocky 9", "recette"));

        assertThat(premier.id()).isEqualTo(1L);
        assertThat(second.id()).isEqualTo(2L);
    }

    @Test
    void listerRetourneLesServeursTriesParIdentifiant() {
        service.creer(new Serveur(null, "web01", "Debian 13", "prod"));
        service.creer(new Serveur(null, "db01", "Rocky 9", "dev"));

        assertThat(service.lister()).extracting(Serveur::nom).containsExactly("web01", "db01");
    }

    @Test
    void supprimerRetireLeServeur() {
        Serveur cree = service.creer(new Serveur(null, "web01", "Debian 13", "prod"));

        assertThat(service.supprimer(cree.id())).isTrue();
        assertThat(service.trouver(cree.id())).isEmpty();
        assertThat(service.supprimer(cree.id())).isFalse();
    }
}
