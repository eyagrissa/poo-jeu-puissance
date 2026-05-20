package app.mvc.vue;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.control.Label;
public class InterfaceJeuPuissance {

    private VBox historiqueJ1;
    private VBox historiqueJ2;

    private GridPane grilleJeu;
    private Button[][] tabButton;
    private Label labelNomJ1;
    private Label labelScoreJ1;
    private Label labelNomJ2;
    private Label labelScoreJ2;

    public InterfaceJeuPuissance() {
        this.grilleJeu = new GridPane();
        this.tabButton = new Button[6][7];
        this.labelNomJ1 = new Label();
        this.labelScoreJ1 = new Label();
        this.labelNomJ2 = new Label();
        this.labelScoreJ2 = new Label();
    }

    public void dessiner() {//! clear est oblig pour eviter les doublons
        grilleJeu.getChildren().clear();
        grilleJeu.setHgap(5);
        grilleJeu.setVgap(5);
        grilleJeu.setPadding(new Insets(10));
        
        historiqueJ1 = new VBox(5);
        historiqueJ2 = new VBox(5);
        historiqueJ1.setAlignment(Pos.CENTER);
        historiqueJ2.setAlignment(Pos.CENTER);

        for (int i = 0; i < 6; i++) {
            for (int j = 0; j < 7; j++) {
                Button btn = new Button();
                btn.setStyle(
                    "-fx-background-radius: 150em;" +
                    "-fx-min-width: 60px;" +
                    "-fx-min-height: 60px;" +
                    "-fx-max-width: 60px;" +
                    "-fx-max-height: 60px;" +
                    "-fx-background-color: white;" +
                    "-fx-border-color: #cccccc;" +
                    "-fx-border-radius: 150em;"
                );
                tabButton[i][j] = btn;
                grilleJeu.add(btn, j, i);
            }
        }
    }

    
    public void setCouleurButton(int numLigne, int numColonne, String couleur) {
        tabButton[numLigne][numColonne].setStyle(
            "-fx-background-radius: 150em;" +
            "-fx-min-width: 60px;" +
            "-fx-min-height: 60px;" +
            "-fx-max-width: 60px;" +
            "-fx-max-height: 60px;" +
            "-fx-background-color:" + couleur + ";"
        );
    }
    public void ajouterCoupHistorique(int numColonne, String joueur) {
    Label label = new Label(String.valueOf(numColonne));
    label.setStyle(
        "-fx-border-color: #cccccc;" +
        "-fx-border-width: 1px;" +
        "-fx-min-width: 30px;" +
        "-fx-min-height: 25px;" +
        "-fx-alignment: center;" +
        "-fx-font-size: 13px;"
    );
    if (joueur.equals("j1")) {
        historiqueJ1.getChildren().add(label);
    } else {
        historiqueJ2.getChildren().add(label);
    }
}








    public VBox getPanneauJoueur1(String nom, int score) {
        
        
        labelNomJ1.setText("Joueur 1\n" + nom);
        labelScoreJ1.setText("Score: " + score);
        labelNomJ1.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: red;");
        labelScoreJ1.setStyle("-fx-font-size: 13px;");
        VBox vbox = new VBox(10, labelNomJ1, labelScoreJ1, historiqueJ1);        vbox.setAlignment(Pos.CENTER);
        vbox.setAlignment(Pos.CENTER);
    vbox.setPadding(new Insets(10));
    return vbox;
    }

    public VBox getPanneauJoueur2(String nom, int score) {
        
        labelNomJ2.setText("Joueur 2\n" + nom);
        labelScoreJ2.setText("Score: " + score);
        labelNomJ2.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: yellow;");
        labelScoreJ2.setStyle("-fx-font-size: 13px;");
        VBox vbox = new VBox(10, labelNomJ2, labelScoreJ2, historiqueJ2);
    vbox.setAlignment(Pos.CENTER);
    vbox.setPadding(new Insets(10));
    return vbox;
    }

    public void updateScoreJ1(int score) {
        labelScoreJ1.setText("Score: " + score);
    }

    public void updateScoreJ2(int score) {
        labelScoreJ2.setText("Score: " + score);
    }

    public GridPane getGrilleJeu() {
        return grilleJeu;
    }
    
    public void setGrilleJeu(GridPane grilleJeu) {
        this.grilleJeu = grilleJeu;
    }

    public Button[][] getTabButton() {
        return tabButton;
    }

    public void setTabButton(Button[][] tabButton) {
    	this.tabButton = tabButton;
    }
    public VBox getHistoriqueJ1() { return historiqueJ1; }
    public VBox getHistoriqueJ2() { return historiqueJ2; }
}
