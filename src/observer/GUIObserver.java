package observer;

import builder.Film;
import javax.swing.table.DefaultTableModel;

public class GUIObserver implements FilmObserver {
    private DefaultTableModel tableModel;

    public GUIObserver(DefaultTableModel model) {
        this.tableModel = model;
    }

    public void refreshTable() {
        tableModel.setRowCount(0); // svuota
        for (Film f : factory.FilmFactory.getAllFilms()) {
            tableModel.addRow(new Object[]{f.getGenere(), f.getTitolo(), f.getRegista(),
                    f.getAnno(), f.getSv(), f.getVp()});
        }
    }

    @Override
    public void onFilmAdded(Film film) { refreshTable(); }

    @Override
    public void onFilmRemoved(Film film) { refreshTable(); }
}
