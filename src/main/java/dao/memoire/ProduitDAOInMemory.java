package dao.memoire;

import dao.ProduitDAO;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;
import metier.model.Produit;

public class ProduitDAOInMemory implements ProduitDAO {

    private final Map<Long, Produit> store = new LinkedHashMap<>();
    private final AtomicLong sequence = new AtomicLong(1);

    @Override
    public Produit ajouter(Produit produit) {
        if (produit.getId() == null) {
            produit.setId(sequence.getAndIncrement());
        }
        store.put(produit.getId(), produit);
        return produit;
    }

    @Override
    public Optional<Produit> trouverParId(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<Produit> lister() {
        return new ArrayList<>(store.values());
    }

    @Override
    public void mettreAJour(Produit produit) {
        store.put(produit.getId(), produit);
    }

    @Override
    public void supprimer(Long id) {
        store.remove(id);
    }

    @Override
    public List<Produit> trouverParCategorie(String categorie) {
        return store.values().stream()
                .filter(p -> p.getCategorie() != null && p.getCategorie().equalsIgnoreCase(categorie))
                .collect(Collectors.toList());
    }

    @Override
    public List<Produit> trouverParNom(String nom) {
        String cible = nom.toLowerCase();
        return store.values().stream()
                .filter(p -> p.getNom().toLowerCase().contains(cible))
                .collect(Collectors.toList());
    }

    @Override
    public void mettreAJourStock(Long id, int nouveauStock) {
        Produit p = store.get(id);
        if (p != null) {
            p.setStock(nouveauStock);
        }
    }
}