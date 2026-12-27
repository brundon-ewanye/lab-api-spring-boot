package fr.brundon.inventaire;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Service;

@Service
public class ServeurService {

    private final Map<Long, Serveur> serveurs = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    public Serveur creer(Serveur serveur) {
        long id = sequence.incrementAndGet();
        Serveur cree = serveur.avecId(id);
        serveurs.put(id, cree);
        return cree;
    }

    public List<Serveur> lister() {
        return serveurs.values().stream()
                .sorted(Comparator.comparing(Serveur::id))
                .toList();
    }

    public Optional<Serveur> trouver(long id) {
        return Optional.ofNullable(serveurs.get(id));
    }

    public boolean supprimer(long id) {
        return serveurs.remove(id) != null;
    }
}
