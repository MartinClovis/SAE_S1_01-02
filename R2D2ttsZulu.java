import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

public class R2D2ttsZulu {

    public static void main(String[] args) {

        animation a = new animation();
        decryptage d = new decryptage();
        cryptage cr = new cryptage();

        if(args.length == 0 || !(args[0].equals("cryptage") || args[0].equals("decryptage"))) {
            System.out.println("commande fausse il faut faire :");
            System.out.println("------------------------------------------:");
            System.out.println("==> java R2D2ttsZulu.java {cryptage} {texte a lire} {nomfichier}");
            System.out.println("==> java R2D2ttsZulu.java {cryptage} {fichier.txt} {nomfichier}");
            System.out.println("==> java R2D2ttsZulu.java {decryptage} {fichier.wav}");
            System.out.println("------------------------------------------");
            System.out.println("pour crypter le nom de fichier n'est pas obligatiore");
            return;
        }

        String nom;

        if(args[0].equals("cryptage")){
            if(args.length == 2){
            nom = "bruit.wav";
            } else {
                nom = args[2]+".wav";
            }
            
            String texte = args[1];
            if (texte.toLowerCase().endsWith(".txt")) {
                texte = lireFichierTexte(texte);
                if (texte == null) return;
            }

            double[] bruit = cr.sonDuTexte(texte);

            StdAudio.save(nom, bruit);
            a.animation(texte, bruit);
        }if(args[0].equals("decryptage")){
            double[] signal = StdAudio.read(args[1]);
            a.animation(args[1],signal);
            System.out.println(d.texteDuSon(signal));
        }       
    }

    private static String lireFichierTexte(String chemin) {
        try {
            String contenu = new String(Files.readAllBytes(Paths.get(chemin)), StandardCharsets.UTF_8);
            return contenu.replace("\uFEFF", "")      
                          .replaceAll("[\\r\\n]+", " ")
                          .trim();
        } catch (IOException e) {
            System.out.println("Impossible de lire le fichier : " + chemin);
            return null;
        }
    }

    /*************************************
     * Méthodes pour l'animation de R2D2 *
     *************************************/

    // Vous définirez ici les méthodes nécessaires pour l'animation de R2D2   


}