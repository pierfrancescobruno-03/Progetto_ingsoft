package test;

import builder.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class FilmTest {

    @Test
    @DisplayName("Verifica la corretta costruzione di Film tramite il Builder")
    void testFilmBuilder() {
        // Dati di test
        String genere = "Azione";
        String titolo = "Die Hard";
        String regista = "John McTiernan";
        int anno = 1988;
        Stato_visione sv = Stato_visione.VISTO;
        Valutazione_personale vp = Valutazione_personale.CINQUE;

        // Costruzione dell'oggetto Film
        Film film = new Film.Builder()
                .setGenere(genere)
                .setTitolo(titolo)
                .setRegista(regista)
                .setAnno(anno)
                .setSv(sv)
                .setVp(vp)
                .build();

        // Asserzioni per verificare che tutti i campi siano stati impostati correttamente
        assertNotNull(film, "L'oggetto Film non deve essere null");
        assertEquals(genere, film.getGenere(), "Il genere non corrisponde");
        assertEquals(titolo, film.getTitolo(), "Il titolo non corrisponde");
        assertEquals(regista, film.getRegista(), "Il regista non corrisponde");
        assertEquals(anno, film.getAnno(), "L'anno non corrisponde");
        assertEquals(sv, film.getSv(), "Lo stato di visione non corrisponde");
        assertEquals(vp, film.getVp(), "La valutazione personale non corrisponde");
    }

    @Test
    @DisplayName("Verifica il metodo toString() per una rappresentazione leggibile")
    void testToStringOutput() {
        Film film = new Film.Builder()
                .setGenere("Horror")
                .setTitolo("It")
                .setRegista("Andy Muschietti")
                .setAnno(2017)
                .setSv(Stato_visione.DA_VEDERE)
                .setVp(Valutazione_personale.TRE)
                .build();
        
        String expected = "Horror: It (2017) prodotto da Andy Muschietti Stato visione: DA_VEDEREvalutazione personale: TRE stelle";
        
        assertEquals(expected, film.toString(), "Il metodo toString() non produce l'output atteso");
    }
}
