package singleton;

import builder.Film;
import builder.Stato_visione;
import builder.Valutazione_personale;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class DatabaseConnection {
    private static DatabaseConnection instance;
    private List<Film> films = new ArrayList<>();
    //private int idCounter = 1;
    private String filePath = "films.txt"; //ho eliminato final

    /*private DatabaseConnection() {
        loadFromFile();
    } */ //vecchio costruttore
    
    //nuovo costruttore
        private DatabaseConnection(String path) {
    	this.filePath = path;
    	loadFromFile();
    }
     
    /*public static DatabaseConnection getInstance() {
        if (instance == null) instance = new DatabaseConnection();
        return instance;
    }*/ // vecchio get instance
        
    // I due nuovi getInstance e resetInstance
    public static DatabaseConnection getInstance() {
    	return getInstance("films.txt");
    }
    
    public static DatabaseConnection getInstance(String filePath) {
    	if (instance == null || ! instance.filePath.equals(filePath)) {
    		instance = new DatabaseConnection(filePath);
    	}
    	return instance;
    }
    
    public static void resetInstance() {
    	instance = null;
    }

    public List<Film> getFilms() { return films; }

    //public String nextId() { return "F" + idCounter++; }

    public void saveToFile() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filePath, false))) {
            for (Film f : films) {
                bw.write(f.getGenere() + "|" + f.getTitolo() + "|" + f.getRegista() + "|" + f.getAnno() + "|" + f.getVp()
                + "|" + f.getSv());
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Errore salvataggio file: " + e.getMessage());
        }
    }

    private void loadFromFile() {
        File file = new File(filePath);
        if (!file.exists()) return;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] parts = line.split("\\|");
                if(parts.length != 6) {
                	System.out.println("Riga malformata, ignorata.");
                	continue;
                }
                String id = parts[0].trim();
                String title = parts[1].trim();
                String director = parts[2].trim();
                int year = Integer.parseInt(parts[3].trim());
                Valutazione_personale vp = Valutazione_personale.valueOf(parts[4].trim());
                Stato_visione sv = Stato_visione.valueOf(parts[5].trim());
                
                films.add(new Film.Builder()
                        .setGenere(id)
                        .setTitolo(title)
                        .setRegista(director)
                        .setAnno(year)
                        .setSv(sv)
                        .setVp(vp)
                        .build());
                //int numericId = Integer.parseInt(id.substring(1));
                //if (numericId >= idCounter) idCounter = numericId + 1;
            }
        } catch (IOException e) {
            System.out.println("Errore caricamento file: " + e.getMessage());
        }
    }
}
