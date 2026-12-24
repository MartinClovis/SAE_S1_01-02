import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.io.FileWriter;

public class R2D2ttsZulu {

    public static void main(String[] args) {

        animation a = new animation();
        decryptage d = new decryptage();
        cryptage cr = new cryptage();

        if(args.length == 0 || !(args[0].equals("cryptage") || args[0].equals("decryptage"))) {
            System.out.println("commande fausse il faut faire :");
            System.out.println("------------------------------------------:");
            System.out.println("==> java R2D2ttsZulu.java {cryptage} {texte a lire} {nomfichier}");
            System.out.println("==> java R2D2ttsZulu.java {cryptage} {fichier} {nomfichier}");
            System.out.println("==> java R2D2ttsZulu.java {decryptage} {fichier} {nom voulue pour le fichier de sortie}" );
            System.out.println("------------------------------------------");
            System.out.println("pour crypter le nom de fichier n'est pas obligatiore");
            System.out.println("pour decrypter le nom de sortie du fichier n'est pas obligatiore");
            
            return;
        }

        String nom;
        String fichier;

        if(args[0].equals("cryptage")){
            if(args.length == 2){
            nom = "audio/bruit.wav";
            } else {
                nom = "audio/"+ args[2]+".wav";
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
            if(args.length == 2){
            fichier = "texte/"+ "bruit.txt";
            } else {
                fichier ="texte/"+ args[2]+".txt";
            }


            double[] signal = StdAudio.read("audio/" + args[1]+".wav");
            String texteDechiffre = d.texteDuSon(signal);
            a.animation(texteDechiffre, signal);
            System.out.println(texteDechiffre);
            // pour ecrire la réponse dans un fichier texte
            try (FileWriter writer = new FileWriter(fichier)) {
                writer.write(texteDechiffre);
                System.out.println("Valeur écrite dans " + fichier+" dans le dossier texte");
            } catch (IOException e) {
                System.out.println("Erreur : " + e.getMessage());
            }
        }       
    }

    private static String lireFichierTexte(String chemin) {
        try {
            String contenu = new String(Files.readAllBytes(Paths.get("texte/" + chemin)), StandardCharsets.UTF_8);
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
    
    // nous l'avons fait dans le fichier animation.java car le code est plus facile a lire quand il est fait en objet
    // et c'est plus facile de s'y retrouver que d'avoir beaucoup de fonction dans un seul fichier main
    // il en vas de meme pour le cryptage et decryptage qui ont chaqu'un leur fichier

}