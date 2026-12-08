
public class R2D2ttsZulu {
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

        StdAudio.play(bruit);
        StdAudio.save(nom, bruit);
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
}
