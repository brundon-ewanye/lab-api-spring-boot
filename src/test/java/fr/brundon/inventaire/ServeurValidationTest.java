package fr.brundon.inventaire;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.validation.Validation;
import jakarta.validation.Validator;

import org.junit.jupiter.api.Test;

class ServeurValidationTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void unServeurCompletEstValide() {
        assertThat(validator.validate(new Serveur(null, "web01", "Debian 13", "prod"))).isEmpty();
    }

    @Test
    void unNomVideEstRefuse() {
        assertThat(validator.validate(new Serveur(null, " ", "Debian 13", "prod"))).isNotEmpty();
    }

    @Test
    void unEnvironnementInconnuEstRefuse() {
        assertThat(validator.validate(new Serveur(null, "web01", "Debian 13", "test"))).isNotEmpty();
    }
}
