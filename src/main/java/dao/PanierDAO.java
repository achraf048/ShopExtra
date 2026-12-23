package dao;

import java.util.Optional;
import metier.model.Panier;

public interface PanierDAO extends Repository<Panier, Long> {
    Optional<Panier> trouverParClient(Long clientId);
}