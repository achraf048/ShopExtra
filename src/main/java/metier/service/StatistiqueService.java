package metier.service;

import dao.CommandeDAO;
import dao.PanierDAO;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import metier.model.Commande;

public class StatistiqueService {

    private final CommandeDAO commandeDAO;
    private final PanierDAO panierDAO;

    public StatistiqueService(CommandeDAO commandeDAO, PanierDAO panierDAO) {
        this.commandeDAO = commandeDAO;
        this.panierDAO = panierDAO;
    }

    public Map<String, Double> chiffreAffairesParCategorie() {
        return commandeDAO.lister().stream()
                .filter(Commande::estValidee)
                .flatMap(c -> c.getLignes().stream())
                .collect(Collectors.groupingBy(
                        l -> l.getProduit().getCategorie(),
                        Collectors.summingDouble(Commande.LigneCommande::calculerSousTotal)
                ));
    }

    public List<String> topTroisProduitsVendus() {
        return commandeDAO.lister().stream()
                .filter(Commande::estValidee)
                .flatMap(c -> c.getLignes().stream())
                .collect(Collectors.groupingBy(
                        l -> l.getProduit().getNom(),
                        Collectors.summingInt(Commande.LigneCommande::getQuantite)
                ))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(3)
                .map(e -> e.getKey() + " (" + e.getValue() + " vendus)")
                .toList();
    }

    public Map<String, Double> panierMoyenParClient() {
        return commandeDAO.lister().stream()
                .filter(Commande::estValidee)
                .collect(Collectors.groupingBy(
                        c -> c.getClient().getNom(),
                        Collectors.averagingDouble(Commande::calculerTotal)
                ));
    }

    public Map<Commande.Statut, Long> nombreCommandesParStatut() {
        return commandeDAO.lister().stream()
                .collect(Collectors.groupingBy(Commande::getStatut, Collectors.counting()));
    }

    public double tauxAbandonPaniers() {
        long totalPaniers = panierDAO.lister().size();
        if (totalPaniers == 0) return 0.0;
        long paniersVides = panierDAO.lister().stream()
                .filter(p -> !p.estVide())
                .count();
        // paniers "abandonnés" = encore remplis mais jamais validés
        return (double) paniersVides / totalPaniers;
    }
}