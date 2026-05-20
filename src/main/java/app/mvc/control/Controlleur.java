package app.mvc.control;

import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.CheckMenuItem;

import app.mvc.model.DAOPartie;
import app.mvc.model.DAOCoup;
import app.mvc.model.Coup;
import app.mvc.model.DAOJoueur;
import app.mvc.model.CoupException;
import app.mvc.model.Game;
import app.mvc.model.GestionFichier;
import app.mvc.model.Joueur;
import app.mvc.model.Partie;
import app.mvc.model.Position;
import app.mvc.model.AIService;
import app.mvc.model.AITask;
import app.mvc.vue.InterfaceJeuPuissance;
import app.mvc.vue.InterfaceListeJoueur;
import app.mvc.vue.InterfaceListePartie;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.layout.BorderPane;
import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;

public class Controlleur {

    private GestionFichier gestionFichier = new GestionFichier();
    private boolean enregistrer = false;
    private DAOPartie daoPartie = new DAOPartie();
    private DAOCoup daoCoup = new DAOCoup();
    private DAOJoueur daoJoueur = new DAOJoueur();
    private BorderPane fenetre;
    private InterfaceJeuPuissance interfaceJeu;
    private Joueur j1;
    private Joueur j2;
    private Joueur joueurCourant;
    private Game game;
    private Partie partie;
    private boolean modeIA = false; // Indique si c'est un jeu contre l'IA
    private AIService aiService; // Service pour gérer l'IA dans un thread séparé
    private boolean attendreIA = false; // Flag pour attendre le coup de l'IA

    public Controlleur() {
        this.fenetre = new BorderPane();
        fenetre.setTop(creerMenu());
    }

    public MenuBar creerMenu() {
        MenuBar menuBar = new MenuBar();

        Menu menuPartie = new Menu("Partie");
        MenuItem lancerPartie = new MenuItem("Lancer une partie");
        MenuItem simulerPartie = new MenuItem("Simuler une partie");
        simulerPartie.setOnAction(e -> simulerPartieIA());
        MenuItem ordinateur = new MenuItem("Partie contre l'ordinateur");
        ordinateur.setOnAction(e -> gameControleurAI());
        CheckMenuItem enregistrerPartie = new CheckMenuItem("Enregistrer la partie");
        enregistrerPartie.setOnAction(e -> enregistrer = enregistrerPartie.isSelected());
        Menu importExport = new Menu("Importer/Exporter");
        MenuItem importer = new MenuItem("Importer une partie");
        importer.setOnAction(e -> afficherImporterParties());
        MenuItem exporter = new MenuItem("Exporter une partie");
        exporter.setOnAction(e -> exporterPartie());
        importExport.getItems().addAll(importer, exporter);
        lancerPartie.setOnAction(e -> gameControlleur());
        menuPartie.getItems().addAll(lancerPartie, simulerPartie, ordinateur, enregistrerPartie, importExport);

        Menu menuClassement = new Menu("Classement");
        MenuItem listeJoueurs = new MenuItem("Liste des joueurs");
        listeJoueurs.setOnAction(e -> afficherListeJoueurs());
        MenuItem listeJoueursParties = new MenuItem("Liste des joueurs selon nombre de parties jouées");
        listeJoueursParties.setOnAction(e -> afficherListeJoueursParPartiesJouees());
        menuClassement.getItems().addAll(listeJoueurs, listeJoueursParties);

        Menu menuJoueur = new Menu("Joueur");
        MenuItem ajouterJoueur = new MenuItem("Ajouter joueur");
        ajouterJoueur.setOnAction(e -> afficherAjouterJoueur());
        MenuItem detailsJoueur = new MenuItem("Détails joueur");
        detailsJoueur.setOnAction(e -> afficherDetailsJoueur());
        MenuItem historiqueJoueur = new MenuItem("Historique du joueur");
        historiqueJoueur.setOnAction(e -> afficherListeParties());
        menuJoueur.getItems().addAll(ajouterJoueur, detailsJoueur, historiqueJoueur);

        Menu menuQuitter = new Menu("Quitter");
        MenuItem quitter = new MenuItem("Quitter");
        quitter.setOnAction(e -> System.exit(0));
        menuQuitter.getItems().add(quitter);

        menuBar.getMenus().addAll(menuPartie, menuClassement, menuJoueur, menuQuitter);
        return menuBar;
    }

    public void gameControlleur() {
        modeIA = false; // Réinitialiser le mode IA pour les jeux humain vs humain
        List<Joueur> joueurs = daoJoueur.findAll();
        if (joueurs.size() < 2) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Erreur");
            alert.setHeaderText("Pas assez de joueurs");
            alert.setContentText("Créez au moins deux joueurs avant de lancer une partie.");
            alert.showAndWait();
            return;
        }
        j1 = joueurs.get(0);
        j2 = joueurs.get(1);

        game = new Game(j1.getId(), j2.getId());
        partie = new Partie(j1, j2);
        joueurCourant = j1;

        interfaceJeu = new InterfaceJeuPuissance();
        interfaceJeu.dessiner();

        fenetre.setLeft(interfaceJeu.getPanneauJoueur1(j1.getNom(), j1.getScore()));
        fenetre.setCenter(interfaceJeu.getGrilleJeu());
        fenetre.setRight(interfaceJeu.getPanneauJoueur2(j2.getNom(), j2.getScore()));

        Button[][] tabButton = interfaceJeu.getTabButton();
        for (int col = 0; col < 7; col++) {
            final int colonne = col;
            for (int row = 0; row < 6; row++) {
                tabButton[row][col].setOnAction(event -> gererClic(colonne));
            }
        }
    }

    private void afficherListeJoueurs() {
        InterfaceListeJoueur interfaceListeJoueur = new InterfaceListeJoueur();
        interfaceListeJoueur.chargerJoueurs(daoJoueur.findAll());
        fenetre.setCenter(interfaceListeJoueur);
    }

    private void afficherDetailsJoueur() {
        InterfaceListeJoueur interfaceListeJoueur = new InterfaceListeJoueur();
        interfaceListeJoueur.chargerJoueurs(daoJoueur.findAll());
        interfaceListeJoueur.getTableJoueurs().setOnMouseClicked(e -> {
            Joueur joueurSelectionne = interfaceListeJoueur.getJoueurSelectionne();
            if (joueurSelectionne != null) {
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Détails joueur");
                alert.setHeaderText(joueurSelectionne.getNom());
                alert.setContentText(
                        "ID : " + joueurSelectionne.getId() + "\n" +
                                "Nom : " + joueurSelectionne.getNom() + "\n" +
                                "Score : " + joueurSelectionne.getScore());
                alert.showAndWait();
            }
        });
        fenetre.setCenter(interfaceListeJoueur);
    }

    private void sauvegarderPartie() {
        daoPartie.insert(partie);
        List<Coup> coups = partie.getLisCoupJ();
        for (int i = 0; i < coups.size(); i++) {
            daoCoup.insert(partie.getId(), i + 1, coups.get(i));
        }
        daoJoueur.update(j1);
        daoJoueur.update(j2);
        if (enregistrer) {
            gestionFichier.enregistrePartie(partie);
        }
    }

    private void afficherListeParties() {
        InterfaceListePartie interfaceListePartie = new InterfaceListePartie();
        interfaceListePartie.chargerParties(daoPartie.findAll());
        fenetre.setCenter(interfaceListePartie);
    }

    private void afficherImporterParties() {
        gestionFichier.createDirectory("parties");
        List<String> fichiers = gestionFichier.listFile("parties");
        if (fichiers.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Importer une partie");
            alert.setHeaderText("Aucun fichier trouve");
            alert.setContentText("Le dossier 'parties' est vide. Exportez d'abord une partie.");
            alert.showAndWait();
            return;
        }

        TableView<String> table = new TableView<>();
        TableColumn<String, String> colNom = new TableColumn<>("Fichier");
        colNom.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue()));
        table.getColumns().add(colNom);
        table.getItems().addAll(fichiers);

        table.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                String fichierSelectionne = table.getSelectionModel().getSelectedItem();
                if (fichierSelectionne != null) {
                    Partie partieImportee = gestionFichier.lecture(fichierSelectionne);
                    if (partieImportee != null) {
                        chargerPartieImportee(partieImportee);
                    } else {
                        Alert alert = new Alert(Alert.AlertType.ERROR);
                        alert.setTitle("Erreur d'importation");
                        alert.setHeaderText("Impossible de charger le fichier");
                        alert.setContentText("Verifiez que le fichier est valide et reessayez.");
                        alert.showAndWait();
                    }
                }
            }
        });

        BorderPane pane = new BorderPane();
        pane.setCenter(table);
        Alert info = new Alert(Alert.AlertType.INFORMATION);
        info.setTitle("Importer une partie");
        info.setHeaderText("Double-cliquez sur un fichier pour l'importer");
        info.setContentText("Selectionnez un fichier de partie dans la liste ci-dessous.");
        info.showAndWait();

        fenetre.setCenter(pane);
    }

    private void chargerPartieImportee(Partie partieImportee) {
        this.partie = partieImportee;
        this.game = partieImportee.getGame();
        this.j1 = partieImportee.getJ1();
        this.j2 = partieImportee.getJ2();
        this.joueurCourant = partieImportee.getJoueurCourant();
        this.modeIA = false;

        interfaceJeu = new InterfaceJeuPuissance();
        interfaceJeu.dessiner();
        interfaceJeu.updateScoreJ1(j1.getScore());
        interfaceJeu.updateScoreJ2(j2.getScore());

        fenetre.setLeft(interfaceJeu.getPanneauJoueur1(j1.getNom(), j1.getScore()));
        fenetre.setCenter(interfaceJeu.getGrilleJeu());
        fenetre.setRight(interfaceJeu.getPanneauJoueur2(j2.getNom(), j2.getScore()));

        int[][] grille = game.getGrille();
        for (int row = 0; row < grille.length; row++) {
            for (int col = 0; col < grille[row].length; col++) {
                if (grille[row][col] == j1.getId()) {
                    interfaceJeu.setCouleurButton(row, col, "red");
                } else if (grille[row][col] == j2.getId()) {
                    interfaceJeu.setCouleurButton(row, col, "yellow");
                }
            }
        }

        interfaceJeu.getHistoriqueJ1().getChildren().clear();
        interfaceJeu.getHistoriqueJ2().getChildren().clear();
        for (Coup c : partieImportee.getLisCoupJ()) {
            if (c.getCoupJ1() > 0) {
                interfaceJeu.ajouterCoupHistorique(c.getCoupJ1(), "j1");
            }
            if (c.getCoupJ2() > 0) {
                interfaceJeu.ajouterCoupHistorique(c.getCoupJ2(), "j2");
            }
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Importation reussie");
        alert.setHeaderText("Partie importee");
        alert.setContentText("La partie a ete chargee et affichee.");
        alert.showAndWait();
    }

    private void gererClic(int colonne) {
        try {
            int ligne = game.getLigneVideByColonne(colonne + 1);
            game.setCoup(ligne, colonne, joueurCourant.getId());
            partie.insertCoup(colonne + 1);
            if (joueurCourant == j1) {
                interfaceJeu.ajouterCoupHistorique(colonne + 1, "j1");
            } else {
                interfaceJeu.ajouterCoupHistorique(colonne + 1, "j2");
            }
            String couleur = (joueurCourant == j1) ? "red" : "yellow";
            interfaceJeu.setCouleurButton(ligne, colonne, couleur);
            Position pos = new Position(ligne, colonne);
            if (game.estGagnant(pos, joueurCourant.getId())) {
                joueurCourant.incrementerScore();
                (joueurCourant == j1 ? j2 : j1).decrementerScore();
                interfaceJeu.updateScoreJ1(j1.getScore());
                interfaceJeu.updateScoreJ2(j2.getScore());
                afficherGagnant(joueurCourant.getNom());
            } else if (game.estFin()) {
                afficherMatchNul();
            } else {
                if (modeIA && joueurCourant == j1) {
                    // Si mode IA et le joueur humain vient de jouer, déclencher l'IA
                    joueurCourant = j2;
                    attendreIA = true;
                    if (aiService.getState() == javafx.concurrent.Worker.State.READY) {
                        aiService.start();
                    } else {
                        aiService.restart();
                    }
                } else {
                    // Mode normal (joueur vs joueur)
                    partie.modifierRole();
                    joueurCourant = partie.getJoueurCourant();
                }
            }
        } catch (CoupException e) {
            System.out.println("Coup invalide: " + e.getMessage());
        }
    }

    private void afficherGagnant(String nom) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Fin de partie");
        alert.setHeaderText("Victoire !");
        alert.setContentText(nom + " a gagné la partie !");
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent()) {
            sauvegarderPartie();
            relancerPartie();
        }
    }

    private void afficherMatchNul() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Fin de partie");
        alert.setHeaderText("Match nul !");
        alert.setContentText("La grille est pleine. Aucun gagnant !");
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent()) {
            sauvegarderPartie();
            relancerPartie();
        }
    }

    private void relancerPartie() {
        interfaceJeu.getHistoriqueJ1().getChildren().clear();
        interfaceJeu.getHistoriqueJ2().getChildren().clear();
        game.initialiser();
        partie = new Partie(j1, j2);
        joueurCourant = j1;
        interfaceJeu.dessiner();
        fenetre.setLeft(interfaceJeu.getPanneauJoueur1(
                modeIA ? j1.getNom() + " (Humain)" : j1.getNom(), j1.getScore()));
        fenetre.setCenter(interfaceJeu.getGrilleJeu());
        fenetre.setRight(interfaceJeu.getPanneauJoueur2(
                modeIA ? j2.getNom() + " (IA)" : j2.getNom(), j2.getScore()));
        Button[][] tabButton = interfaceJeu.getTabButton();
        for (int col = 0; col < 7; col++) {
            final int colonne = col;
            for (int row = 0; row < 6; row++) {
                if (modeIA) {
                    tabButton[row][col].setOnAction(event -> {
                        if (!attendreIA) {
                            gererClic(colonne);
                        }
                    });
                } else {
                    tabButton[row][col].setOnAction(event -> gererClic(colonne));
                }
            }
        }
    }

    public BorderPane getFenetre() {
        return fenetre;
    }

    /**
     * Lance une partie contre l'IA
     * Utilise AITask et AIService pour gérer les coups de l'IA dans un thread
     * séparé
     */
    public void gameControleurAI() {
        modeIA = true;
        List<Joueur> joueurs = daoJoueur.findAll();
        j1 = joueurs.get(0); // Joueur humain
        j2 = joueurs.get(1); // IA (joueur 2)

        game = new Game(j1.getId(), j2.getId());
        partie = new Partie(j1, j2);
        joueurCourant = j1;

        // Créer le service IA (passant par référence l'objet Game)
        aiService = new AIService(game, j2.getId());

        // Configurer les callbacks du service IA
        aiService.setOnSucceeded(event -> {
            int colonneIA = (Integer) aiService.getValue();
            if (colonneIA >= 0 && colonneIA < 7) {
                gererCoupIA(colonneIA);
            }
            attendreIA = false;
        });

        aiService.setOnFailed(event -> {
            System.out.println("Erreur lors du coup IA");
            attendreIA = false;
        });

        interfaceJeu = new InterfaceJeuPuissance();
        interfaceJeu.dessiner();

        fenetre.setLeft(interfaceJeu.getPanneauJoueur1(j1.getNom() + " (Humain)", j1.getScore()));
        fenetre.setCenter(interfaceJeu.getGrilleJeu());
        fenetre.setRight(interfaceJeu.getPanneauJoueur2(j2.getNom() + " (IA)", j2.getScore()));

        Button[][] tabButton = interfaceJeu.getTabButton();
        for (int col = 0; col < 7; col++) {
            final int colonne = col;
            for (int row = 0; row < 6; row++) {
                tabButton[row][col].setOnAction(event -> {
                    if (!attendreIA) {
                        gererClic(colonne);
                    }
                });
            }
        }
    }

    /**
     * Gère le coup de l'IA calculé dans AITask
     * 
     * @param colonne - Colonne choisie par l'IA
     */
    private void gererCoupIA(int colonne) {
        try {
            int ligne = game.getLigneVideByColonne(colonne + 1);
            game.setCoup(ligne, colonne, j2.getId());
            partie.insertCoup(colonne + 1);
            interfaceJeu.ajouterCoupHistorique(colonne + 1, "j2");
            interfaceJeu.setCouleurButton(ligne, colonne, "yellow");

            Position pos = new Position(ligne, colonne);
            if (game.estGagnant(pos, j2.getId())) {
                j2.incrementerScore();
                j1.decrementerScore();
                interfaceJeu.updateScoreJ1(j1.getScore());
                interfaceJeu.updateScoreJ2(j2.getScore());
                afficherGagnant(j2.getNom());
            } else if (game.estFin()) {
                afficherMatchNul();
            } else {
                joueurCourant = j1; // Retour au joueur humain
                attendreIA = false; // CRITICAL: Permettre au joueur humain de jouer
            }
        } catch (CoupException e) {
            System.out.println("Erreur: " + e.getMessage());
            attendreIA = false; // Libérer le flag même en cas d'erreur
        }
    }

    public void setFenetre(BorderPane fenetre) {
        this.fenetre = fenetre;
    }

    public InterfaceJeuPuissance getInterfaceJeu() {
        return interfaceJeu;
    }

    public void setInterfaceJeu(InterfaceJeuPuissance interfaceJeu) {
        this.interfaceJeu = interfaceJeu;
    }

    public Joueur getJ1() {
        return j1;
    }

    public void setJ1(Joueur j1) {
        this.j1 = j1;
    }

    public Joueur getJ2() {
        return j2;
    }

    public void setJ2(Joueur j2) {
        this.j2 = j2;
    }

    public Joueur getJoueurCourant() {
        return joueurCourant;
    }

    public void setJoueurCourant(Joueur joueurCourant) {
        this.joueurCourant = joueurCourant;
    }

    public Game getGame() {
        return game;
    }

    public void setGame(Game game) {
        this.game = game;
    }

    public Partie getPartie() {
        return partie;
    }

    public void setPartie(Partie partie) {
        this.partie = partie;
    }

    /**
     * Simule une partie entre deux IA
     */
    private void simulerPartieIA() {
        List<Joueur> joueurs = daoJoueur.findAll();
        if (joueurs.size() < 2) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Erreur");
            alert.setHeaderText("Pas assez de joueurs");
            alert.setContentText("Veuillez créer au moins 2 joueurs");
            alert.showAndWait();
            return;
        }

        j1 = joueurs.get(0);
        j2 = joueurs.get(1);
        modeIA = true; // Les deux joueurs sont des IA

        game = new Game(j1.getId(), j2.getId());
        partie = new Partie(j1, j2);
        joueurCourant = j1;

        interfaceJeu = new InterfaceJeuPuissance();
        interfaceJeu.dessiner();

        fenetre.setLeft(interfaceJeu.getPanneauJoueur1(j1.getNom() + " (IA)", j1.getScore()));
        fenetre.setCenter(interfaceJeu.getGrilleJeu());
        fenetre.setRight(interfaceJeu.getPanneauJoueur2(j2.getNom() + " (IA)", j2.getScore()));

        // Lancer la simulation dans un thread séparé pour ne pas bloquer l'UI
        new Thread(() -> {
            simulerPartieCompletement();
        }).start();
    }

    /**
     * Simule complètement une partie automatique
     */
    private void simulerPartieCompletement() {
        boolean partieTerminee = false;

        while (!partieTerminee) {
            try {
                Thread.sleep(2000); // Attendre 2 secondes entre chaque coup
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }

            try {
                // Choisir une colonne valide aléatoire
                java.util.Random rand = new java.util.Random();
                int colonneIA = -1;
                for (int i = 0; i < 100; i++) {
                    int col = rand.nextInt(7);
                    if (game.getGrille()[0][col] == 0) {
                        colonneIA = col;
                        break;
                    }
                }

                if (colonneIA >= 0) {
                    int ligne = game.getLigneVideByColonne(colonneIA + 1);
                    game.setCoup(ligne, colonneIA, joueurCourant.getId());
                    partie.insertCoup(colonneIA + 1);

                    // Mettre à jour l'interface
                    final int finalLigne = ligne;
                    final int finalColonne = colonneIA;
                    javafx.application.Platform.runLater(() -> {
                        String couleur = (joueurCourant == j1) ? "red" : "yellow";
                        interfaceJeu.setCouleurButton(finalLigne, finalColonne, couleur);
                        interfaceJeu.ajouterCoupHistorique(finalColonne + 1,
                                (joueurCourant == j1) ? "j1" : "j2");
                    });

                    Position pos = new Position(ligne, colonneIA);
                    if (game.estGagnant(pos, joueurCourant.getId())) {
                        joueurCourant.incrementerScore();
                        (joueurCourant == j1 ? j2 : j1).decrementerScore();
                        javafx.application.Platform.runLater(() -> {
                            interfaceJeu.updateScoreJ1(j1.getScore());
                            interfaceJeu.updateScoreJ2(j2.getScore());
                            afficherGagnant(joueurCourant.getNom());
                        });
                        partieTerminee = true;
                    } else if (game.estFin()) {
                        javafx.application.Platform.runLater(this::afficherMatchNul);
                        partieTerminee = true;
                    } else {
                        partie.modifierRole();
                        joueurCourant = partie.getJoueurCourant();
                    }
                } else {
                    // Grille pleine
                    javafx.application.Platform.runLater(this::afficherMatchNul);
                    partieTerminee = true;
                }
            } catch (CoupException e) {
                System.out.println("Coup IA invalide: " + e.getMessage());
                partie.modifierRole();
                joueurCourant = partie.getJoueurCourant();
            } catch (Exception e) {
                System.out.println("Erreur lors de la simulation: " + e.getMessage());
                e.printStackTrace();
                break;
            }
        }
    }

    /**
     * Exporte la partie actuelle
     */
    private void exporterPartie() {
        if (partie == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Erreur");
            alert.setHeaderText("Aucune partie");
            alert.setContentText("Veuillez d'abord lancer une partie");
            alert.showAndWait();
            return;
        }

        if (partie.getLisCoupJ().isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Erreur");
            alert.setHeaderText("Aucun coup joue");
            alert.setContentText("La partie doit contenir au moins un coup pour etre exportee.");
            alert.showAndWait();
            return;
        }

        boolean succes = gestionFichier.enregistrePartie(partie);
        if (!succes) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Erreur");
            alert.setHeaderText("Export impossible");
            alert.setContentText("Impossible d'enregistrer la partie dans le dossier 'parties'.");
            alert.showAndWait();
            return;
        }

        Path dossier = Paths.get(System.getProperty("user.dir"), "parties");
        String chemin = dossier.toAbsolutePath().toString();
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Succes");
        alert.setHeaderText("Partie exportee");
        alert.setContentText("La partie a ete exportee avec succes dans :\n" + chemin);
        alert.showAndWait();
    }

    /**
     * Affiche le formulaire pour ajouter un joueur
     */
    private void afficherAjouterJoueur() {
        javafx.scene.control.Dialog<String> dialog = new javafx.scene.control.Dialog<>();
        dialog.setTitle("Ajouter un joueur");
        dialog.setHeaderText("Entrez le nom du nouveau joueur");

        javafx.scene.layout.GridPane grid = new javafx.scene.layout.GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new javafx.geometry.Insets(20, 150, 10, 10));

        javafx.scene.control.TextField nomField = new javafx.scene.control.TextField();
        nomField.setPromptText("Nom du joueur");
        grid.add(new javafx.scene.control.Label("Nom:"), 0, 0);
        grid.add(nomField, 1, 0);

        dialog.getDialogPane().setContent(grid);

        javafx.scene.control.ButtonType okButtonType = new javafx.scene.control.ButtonType("Ajouter",
                javafx.scene.control.ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(okButtonType, javafx.scene.control.ButtonType.CANCEL);

        Optional<String> result = dialog.showAndWait();
        if (result.isPresent() && !nomField.getText().isEmpty()) {
            Joueur nouveauJoueur = new Joueur(0, nomField.getText(), 0);
            daoJoueur.insert(nouveauJoueur);
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Succès");
            alert.setHeaderText("Joueur ajouté");
            alert.setContentText("Le joueur " + nomField.getText() + " a été créé avec succès");
            alert.showAndWait();
        }
    }

    /**
     * Affiche la liste des joueurs triée par nombre de parties jouées
     */
    private void afficherListeJoueursParPartiesJouees() {
        List<Partie> toutesLesParties = daoPartie.findAll();

        // Compter le nombre de parties par joueur
        java.util.Map<Integer, Integer> partiesParJoueur = new java.util.HashMap<>();
        for (Partie p : toutesLesParties) {
            int id1 = p.getJ1().getId();
            int id2 = p.getJ2().getId();
            partiesParJoueur.put(id1, partiesParJoueur.getOrDefault(id1, 0) + 1);
            partiesParJoueur.put(id2, partiesParJoueur.getOrDefault(id2, 0) + 1);
        }

        // Créer une table avec les joueurs et leur nombre de parties
        TableView<Joueur> table = new TableView<>();
        TableColumn<Joueur, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        TableColumn<Joueur, String> colNom = new TableColumn<>("Nom");
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        TableColumn<Joueur, Integer> colScore = new TableColumn<>("Score");
        colScore.setCellValueFactory(new PropertyValueFactory<>("score"));
        TableColumn<Joueur, Integer> colParties = new TableColumn<>("Nombre de parties");
        colParties.setCellValueFactory(cellData -> {
            int nbParties = partiesParJoueur.getOrDefault(cellData.getValue().getId(), 0);
            return new javafx.beans.property.SimpleIntegerProperty(nbParties).asObject();
        });

        table.getColumns().addAll(colId, colNom, colScore, colParties);
        table.getItems().addAll(daoJoueur.findAll());

        fenetre.setCenter(table);
    }
}