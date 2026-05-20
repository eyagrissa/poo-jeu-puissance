package app.mvc.model;

import java.io.Serializable;

import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;

public class Partie implements Serializable {
    private int id;

    private LocalDate date;
    private Game game;
    private Joueur j1;
    private Joueur j2;
    private Joueur joueurCourant;
    private int nbJetonsJ1;
    private int nbJetonsJ2;
    private List<Coup> lisCoupJ;

    public Partie(Joueur j1, Joueur j2) {
        this.j1 = j1;
        this.j2 = j2;
        this.game = new Game(j1.getId(), j2.getId());
        this.joueurCourant = j1;
        this.nbJetonsJ1 = 21;
        this.nbJetonsJ2 = 21;
        this.lisCoupJ = new ArrayList<>();
        this.date = LocalDate.now();
    }

    public void lancerPartie() {
        boolean fini = false;

        while (!fini) {
            System.out.println("\nTour de : " + joueurCourant.getNom());
            int colonne = joueurCourant.choisirCoup();
            try {
                int ligne = game.getLigneVideByColonne(colonne);

                insertCoup(colonne);

                Position p = new Position(ligne, colonne);
                game.setCoup(ligne, colonne - 1, joueurCourant.getId());

                if (game.estGagnant(p, joueurCourant.getId())) {
                    System.out.println("VICTOIRE ! " + joueurCourant.getNom() + " a gagné !");
                    joueurCourant.incrementerScore();
                    fini = true;
                } else if (game.estFin()) {
                    System.out.println("Match nul !");
                    fini = true;
                } else {
                    modifierRole();
                }
            } catch (CoupException e) {
                System.out.println("Erreur de coup : " + e.getMessage());
            }
        }
    }

    public void modifierRole() {
        if (this.joueurCourant == j1) {
            this.joueurCourant = j2;
        } else {
            this.joueurCourant = j1;
        }
    }

    public void insertCoup(int numColonne) {
        if (this.joueurCourant.getId() == j1.getId()) {
            lisCoupJ.add(new Coup(numColonne));
            nbJetonsJ1--;
        } else {

            if (!lisCoupJ.isEmpty()) {
                lisCoupJ.get(lisCoupJ.size() - 1).setCoupJ2(numColonne);
            }
            nbJetonsJ2--;
        }
    }

    public Joueur getJoueurCourant() {
        return joueurCourant;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Joueur getJ1() {
        return j1;
    }

    public Joueur getJ2() {
        return j2;
    }

    public int getScoreJ1() {
        return j1.getScore();
    }

    public int getScoreJ2() {
        return j2.getScore();
    }

    public LocalDate getDate() {
        return date;
    }

    public List<Coup> getLisCoupJ() {
        return lisCoupJ;
    }

    public Game getGame() {
        return game;
    }
}
