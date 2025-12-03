package observer;
import builder.Film;
public class ConsoleObserver implements FilmObserver{
   public void onFilmAdded(Film film) {
	   System.out.println("[Observer] Film aggiunto: " + film);
   }
   public void onFilmRemoved(Film film) {
	   System.out.println("[Observer] Film rimosso: " + film);
   }
}
