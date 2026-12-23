package dao.memoire;

import dao.PanierDAO;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;
import metier.model.Panier;

public class PanierDAOInMemory implements PanierDAO {

    private final Map<Long, Panier> store = new LinkedHashMap<>();
    private final AtomicLong sequence = new AtomicLong(1);

    @Override
    public Panier ajouter(Panier panier) {
        if (panier.getId() == null) {
            panier.setId(sequence.getAndIncrement());
        }
        store.put(panier.getId(), panier);
        return panier;
    }

    @Override
    public Optional<Panier> trouverParId(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<Panier> lister() {
        return new ArrayList<>(store.values());
    }

    @Override
    public void mettreAJour(Panier panier) {
        store.put(panier.getId(), panier);
    }

    @Override
    public void supprimer(Long id) {
        store.remove(id);
    }

    @Override
    public Optional<Panier> trouverParClient(Long clientId) {
        return store.values().stream()
                .filter(p -> p.getClient().getId().equals(clientId))
                .findFirst();
    }
}