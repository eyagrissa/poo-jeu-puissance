package app.mvc.model;

import javafx.concurrent.Service;
import javafx.concurrent.Task;

/**
 * AIService - Service qui gère l'exécution de l'IA
 * 
 * Concept: Service encapsule le Task et permet de:
 * - Exécuter la tâche de l'IA dans un thread séparé
 * - Gérer les callbacks (onSucceeded, onFailed)
 * - Partager l'objet Game avec modifications visibles au thread principal
 * 
 * @author Service prédéfini JavaFX
 */
public class AIService extends Service<Integer> {

    private Game game; // Objet partagé
    private int aiPlayerId;

    /**
     * Constructeur
     * 
     * @param game       - Référence au Game objet
     * @param aiPlayerId - ID du joueur IA
     */
    public AIService(Game game, int aiPlayerId) {
        this.game = game;
        this.aiPlayerId = aiPlayerId;
    }

    /**
     * Crée une nouvelle tâche AITask chaque fois qu'on appelle start() ou restart()
     * 
     * @return Nouvelle instance de AITask avec les objets partagés
     */
    @Override
    protected Task<Integer> createTask() {
        return new AITask(game, aiPlayerId);
    }
}
