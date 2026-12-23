package metier.service;

import dao.CommandeDAO;
import java.util.List;
import metier.exception.EntiteIntrouvableException;
import metier.model.Commande;

public class CommandeService {

    private final CommandeDAO commandeDAO;

    public CommandeService(CommandeDAO commandeDAO) {
        this.commandeDAO = commandeDAO;
    }

    public Commande trouver(Long id) {
        return commandeDAO.trouverParId(id)
                .orElseThrow(() -> new EntiteIntrouvableException("Commande introuvable : id=" + id));
    }

    public List<Commande> lister() {
        return commandeDAO.lister();
    }

    public List<Commande> listerParClient(Long clientId) {
        return commandeDAO.trouverParClient(clientId);
    }

    public List<Commande> listerParStatut(Commande.Statut statut) {
        return commandeDAO.trouverParStatut(statut);
    }

    public void annuler(Long id) {
        Commande c = trouver(id);
        if (c.estAnnulee()) {
            return;
        }
        c.setStatut(Commande.Statut.ANNULEE);
        commandeDAO.mettreAJour(c);
    }
}