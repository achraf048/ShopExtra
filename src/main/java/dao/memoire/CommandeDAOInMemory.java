package dao.memoire;

import dao.CommandeDAO;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;
import metier.model.Commande;

public class CommandeDAOInMemory implements CommandeDAO {

    private final Map<Long, Commande> store = new LinkedHashMap<>();
    private final AtomicLong sequence = new AtomicLong(1);

    @Override
    public Commande ajouter(Commande commande) {
        if (commande.getId() == null) {
            commande.setId(sequence.getAndIncrement());
        }
        store.put(commande.getId(), commande);
        return commande;
    }

    @Override
    public Optional<Commande> trouverParId(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<Commande> lister() {
        return new ArrayList<>(store.values());
    }

    @Override
    public void mettreAJour(Commande commande) {
        store.put(commande.getId(), commande);
    }

    @Override
    public void supprimer(Long id) {
        store.remove(id);
    }

    @Override
    public List<Commande> trouverParClient(Long clientId) {
        return store.values().stream()
                .filter(c -> c.getClient().getId().equals(clientId))
                .collect(Collectors.toList());
    }

    @Override
    public List<Commande> trouverParStatut(Commande.Statut statut) {
        return store.values().stream()
                .filter(c -> c.getStatut() == statut)
                .collect(Collectors.toList());
    }
}