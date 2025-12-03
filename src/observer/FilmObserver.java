package observer;
import builder.Film;

public interface FilmObserver {
   void onFilmAdded(Film film);
   void onFilmRemoved(Film film);
}
