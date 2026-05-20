package app.mvc.model;
import java.util.Scanner;
import java.io.Serializable;

public class Joueur implements Comparable<Joueur>, Serializable {    private String nom;
    private int id;
    private int score;

    public Joueur(int id, String nom, int score) {
        this.nom = nom;
        this.id = id;
        this.score = score;
    }

    public int choisirCoup() {
        Scanner scanner = new Scanner(System.in);
        System.out.print("choisit une colonne: ");
        while (!scanner.hasNextInt()) {
            System.out.print("EEntrez un nombre entier: ");
            scanner.next();
        }
        int colone = scanner.nextInt();
        return colone;
    }

    public void incrementerScore() {
        this.score++; 
    }

    public void decrementerScore() {
        this.score--; 
    }
    public int getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }
    public int getScore() {
        return score;
    }
    @Override
    public int compareTo(Joueur j) {
        return Integer.compare(this.score, j.score);
    }
}

