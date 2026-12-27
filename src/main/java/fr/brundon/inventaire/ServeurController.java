package fr.brundon.inventaire;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/serveurs")
public class ServeurController {

    private final ServeurService service;

    public ServeurController(ServeurService service) {
        this.service = service;
    }

    @GetMapping
    public List<Serveur> lister() {
        return service.lister();
    }

    @GetMapping("/{id}")
    public Serveur trouver(@PathVariable long id) {
        return service.trouver(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Serveur introuvable"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Serveur creer(@Valid @RequestBody Serveur serveur) {
        return service.creer(serveur);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable long id) {
        if (!service.supprimer(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Serveur introuvable");
        }
    }
}
