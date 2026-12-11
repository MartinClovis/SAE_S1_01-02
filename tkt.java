import java.util.Arrays;

public class R2D2ttsZulu {
    private static final String ROBOT_FERME = "R2D2/robot_1_transparent.png";
    private static final String ROBOT_OUVERT = "R2D2/robot_2_transparent.png";
    private static final String ROBOT_MECHANT_FERME = "R2D2/robot_3_transparent.png";
    private static final String ROBOT_MECHANT_OUVERT = "R2D2/robot_4_transparent.png";
    private static final double FMIN = 150.0;
    private static final double FMAX = 3000.0;
    private static final String ALPHABET = "AÀBCÇDEÉÈFGHIJKLMNOPQRSTUVWXYZaàâbcçdeéèêëfgh'" +
            "iîïjklmnoôöpqrstuùvwxyz0123456789.;?";
    private static final double FREQUENCY_STEP = (FMAX - FMIN) / ALPHABET.length();
    private static final String VOYELLES = "AÀEÉÈIOUYaàâeéèiîïoôuùy";
    private static final String PONCTUATION = ",;:.?!" ;

    private static final int DUREE_VOYELLE_MS = 100;
    private static final int DUREE_CONSONNE_CHIFFRE_MS = 50;
    private static final int PAUSE_ENTRE_LETTRES_MS = 5;
    private static final int DUREE_ESPACE_MS = 50;
    private static final int DUREE_PONCTUATION_MS = 150;
    private static final int DUREE_SILENCE_FINAL_MS = 200;


    
    public static void main(String[] args) {

        if (args.length == 0) {
            System.out.println("commande fausse il faut faire :\n------------------------------------------\n==> java R2D2ttsZulu {texte a lire} {nomfichier}\n------------------------------------------\nle nom de fichier n'est pas obligatiore");
            return;
        }
        String nom;
        if(args.length == 1){
            nom = "bruit.wav";
        } else {
            nom = args[1]+".wav";
        }

        double[] bruit = sonDuTexte(args[0]);
        StdAudio.save(nom, bruit);
        animation(args[0], bruit);
    }

    /**
     * Traduit la chaine fournie en entrée en
     * un tableau d'échantillons représentant le signal audio
     * @param texte le texte à lire
     * @return le tableau des échantillons du signal audio
     */
    private static double[] sonDuTexte(String texte) {

        double[] signal = new double[StdAudio.SAMPLE_RATE * dureeDuTexteMs(texte)/1000];
        int pos = 0;
        int pause = StdAudio.SAMPLE_RATE * PAUSE_ENTRE_LETTRES_MS /1000;

        for( int i = 0 ; i<texte.length();i++){
            char c = texte.charAt(i);
            if(dureeSymboleMs(c) == 0) continue;
            
            double[] s = sonDuSymbole(c);
            for (int j = 0; j < s.length; j++) {
                signal[pos + j] = s[j];
            }
            
            pos += s.length + pause;
        
        }

        return signal;
        
    }

    /**
     * Génère le signal audio associé à un symbole 'prononçable'
     * @param symbole
     * @return le tableau des échantillons du signal audio
     */
    private static double[] sonDuSymbole(char symbole) {
       int duree = dureeSymboleMs(symbole);
       if ( symbole == ' '|| PONCTUATION.indexOf(symbole)>=0){
            return new double[StdAudio.SAMPLE_RATE * duree/1000];
       }
       return sinus(frequence(symbole) ,duree);
    }

   /**
     * Calcule la durée audio du symbole en paramètre
     * @param symbole
     * @return durée en ms
     */
    private static int dureeSymboleMs(char symbole) {
        if (symbole == ' ') return DUREE_ESPACE_MS;
        if (PONCTUATION.indexOf(symbole) >= 0) return DUREE_PONCTUATION_MS;
        if (VOYELLES.indexOf(symbole) >= 0) return DUREE_VOYELLE_MS;
        if(ALPHABET.indexOf(symbole) >= 0) return DUREE_CONSONNE_CHIFFRE_MS;
        return 0;
    }

    /**
     * Calcule la durée audio du texte en paramètre
     * @param texte
     * @return durée en ms
     */
    private static int dureeDuTexteMs(String texte) {
        int total = 0;
        for (char c : texte.toCharArray()){
        int d = dureeSymboleMs(c);
        if (d > 0) total += d + PAUSE_ENTRE_LETTRES_MS;
        }
        return total + DUREE_SILENCE_FINAL_MS;
    }

    /**
     * Calcule la fréquence de la sinusoïde associée au symbole
     * en paramètre.
     * @param symbole
     * @return fréquence associée au symbole, 0 si pas prononçable.
     */
    private static double frequence(char symbole) {
        int position = ALPHABET.indexOf(symbole);
        if(position < 0 ) return 0;
        return FMIN + position * FREQUENCY_STEP;
    }

    /**
     * Génère un signal sinusoïdal pur
     * @param frequence
     * @param dureeMs
     * @return tableau des échantillons
     */
    private static double[] sinus(double frequence, int dureeMs) {
        int n = StdAudio.SAMPLE_RATE * dureeMs / 1000;
        double[] sin = new double[n];
        for (int i = 0 ; i<n ; i++){
            sin[i] = Math.sin(2*Math.PI*frequence *i / StdAudio.SAMPLE_RATE);
        } 
        return sin;
    }


    

    /*************************************
     * Méthodes pour l'animation de R2D2 *
     *************************************/

    // Vous définirez ici les méthodes nécessaires pour l'animation de R2D2   

    public static void animation(String texte, double[] signal) {
        StdDraw.enableDoubleBuffering();

        int position = 0;
        int pause = StdAudio.SAMPLE_RATE * PAUSE_ENTRE_LETTRES_MS / 1000;
        boolean boucheOuverte = false;
        boolean imageAffichee = false;
        boolean modeMechantAffiche = false;

for (int i = 0; i < texte.length(); i++) {
    char c = texte.charAt(i);
    int duree = dureeSymboleMs(c);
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