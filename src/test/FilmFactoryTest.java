package test;

import factory.*;
import builder.Film;
import builder.Stato_visione;
import builder.Valutazione_personale;
import observer.FilmObserver;
import org.junit.jupiter.api.*;
import singleton.DatabaseConnection;

import java.io.File;
import java.util.List;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

@SuppressWarnings("unused")
class FilmFactoryTest {
    
    private static final String TEST_FILE_PATH = "factory_test_films.txt";
    private Film mockFilm1; // 1984, QUATTRO
    private Film mockFilm2; // 1997, CINQUE
    private DatabaseConnection db;

    // Classe Mock per osservare le notifiche
    static class MockObserver implements FilmObserver {
        int addedCount = 0;
        int removedCount = 0;
        
        @Override
        public void onFilmAdded(Film film) { addedCount++; }
        
        @Override
        public void onFilmRemoved(Film film) { removedCount++; }
    }
    
    @BeforeEach
    void setUp() throws Exception {
        // 1. ISOLAMENTO DATABASE: Resetta e crea una nuova istanza di test
        DatabaseConnection.resetInstance();
        db = DatabaseConnection.getInstance(TEST_FILE_PATH);
        
        // 2. ISOLAMENTO FACTORY: Forza FilmFactory ad usare l'istanza di test
        FilmFactory.setTestDatabase(db);
        
        // Pulisce i dati e salva per iniziare da zero
        db.getFilms().clear();
        db.saveToFile();

        // 3. POPOLAMENTO DATI MOCK
        mockFilm1 = FilmFactory.createFilm("Azione", "Terminator", "Cameron", 1984, Stato_visione.VISTO, Valutazione_personale.QUATTRO);
        mockFilm2 = FilmFactory.createFilm("Commedia", "La Vita è Bella", "Benigni", 1997, Stato_visione.DA_VEDERE, Valutazione_personale.CINQUE);
    }
    
    @AfterEach
    void tearDown() {
        // Pulisce il file di test
        File file = new File(TEST_FILE_PATH);
        if (file.exists()) file.delete();
        
        // Resetta l'istanza dopo il test e la Factory a usare il DB di produzione (pulizia)
        DatabaseConnection.resetInstance();
        FilmFactory.setTestDatabase(DatabaseConnection.getInstance());
    }

    // --- Test CRUD e Observer ---
    
    @Test
    @DisplayName("Verifica la creazione di un film (createFilm)")
    void testCreateFilm() {
        FilmFactory.createFilm("SciFi", "Inception", "Nolan", 2010, Stato_visione.IN_VISIONE, Valutazione_personale.CINQUE);
        
        // 2 film iniziali + 1 nuovo = 3
        assertEquals(3, db.getFilms().size(), "Ci dovrebbero essere 3 film nella lista");
    }
    
    @Test
    @DisplayName("Verifica la rimozione di un film (removeFilm)")
    void testRemoveFilm() {
        FilmFactory.removeFilm(mockFilm1);
        
        assertEquals(1, db.getFilms().size(), "Dopo la rimozione ci dovrebbe essere 1 film");
        assertFalse(db.getFilms().contains(mockFilm1), "Il film rimosso non deve essere nella lista");
    }
    
    @Test
    @DisplayName("Verifica la modifica di un film (modifyFilm)")
    void testModifyFilm() {
        Film filmToModify = mockFilm1; 
        
        Film updatedFilm = new Film.Builder()
                .setGenere("Fantascienza") 
                .setTitolo("Terminator 2")
                .setRegista("Cameron")
                .setAnno(1991) 
                .setSv(Stato_visione.IN_VISIONE)
                .setVp(Valutazione_personale.QUATTRO)
                .build();
        
        // La logica modifyFilm() nel codice fornito crea un nuovo film e rimuove il vecchio
        FilmFactory.modifyFilm(filmToModify, updatedFilm);
        
        assertEquals(2, db.getFilms().size(), "La dimensione della lista non dovrebbe cambiare");
        assertFalse(db.getFilms().contains(filmToModify), "Il vecchio film non deve esserci");
        
        Film foundFilm = db.getFilms().stream()
                               .filter(f -> f.getTitolo().equals("Terminator 2"))
                               .findFirst().orElse(null);

        assertNotNull(foundFilm, "Il film aggiornato dovrebbe essere nella lista");
        assertEquals(1991, foundFilm.getAnno());
    }

    @Test
    @DisplayName("Verifica la notifica degli Observer dopo l'aggiunta e la rimozione")
    void testObserverNotifications() {
        MockObserver observer = new MockObserver();
        FilmFactory.addObserver(observer);
        
        Film newFilm = FilmFactory.createFilm("A", "B", "C", 2000, Stato_visione.VISTO, Valutazione_personale.UNO);
        FilmFactory.removeFilm(newFilm);
        
        assertEquals(1, observer.addedCount, "L'Observer dovrebbe essere notificato 1 volta per l'aggiunta");
        assertEquals(1, observer.removedCount, "L'Observer dovrebbe essere notificato 1 volta per la rimozione");
    }

    // --- Test Ricerca e Filtro ---
    
    @Test
    @DisplayName("Ricerca per titolo (parziale, case-insensitive)")
    void testSearchByTitle() {
        List<Film> results = FilmFactory.searchByTitle("termin"); 
        
        assertEquals(1, results.size());
        assertEquals("Terminator", results.get(0).getTitolo());
    }
    
    @Test
    @DisplayName("Ricerca per regista (parziale, case-insensitive)")
    void testSearchByDirector() {
        List<Film> results = FilmFactory.searchByDirector("Camero"); 
        
        assertEquals(1, results.size());
        assertEquals("Terminator", results.get(0).getTitolo());
    }
    
    @Test
    @DisplayName("Filtra per Stato di Visione")
    void testFilterByStato() {
        List<Film> visto = FilmFactory.filterByStato(Stato_visione.VISTO);
        
        assertEquals(1, visto.size());
        assertEquals("Terminator", visto.get(0).getTitolo());
    }

    @Test
    @DisplayName("Filtra per Valutazione Personale")
    void testFilterByValutazione() {
        List<Film> cinqueStelle = FilmFactory.filterByValutazione(Valutazione_personale.CINQUE);
        
        assertEquals(1, cinqueStelle.size());
        assertEquals("La Vita è Bella", cinqueStelle.get(0).getTitolo());
    }
    
    @Test
    @DisplayName("Filtra per ID/Genere (parziale, case-insensitive)")
    void testFilterById() {
        List<Film> results = FilmFactory.filterById("azio");
        assertEquals(1, results.size());
        assertEquals("Terminator", results.get(0).getTitolo());
    }

    // --- Test Ordinamento ---
    
    @Test
    @DisplayName("Ordina per Titolo (crescente e decrescente)")
    void testSortByTitle() {
        List<Film> asc = FilmFactory.sortByTitle(true);
        // La Vita è Bella (L) prima di Terminator (T)
        assertEquals("La Vita è Bella", asc.get(0).getTitolo()); 
        
        List<Film> desc = FilmFactory.sortByTitle(false);
        assertEquals("Terminator", desc.get(0).getTitolo());
    }

    @Test
    @DisplayName("Ordina per Anno (crescente e decrescente)")
    void testSortByYear() {
        List<Film> asc = FilmFactory.sortByYear(true);
        // Anno minore (1984) deve essere il primo
        assertEquals(1984, asc.get(0).getAnno(), "L'ordinamento crescente per anno non è corretto");
        
        List<Film> desc = FilmFactory.sortByYear(false);
        // Anno maggiore (1997) deve essere il primo
        assertEquals(1997, desc.get(0).getAnno(), "L'ordinamento decrescente per anno non è corretto");
    }
    
    @Test
    @DisplayName("Ordina per Valutazione (crescente e decrescente)")
    void testSortByValutazione() {
        List<Film> asc = FilmFactory.sortByValutazione(true);
        // Valutazione minore (QUATTRO) deve essere la prima
        assertEquals(Valutazione_personale.QUATTRO, asc.get(0).getVp(), "L'ordinamento crescente per valutazione non è corretto");
        
        List<Film> desc = FilmFactory.sortByValutazione(false);
        // Valutazione maggiore (CINQUE) deve essere la prima
        assertEquals(Valutazione_personale.CINQUE, desc.get(0).getVp(), "L'ordinamento decrescente per valutazione non è corretto");
    }
}