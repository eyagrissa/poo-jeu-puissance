package app.mvc.vue;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.geometry.Insets;
import app.mvc.model.Joueur;

/**
 * Interface Liste Joueur - Affiche la liste de tous les joueurs
 * Pattern Observable/TableView avec Property
 */
public class InterfaceListeJoueur extends BorderPane {

    private TableView<Joueur> tableJoueurs;
    private ObservableList<Joueur> joueurs;

    public InterfaceListeJoueur() {
        this.joueurs = FXCollections.observableArrayList();
        this.tableJoueurs = new TableView<>();
        initialiserTable();
        this.setCenter(tableJoueurs);
        this.setPadding(new Insets(10));
    }

    /**
     * Initialise la table avec colonnes et données observables
     */
    private void initialiserTable() {
        // Colonne ID avec Property binding
        TableColumn<Joueur, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colId.setPrefWidth(100);

        // Colonne Nom avec Property binding
        TableColumn<Joueur, String> colNom = new TableColumn<>("Nom");
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colNom.setPrefWidth(200);

        // Colonne Score avec Property binding et Observable update
        TableColumn<Joueur, Integer> colScore = new TableColumn<>("Score");
        colScore.setCellValueFactory(new PropertyValueFactory<>("score"));
        colScore.setPrefWidth(100);

        // Ajouter les colonnes à la table
        tableJoueurs.getColumns().addAll(colId, colNom, colScore);

        // Lier la liste observable à la table
        tableJoueurs.setItems(joueurs);
    }

    /**
     * Ajoute un joueur à la liste observée
     * 
     * @param joueur - Joueur à ajouter
     */
    public void ajouterJoueur(Joueur joueur) {
        joueurs.add(joueur);
    }

    /**
     * Charge tous les joueurs dans la table
     * 
     * @param listJoueurs - Liste des joueurs
     */
    public void chargerJoueurs(java.util.List<Joueur> listJoueurs) {
        joueurs.clear();
        joueurs.addAll(listJoueurs);
    }

    /**
     * Retourne la liste observable des joueurs
     * 
     * @return ObservableList<Joueur>
     */
    public ObservableList<Joueur> getJoueurs() {
        return joueurs;
    }

    /**
     * Retourne la table des joueurs
     * 
     * @return TableView<Joueur>
     */
    public TableView<Joueur> getTableJoueurs() {
        return tableJoueurs;
    }

    /**
     * Retourne le joueur sélectionné dans la table
     * 
     * @return Joueur sélectionné ou null
     */
    public Joueur getJoueurSelectionne() {
        return tableJoueurs.getSelectionModel().getSelectedItem();
    }
}
