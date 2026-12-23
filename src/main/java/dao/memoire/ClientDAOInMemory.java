package dao.memoire;

import dao.ClientDAO;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;
import metier.model.Client;

public class ClientDAOInMemory implements ClientDAO {

    private final Map<Long, Client> store = new LinkedHashMap<>();
    private final AtomicLong sequence = new AtomicLong(1);

    @Override
    public Client ajouter(Client client) {
        if (client.getId() == null) {
            client.setId(sequence.getAndIncrement());
        }
        store.put(client.getId(), client);
        return client;
    }

    @Override
    public Optional<Client> trouverParId(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<Client> lister() {
        return new ArrayList<>(store.values());
    }

    @Override
    public void mettreAJour(Client client) {
        store.put(client.getId(), client);
    }

    @Override
    public void supprimer(Long id) {
        store.remove(id);
    }
}