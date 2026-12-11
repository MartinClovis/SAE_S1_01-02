import java.util.Arrays;

public class R2D2ttsZulu {
   

    private static final String ROBOT_FERME = "R2D2/robot_1_transparent.png";
    private static final String ROBOT_OUVERT = "R2D2/robot_2_transparent.png";
    private static final String ROBOT_MECHANT_FERME = "R2D2/robot_3_transparent.png";
    private static final String ROBOT_MECHANT_OUVERT = "R2D2/robot_4_transparent.png";
    
    private static final String PONCTUATION = ",;:.?!" ;

   
    private static final int PAUSE_ENTRE_LETTRES_MS = 5;
  
 
    public static void main(String[] args) {

        decryptage d = new decryptage();
        cryptage cr = new cryptage();

        if(args.length == 0 || !(args[0].equals("cryptage") || args[0].equals("decryptage"))) {
            System.out.println("commande fausse il faut faire :");
            System.out.println("------------------------------------------:");
            System.out.println("==> java R2D2ttsZulu.java {cryptage} {texte a lire} {nomfichier}");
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
            
            double[] bruit = cr.sonDuTexte(args[1]);

          
            StdAudio.save(nom, bruit);
            animation(args[1], bruit);
        }if(args[0].equals("decryptage")){
            double[] signal = StdAudio.read(args[1]);
            System.out.println(d.texteDuSon(signal));
        }       
    }

    

    
    /*************************************
     * Méthodes pour l'animation de R2D2 *
     *************************************/

    // Vous définirez ici les méthodes nécessaires pour l'animation de R2D2   

    public static void animation(String texte, double[] signal) {
        StdDraw.enableDoubleBuffering();
        cryptage cr = new cryptage();


        int position = 0;
        int pause = StdAudio.SAMPLE_RATE * PAUSE_ENTRE_LETTRES_MS / 1000;
        boolean boucheOuverte = false;
        boolean imageAffichee = false;
        boolean modeMechantAffiche = false;

for (int i = 0; i < texte.length(); i++) {
    char c = texte.charAt(i);
    int duree = cr.dureeSymboleMs(c);
    if (duree == 0) continue;

    boolean nouvelleBouche = c != ' ' && PONCTUATION.indexOf(c) < 0;
    boolean majuscule = Character.isUpperCase(c);
    boolean mechant = majuscule
            && ((i > 0 && Character.isUpperCase(texte.charAt(i - 1)))
            || (i + 1 < texte.length()
            && Character.isUpperCase(texte.charAt(i + 1))));

    if (!imageAffichee
            || nouvelleBouche != boucheOuverte
            || mechant != modeMechantAffiche) {
        if (mechant) {
            afficherMechant(nouvelleBouche);
        } else {
            afficherSansSourcils(nouvelleBouche);
        }
        StdDraw.show();
        boucheOuverte = nouvelleBouche;
        modeMechantAffiche = mechant;
        imageAffichee = true;
    }

    int tailleBloc = StdAudio.SAMPLE_RATE * duree / 1000 + pause;
    int fin = Math.min(position + tailleBloc, signal.length);
    StdAudio.play(Arrays.copyOfRange(signal, position, fin));
    position = fin;
}


//teste 2, c'était pour limiter les flash de l'image a l'écran mais il manquait le mode méchant
        // for (char c : texte.toCharArray()) {
        //     int duree = dureeSymboleMs(c);
        //     if (duree == 0) continue;

        //     boolean nouvelleBouche = c != ' ' && PONCTUATION.indexOf(c) < 0;

        //     if (!imageAffichee || nouvelleBouche != boucheOuverte) {
        //         afficherSansSourcils(nouvelleBouche);
        //         StdDraw.show();
        //         boucheOuverte = nouvelleBouche;
        //         imageAffichee = true;
        //     }

        //     int tailleBloc = StdAudio.SAMPLE_RATE * duree / 1000 + pause;
        //     int fin = Math.min(position + tailleBloc, signal.length);
        //     StdAudio.play(Arrays.copyOfRange(signal, position, fin));
        //     position = fin;
        // }

        if (position < signal.length) {
            if (boucheOuverte) {
                afficherSansSourcils(false);
                StdDraw.show();
            }
            StdAudio.play(Arrays.copyOfRange(signal, position, signal.length));
        }

        StdAudio.drain();
//teste 1, il parle mais est très basique, il y a beaucoup de flash et le mode méchant est manquant
    //     for (int debut = 0; debut < signal.length; debut += tailleBloc) {
    //         int fin = Math.min(debut + tailleBloc, signal.length);
    //         double energie = 0.0;

    //         for (int i = debut; i < fin ; i++){
    //             energie += signal[i] * signal[i];
    //         }

    //         boolean bruit = Math.sqrt(energie / (fin - debut)) > 0.01;
    //         boolean silence = c == ' '|| PONCTUATION.indexOf(c) >=0;
    //         boolean boucheOuverte = !silence;

    //         afficherSansSourcils(bruit);
    //         StdDraw.show();
    //         StdAudio.play(Arrays.copyOfRange(signal, debut, fin));
    //     }
    //     StdAudio.drain();
    }

    public  static void afficherSansSourcils(boolean bruit) {
        afficher(bruit ? ROBOT_OUVERT : ROBOT_FERME);
    }

    public static void afficherMechant(boolean bruit) {
        afficher(bruit ? ROBOT_MECHANT_OUVERT : ROBOT_MECHANT_FERME);
    }

    public static void afficher(String image) {
        StdDraw.clear();
        StdDraw.picture(0.5, 0.5, image);
    }

}
