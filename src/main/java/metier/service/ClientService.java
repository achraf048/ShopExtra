package metier.service;

import dao.ClientDAO;
import java.util.List;
import metier.exception.EntiteIntrouvableException;
import metier.model.Client;

public class ClientService {

    private final ClientDAO clientDAO;

    public ClientService(ClientDAO clientDAO) {
        this.clientDAO = clientDAO;
    }

    public Client ajouter(Client client) {
        return clientDAO.ajouter(client);
    }

    public Client trouver(Long id) {
        return clientDAO.trouverParId(id)
                .orElseThrow(() -> new EntiteIntrouvableException("Client introuvable : id=" + id));
    }

    public List<Client> lister() {
        return clientDAO.lister();
    }

    public void modifier(Client client) {
        trouver(client.getId());
        clientDAO.mettreAJour(client);
    }

    public void supprimer(Long id) {
        trouver(id);
        clientDAO.supprimer(id);
    }
}