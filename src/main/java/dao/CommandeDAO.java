package dao;

import java.util.List;
import metier.model.Commande;

public interface CommandeDAO extends Repository<Commande, Long> {
    List<Commande> trouverParClient(Long clientId);
    List<Commande> trouverParStatut(Commande.Statut statut);
}