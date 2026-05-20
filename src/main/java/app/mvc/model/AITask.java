package app.mvc.model;

import javafx.concurrent.Task;
import java.util.Random;

/**
 * AITask - Tâche pour gérer les mouvements de l'IA dans un thread séparé
 * 
 * Concept: Cette classe hérite de Task et reçoit une référence au Game objet
 * (passage par adresse)
 * L'IA modifie l'état du Game qui est visible dans le thread principal
 * 
 * @author Classe Task prédéfinie JavaFX
 */
public class AITask extends Task<Integer> {

    private Game game; // Objet partagé - passage par référence (adresse)
    private int aiPlayerId;
    private Random rand;

    /**
     * Constructeur - reçoit l'objet Game existant et l'ID du joueur IA
     * 
     * @param game       - Référence au Game (modifications visibles au thread
     *                   parent)
     * @param aiPlayerId - ID du joueur IA
     */
    public AITask(Game game, int aiPlayerId) {
        this.game = game;
        this.aiPlayerId = aiPlayerId;
        this.rand = new Random();
    }

    /**
     * Méthode call() - Exécutée dans un thread séparé
     * Calcule et effectue le mouvement de l'IA
     * 
     * @return La colonne choisie par l'IA
     */
    @Override
    protected Integer call() throws Exception {
        // Simuler un délai pour que l'IA réfléchisse
        Thread.sleep(1000 + rand.nextInt(2000)); // 1-3 secondes

        // Stratégie IA simple: vérifier les coups possibles
        int colonne = choisirColonne();

        updateMessage("IA joue colonne " + colonne);
        updateProgress(100, 100);

        return colonne;
    }

    /**
     * Choisit la meilleure colonne pour l'IA
     * Stratégie:
     * 1. Chercher à gagner
     * 2. Bloquer l'adversaire
     * 3. Jouer au centre
     * 4. Aléatoire
     * 
     * @return La colonne choisie
     */
    private int choisirColonne() {
        int adversaireId = (aiPlayerId == 1) ? 2 : 1;

        // 1. Essayer de gagner
        for (int col = 0; col < 7; col++) {
            if (colonneValide(col)) {
                int ligne = trouverLigneDisponible(col);
                if (ligne != -1) {
                    // Simuler le coup
                    int valeurAncienne = game.getGrille()[ligne][col];
                    game.getGrille()[ligne][col] = aiPlayerId;

                    Position pos = new Position(ligne, col);
                    if (game.estGagnant(pos, aiPlayerId)) {
                        game.getGrille()[ligne][col] = valeurAncienne; // Restaurer
                        return col;
                    }
                    game.getGrille()[ligne][col] = valeurAncienne; // Restaurer
                }
            }
        }

        // 2. Bloquer l'adversaire
        for (int col = 0; col < 7; col++) {
            if (colonneValide(col)) {
                int ligne = trouverLigneDisponible(col);
                if (ligne != -1) {
                    // Simuler le coup adverse
                    int valeurAncienne = game.getGrille()[ligne][col];
                    game.getGrille()[ligne][col] = adversaireId;

                    Position pos = new Position(ligne, col);
                    if (game.estGagnant(pos, adversaireId)) {
                        game.getGrille()[ligne][col] = valeurAncienne; // Restaurer
                        return col;
                    }
                    game.getGrille()[ligne][col] = valeurAncienne; // Restaurer
                }
            }
        }

        // 3. Préférer le centre
        if (colonneValide(3))
            return 3;

        // 4. Jouer une colonne valide aléatoire
        for (int i = 0; i < 100; i++) {
            int col = rand.nextInt(7);
            if (colonneValide(col)) {
                return col;
            }
        }

        return 0;
    }

    /**
     * Vérifie si une colonne est valide (pas pleine)
     * 
     * @param col - Index de colonne
     * @return true si colonne valide
     */
    private boolean colonneValide(int col) {
        return game.getGrille()[0][col] == 0;
    }

    /**
     * Trouve la ligne disponible pour une colonne donnée
     * 
     * @param col - Index de colonne
     * @return Index de ligne, ou -1 si colonne pleine
     */
    private int trouverLigneDisponible(int col) {
        for (int ligne = 5; ligne >= 0; ligne--) {
            if (game.getGrille()[ligne][col] == 0) {
                return ligne;
            }
        }
        return -1;
    }
}
