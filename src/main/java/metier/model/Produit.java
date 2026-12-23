package metier.model;

import java.util.Objects;

public abstract class Produit {

    private Long id;
    private String nom;
    private String categorie;
    private double prixBase;
    private int stock;

    protected Produit(Long id, String nom, String categorie, double prixBase, int stock) {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom du produit est obligatoire");
        }
        if (prixBase < 0) {
            throw new IllegalArgumentException("Le prix de base ne peut pas être négatif");
        }
        if (stock < 0) {
            throw new IllegalArgumentException("Le stock ne peut pas être négatif");
        }
        this.id = id;
        this.nom = nom;
        this.categorie = categorie;
        this.prixBase = prixBase;
        this.stock = stock;
    }

    public abstract double calculerPrixFinal();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getCategorie() { return categorie; }
    public void setCategorie(String categorie) { this.categorie = categorie; }

    public double getPrixBase() { return prixBase; }
    public void setPrixBase(double prixBase) { this.prixBase = prixBase; }

    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }

    public boolean estDisponible(int quantite) {
        return stock >= quantite;
    }

    public void decrementerStock(int quantite) {
        if (quantite <= 0) {
            throw new IllegalArgumentException("La quantité doit être positive");
        }
        if (stock < quantite) {
            throw new metier.exception.StockInsuffisantException(
                    "Stock insuffisant pour " + nom + " : demandé " + quantite + ", disponible " + stock
            );
        }
        stock -= quantite;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Produit)) return false;
        Produit other = (Produit) o;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return nom + " [" + categorie + "] - " + calculerPrixFinal() + " DH (stock: " + stock + ")";
    }
}