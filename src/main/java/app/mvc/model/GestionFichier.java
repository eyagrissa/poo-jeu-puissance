package app.mvc.model;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class GestionFichier {

    private static final String PARTIES_DIR = "parties";

    public GestionFichier() {
        createDirectory(PARTIES_DIR);
    }

    public void createDirectory(String dossier) {
        try {
            Path path = Paths.get(System.getProperty("user.dir"), dossier);
            if (!Files.exists(path)) {
                Files.createDirectories(path);
            }
        } catch (IOException e) {
            System.err.println("GestionFichier: impossible de creer le dossier " + dossier + " - " + e.getMessage());
        }
    }

    public boolean enregistrePartie(Partie p) {
        createDirectory(PARTIES_DIR);
        String nomFichier = p.getDate() + "_" + p.getJ1().getId() + "_" + p.getJ2().getId() + ".bin";
        Path chemin = getPartiesPath().resolve(nomFichier);
        try (FileOutputStream fos = new FileOutputStream(chemin.toFile());
                ObjectOutputStream oos = new ObjectOutputStream(fos)) {
            oos.writeObject(p);
            System.out.println("Partie sauvegardee : " + chemin.toAbsolutePath());
            return true;
        } catch (IOException e) {
            System.err.println("GestionFichier: erreur d'enregistrement - " + e.getMessage());
            return false;
        }
    }

    public Partie lecture(String nomFichier) {
        Path chemin = getPartiesPath().resolve(nomFichier);
        if (!Files.exists(chemin)) {
            System.err.println("GestionFichier: fichier introuvable -> " + chemin.toAbsolutePath());
            return null;
        }
        try (FileInputStream fis = new FileInputStream(chemin.toFile());
                ObjectInputStream ois = new ObjectInputStream(fis)) {
            return (Partie) ois.readObject();
        } catch (Exception e) {
            System.err.println("GestionFichier: erreur de lecture - " + e.getMessage());
            return null;
        }
    }

    public List<String> listFile(String dossier) {
        createDirectory(dossier);
        List<String> liste = new ArrayList<>();
        Path path = Paths.get(System.getProperty("user.dir"), dossier);
        if (Files.exists(path) && Files.isDirectory(path)) {
            try {
                Files.list(path).filter(Files::isRegularFile).forEach(file -> liste.add(file.getFileName().toString()));
            } catch (IOException e) {
                System.err.println("GestionFichier: impossible de lister les fichiers - " + e.getMessage());
            }
        }
        return liste;
    }

    private Path getPartiesPath() {
        return Paths.get(System.getProperty("user.dir"), PARTIES_DIR);
    }
}