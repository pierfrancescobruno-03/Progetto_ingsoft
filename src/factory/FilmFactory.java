package factory;

import builder.Film;
import builder.Stato_visione;
import builder.Valutazione_personale;
import observer.FilmObserver;
import singleton.DatabaseConnection;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class FilmFactory {
    private static List<FilmObserver> observers = new ArrayList<>();
    private static DatabaseConnection db = DatabaseConnection.getInstance();

    public static void addObserver(FilmObserver obs) { observers.add(obs); }

    public static Film createFilm(String id, String title, String director, int year,
                                  Stato_visione stato, Valutazione_personale valutazione) {
        Film film = new Film.Builder()
                .setGenere(id)
                .setTitolo(title)
                .setRegista(director)
                .setAnno(year)
                .setSv(stato)
                .setVp(valutazione)
                .build();
        db.getFilms().add(film);
        db.saveToFile();
        notifyAdded(film);
        return film;
    }

    public static void removeFilm(Film film) {
        db.getFilms().remove(film);
        db.saveToFile();
        notifyRemoved(film);
    }
    
    public static void modifyFilm(Film f1, Film f2) {
    	Film nuovo_film = new Film.Builder()
    			.setGenere(f2.getGenere())
    			.setTitolo(f2.getTitolo())
    			.setRegista(f2.getRegista())
    			.setAnno(f2.getAnno())
    			.setSv(f2.getSv())
    			.setVp(f2.getVp())
    			.build();
    	db.getFilms().remove(f1);
    	db.saveToFile();
    	notifyRemoved(f1);
    	db.getFilms().add(nuovo_film);
    	db.saveToFile();
    	notifyAdded(f2);
    }

    public static List<Film> getAllFilms() {
        return new ArrayList<>(db.getFilms());
    }
    
    private static void notifyAdded(Film film) {
        for (FilmObserver o : observers) o.onFilmAdded(film);
    }

    private static void notifyRemoved(Film film) {
        for (FilmObserver o : observers) o.onFilmRemoved(film);
    }
    
    public static List<Film> searchByTitle(String titlePart) {
        String lower = titlePart.toLowerCase();
        List<Film> result = new ArrayList<>();
        for (Film f : db.getFilms())
            if (f.getTitolo().toLowerCase().contains(lower)) result.add(f);
        return result;
    }
    
    public static List<Film> searchByDirector(String director) {
        String lower = director.toLowerCase();
        List<Film> result = new ArrayList<>();
        for (Film f : db.getFilms()) {
            if (f.getRegista().toLowerCase().contains(lower)) {
                result.add(f);
            }
        }
        return result;
    }
    
    public static List<Film> filterByStato(Stato_visione stato) {
        List<Film> result = new ArrayList<>();
        for (Film f : db.getFilms())
            if (f.getSv() == stato) result.add(f);
        return result;
    }
    
    public static List<Film> filterByValutazione(Valutazione_personale vp){
    	List<Film> result = new ArrayList<>();
    	for(Film f : db.getFilms())
    		if(f.getVp() == vp) result.add(f);
    	return result;
    }
    
    public static List<Film> filterById(String genere) {
    	String lower = genere.toLowerCase();
    	List<Film> result = new ArrayList<>();
        for (Film f : db.getFilms()) {
            if (f.getGenere().toLowerCase().contains(lower)) result.add(f);
        }
        return result;
    }
    public static List<Film> sortByTitle(boolean ascending) {
        List<Film> copy = new ArrayList<>(db.getFilms());
        copy.sort(Comparator.comparing(Film::getTitolo));
        if (!ascending) copy.sort(Comparator.comparing(Film::getTitolo).reversed());
        return copy;
    }

    public static List<Film> sortByYear(boolean ascending) {
        List<Film> copy = new ArrayList<>(db.getFilms());
        copy.sort(Comparator.comparingInt(Film::getAnno));
        if (!ascending) copy.sort(Comparator.comparingInt(Film::getAnno).reversed());
        return copy;
    }
    
    public static List<Film> sortByValutazione(boolean ascending) {
        List<Film> copy = new ArrayList<>(db.getFilms());
        copy.sort(Comparator.comparing(Film::getVp));
        if (!ascending) {
            copy.sort(Comparator.comparing(Film::getVp).reversed());
        }
        return copy;
    }
    //NUOVOO
    public static void setTestDatabase(DatabaseConnection testDb) {
    	db = testDb;
    }
}
