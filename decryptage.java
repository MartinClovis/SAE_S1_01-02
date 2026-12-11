public class decryptage {
    
    private static final String ALPHABET = "AÀBCÇDEÉÈFGHIJKLMNOPQRSTUVWXYZaàâbcçdeéèêëfgh'" +
            "iîïjklmnoôöpqrstuùvwxyz0123456789.;?";
    private static final String PONCTUATION = ",;:.?!" ;

    private static final int PAUSE_ENTRE_LETTRES_MS = 5;
    private static final int DUREE_ESPACE_MS = 50;
    private static final int DUREE_PONCTUATION_MS = 150;
    private static final int DUREE_SILENCE_FINAL_MS = 200;

   
    private static final double SEUIL = 0.001;

    /** Vrai si les 'len' échantillons à partir de 'debut' sont (quasi) nuls */
    private  boolean estSilence(double[] s, int debut, int len) {
        if (debut + len > s.length) len = s.length - debut;
        for (int k = 0; k < len; k++) {
            if (Math.abs(s[debut + k]) >= SEUIL) return false;
        }
        return true;
    }

        /** Retrouve le texte à partir du signal */
    public String texteDuSon(double[] s) {
        StringBuilder sb = new StringBuilder();
        int minSilence = StdAudio.SAMPLE_RATE * 2 / 1000;   // 2 ms
        int i = 0;
        while (i < s.length) {
            int j = i;
            if (estSilence(s, i, minSilence)) {
                // on avance tant que le signal est nul
                while (j < s.length && Math.abs(s[j]) < SEUIL) j++;
                int dureeMs = (j - i) * 1000 / StdAudio.SAMPLE_RATE;
                sb.append(texteDuSilence(dureeMs, i == 0, j == s.length));
            } else {
                // on avance tant qu'on est dans un son
                while (j < s.length && !estSilence(s, j, minSilence)) j++;
                sb.append(symboleDuSegment(s, i, j));
            }
            i = j;
        }
        return sb.toString();
    }

    /** Cherche le symbole dont la sinusoïde ressemble le plus au segment [debut, fin[ */
    private char symboleDuSegment(double[] s, int debut, int fin) {
        cryptage cr = new cryptage();
        char meilleur = '?';
        double meilleurScore = -1;
            for (int c = 0; c < ALPHABET.length(); c++) {
                char symbole = ALPHABET.charAt(c);
                if (PONCTUATION.indexOf(symbole) >= 0) continue;  // jamais émis comme son
                double f = cr.frequence(symbole);
                double score = 0;
                for (int k = 0; k < fin - debut; k++) {
                    score += s[debut + k] * Math.sin(2 * Math.PI * f * k / StdAudio.SAMPLE_RATE);
                }
                if (score > meilleurScore) {
                    meilleurScore = score;
                    meilleur = symbole;
                }
            }
        return meilleur;
    }

    /** Convertit la durée d'un silence en espace ou ponctuation */
    private String texteDuSilence(int dureeMs, boolean auDebut, boolean alaFin) {
        int reste = dureeMs;
        if (!auDebut) reste -= PAUSE_ENTRE_LETTRES_MS;   
        if (alaFin)   reste -= DUREE_SILENCE_FINAL_MS;   
        StringBuilder sb = new StringBuilder();
        while (reste > 30) {
            if (reste >= DUREE_PONCTUATION_MS - 10) {
                sb.append('.');
                reste -= DUREE_PONCTUATION_MS + PAUSE_ENTRE_LETTRES_MS;
            } else {
                sb.append(' ');
                reste -= DUREE_ESPACE_MS + PAUSE_ENTRE_LETTRES_MS;
            }
        }
        return sb.toString();
    }




}
