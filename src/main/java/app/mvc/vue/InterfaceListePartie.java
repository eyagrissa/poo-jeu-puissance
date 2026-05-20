package app.mvc.vue;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.geometry.Insets;
import app.mvc.model.Partie;
import java.time.LocalDate;

/**
 * Interface Liste Partie - Affiche l'historique des parties jouées
 * Pattern Observable/TableView avec Property
 */
public class InterfaceListePartie extends BorderPane {

    private TableView<Partie> tableParties;
    private ObservableList<Partie> parties;

    public InterfaceListePartie() {
        this.parties = FXCollections.observableArrayList();
        this.tableParties = new TableView<>();
        initialiserTable();
        this.setCenter(tableParties);
        this.setPadding(new Insets(10));
    }

    /**
     * Initialise la table avec colonnes et données observables
     */
    private void initialiserTable() {
        // Colonne ID Partie avec Property binding
        TableColumn<Partie, Integer> colId = new TableColumn<>("ID Partie");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colId.setPrefWidth(100);

        // Colonne Joueur 1 (Score) avec Property binding
        TableColumn<Partie, Integer> colJ1 = new TableColumn<>("Score J1");
        colJ1.setCellValueFactory(new PropertyValueFactory<>("scoreJ1"));
        colJ1.setPrefWidth(100);

        // Colonne Joueur 2 (Score) avec Property binding
        TableColumn<Partie, Integer> colJ2 = new TableColumn<>("Score J2");
        colJ2.setCellValueFactory(new PropertyValueFactory<>("scoreJ2"));
        colJ2.setPrefWidth(100);

        // Colonne Date avec Property binding et Observable update
        TableColumn<Partie, LocalDate> colDate = new TableColumn<>("Date");
        colDate.setCellValueFactory(new PropertyValueFactory<>("date"));
        colDate.setPrefWidth(150);

        // Ajouter les colonnes à la table
        tableParties.getColumns().addAll(colId, colJ1, colJ2, colDate);

        // Lier la liste observable à la table
        tableParties.setItems(parties);
    }

    /**
     * Ajoute une partie à la liste observée
     * 
     * @param partie - Partie à ajouter
     */
    public void ajouterPartie(Partie partie) {
        parties.add(partie);
    }

    /**
     * Charge toutes les parties dans la table
     * 
     * @param listParties - Liste des parties
     */
    public void chargerParties(java.util.List<Partie> listParties) {
        parties.clear();
        parties.addAll(listParties);
    }

    /**
     * Retourne la liste observable des parties
     * 
     * @return ObservableList<Partie>
     */
    public ObservableList<Partie> getParties() {
        return parties;
    }

    /**
     * Retourne la table des parties
     * 
     * @return TableView<Partie>
     */
    public TableView<Partie> getTableParties() {
        return tableParties;
    }

    /**
     * Retourne la partie sélectionnée dans la table
     * 
     * @return Partie sélectionnée ou null
     */
    public Partie getPartieSelectionnee() {
        return tableParties.getSelectionModel().getSelectedItem();
    }

    /**
     * Vide la table
     */
    public void viderTable() {
        parties.clear();
    }
}
