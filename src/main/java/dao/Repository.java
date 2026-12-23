package dao;

import java.util.List;
import java.util.Optional;

public interface Repository<T, ID> {
    T ajouter(T entite);
    Optional<T> trouverParId(ID id);
    List<T> lister();
    void mettreAJour(T entite);
    void supprimer(ID id);
}