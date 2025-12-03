package test;

import singleton.*;
import builder.Film;
import builder.Stato_visione;
import builder.Valutazione_personale;
import org.junit.jupiter.api.*;
import java.io.File;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DatabaseConnectionTest {

 private static final String TEST_FILE_PATH = "test_films.txt";
 private DatabaseConnection db;

 @BeforeEach
 void setUp() {
     // Pulisce l'istanza precedente senza Reflection
     DatabaseConnection.resetInstance(); 
     
     // Crea una nuova istanza usando il percorso di test
     db = DatabaseConnection.getInstance(TEST_FILE_PATH);
     
     // Pulisce la lista per i test e salva
     db.getFilms().clear();
     db.saveToFile();
 }
 
 @AfterEach
 void tearDown() {
     // Elimina il file di test dopo ogni test
     File file = new File(TEST_FILE_PATH);
     if (file.exists()) file.delete();
     
     // Resetta l'istanza dopo ogni test
     DatabaseConnection.resetInstance();
 }
 
 // --- Test Singleton Pattern ---
 
 @Test
 @DisplayName("Verifica che getInstance restituisca sempre la stessa istanza per lo stesso file")
 void testGetInstanceIsSingleton() {
     DatabaseConnection firstInstance = DatabaseConnection.getInstance(TEST_FILE_PATH);
     DatabaseConnection secondInstance = DatabaseConnection.getInstance(TEST_FILE_PATH);
     
     // Dovrebbero essere lo stesso oggetto in memoria
     assertSame(firstInstance, secondInstance, "Le due istanze dovrebbero essere le stesse (Singleton)");
 }
 
 @Test
 @DisplayName("Verifica istanze separate per file diversi")
 void testGetInstanceSeparateFiles() {
     DatabaseConnection db1 = DatabaseConnection.getInstance("file1.txt");
     DatabaseConnection.resetInstance(); // Deve resettare per caricare il secondo
     DatabaseConnection db2 = DatabaseConnection.getInstance("file2.txt");

     assertNotSame(db1, db2, "Istanze per file diversi dovrebbero essere separate");
 }

 // --- Test Operazioni su Dati ---

 /*@Test
 @DisplayName("Verifica che nextId generi ID in sequenza")
 void testNextIdGeneratesSequence() {
     String id1 = db.nextId(); // F1
     String id2 = db.nextId(); // F2
     
     assertEquals("F1", id1, "Il primo ID dovrebbe essere F1");
     assertEquals("F2", id2, "Il secondo ID dovrebbe essere F2");
 }*/
 
 @Test
 @DisplayName("Verifica il salvataggio su file e il caricamento corretto")
 void testSaveAndLoadFromFile() {
     Film film1 = new Film.Builder()
             .setGenere("Azione")
             .setTitolo("Matrix")
             .setRegista("Wachowski")
             .setAnno(1999)
             .setSv(Stato_visione.VISTO)
             .setVp(Valutazione_personale.CINQUE)
             .build();
     
     db.getFilms().add(film1);
     db.saveToFile();

     // Resetta il Singleton per forzare un ricaricamento dal file
     DatabaseConnection.resetInstance(); 
     
     // Re-inizializza, caricando i dati dal file di test
     DatabaseConnection newDb = DatabaseConnection.getInstance(TEST_FILE_PATH); 
     List<Film> loadedFilms = newDb.getFilms();

     assertEquals(1, loadedFilms.size(), "Dopo il ricaricamento ci dovrebbe essere 1 film");
     
     Film loadedFilm = loadedFilms.get(0);
     assertEquals("Matrix", loadedFilm.getTitolo());
 }
 
 @Test
 @DisplayName("Verifica il caricamento di un file vuoto o inesistente")
 void testLoadFromFileNoFile() {
     // Assicurati che il file non esista
     File file = new File(TEST_FILE_PATH);
     if (file.exists()) file.delete();
     
     // Resetta e crea una nuova istanza (dovrebbe caricare una lista vuota)
     DatabaseConnection.resetInstance();
     DatabaseConnection emptyDb = DatabaseConnection.getInstance(TEST_FILE_PATH);
     
     assertTrue(emptyDb.getFilms().isEmpty(), "La lista film dovrebbe essere vuota se il file non esiste");
 }
}