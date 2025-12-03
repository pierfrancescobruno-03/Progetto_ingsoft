package application;
import builder.Stato_visione;
import builder.Film;
import builder.Valutazione_personale;
import factory.FilmFactory;
import observer.GUIObserver;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;

public class MainGUI {
    public static void createAndShowGUI() {
        JFrame frame = new JFrame("Videoteca Completa");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1000, 600);
        frame.setLayout(new BorderLayout());

        // Tabella
        String[] columns = {"Genere", "Titolo", "Regista", "Anno", "Stato", "Valutazione"};
        DefaultTableModel tableModel = new DefaultTableModel(columns, 0);
        //Nuove aggiunte mie
        GUIObserver tableModels = new GUIObserver(tableModel);
        tableModels.refreshTable();
        
        JTable table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);
        frame.add(scrollPane, BorderLayout.CENTER);

        // Observer per aggiornare tabella
        FilmFactory.addObserver(new GUIObserver(tableModel));

        // Pannello controllo
        JPanel panel = new JPanel(new GridLayout(6, 6, 6, 6));

        // Campi per aggiunta film
        JTextField idField = new JTextField();
        JTextField titleField = new JTextField();
        JTextField directorField = new JTextField();
        JTextField yearField = new JTextField();
        JComboBox<Stato_visione> statoBox = new JComboBox<>(Stato_visione.values());
        JComboBox<Valutazione_personale> valBox = new JComboBox<>(Valutazione_personale.values());

        JButton addButton = new JButton("Aggiungi");
        JButton removeButton = new JButton("Rimuovi selezionato");

        // Campi ricerca
        JTextField searchTitleField = new JTextField();
        JButton searchTitleButton = new JButton("Cerca per titolo");

        JTextField searchDirectorField = new JTextField();
        JButton searchDirectorButton = new JButton("Cerca per regista");

        // Campi filtro
        JTextField filterIdField = new JTextField();
        JButton filterIdButton = new JButton("Filtra per genere");

        //JTextField filterYearField = new JTextField();
        //JButton filterYearButton = new JButton("Filtra per anno");

        JComboBox<Stato_visione> filterStatoBox = new JComboBox<>(Stato_visione.values());
        JButton filterStatoButton = new JButton("Filtra per stato");

        JComboBox<Valutazione_personale> filterValBox = new JComboBox<>(Valutazione_personale.values());
        JButton filterValButton = new JButton("Filtra per valutazione");

        // Pulsanti ordinamento
        //nuovo comando tasto modifica:
        //JPanel buttonPanel = new JPanel();
        
        JButton sortTitleAscButton = new JButton("Ordina Titolo ↑");
        JButton sortTitleDescButton = new JButton("Ordina Titolo ↓");
        JButton sortYearAscButton = new JButton("Ordina Anno ↑");
        JButton sortYearDescButton = new JButton("Ordina Anno ↓");
        JButton sortValAscButton = new JButton("Ordina Valutazione ↑");
        JButton sortValDescButton = new JButton("Ordina Valutazione ↓");
        
        //nuovo comando tasto modifica
        JButton editButton = new JButton("Modifica film");
        panel.add(editButton);

        // Aggiunta componenti al pannello
        panel.add(new JLabel("Genere:")); panel.add(idField);
        panel.add(new JLabel("Titolo:")); panel.add(titleField);
        panel.add(new JLabel("Regista:")); panel.add(directorField);
        panel.add(new JLabel("Anno:")); panel.add(yearField);
        panel.add(new JLabel("Stato:")); panel.add(statoBox);
        panel.add(new JLabel("Valutazione:")); panel.add(valBox);
        panel.add(addButton); panel.add(removeButton);

        panel.add(new JLabel("Cerca titolo:")); panel.add(searchTitleField); panel.add(searchTitleButton);
        panel.add(new JLabel("Cerca regista:")); panel.add(searchDirectorField); panel.add(searchDirectorButton);

        panel.add(new JLabel("Filtro genere:")); panel.add(filterIdField); panel.add(filterIdButton);
        //panel.add(new JLabel("Filtro anno:")); panel.add(filterYearField); panel.add(filterYearButton);

        panel.add(new JLabel("Filtro stato:")); panel.add(filterStatoBox); panel.add(filterStatoButton);
        //panel.add(new JLabel("Filtro valutazione:")); panel.add(filterValBox); panel.add(filterValButton);
                    
        panel.add(sortTitleAscButton); panel.add(sortTitleDescButton);
        panel.add(sortYearAscButton); panel.add(sortYearDescButton);
        panel.add(sortValAscButton); panel.add(sortValDescButton);

        frame.add(panel, BorderLayout.SOUTH);

        // ----------- AZIONI PULSANTI -----------

        // Aggiunta film
        addButton.addActionListener((ActionEvent e) -> {
            	String id = idField.getText();
                String title = titleField.getText();
                String director = directorField.getText();
                if(id.isEmpty() || ! id.matches("[a-zA-ZàèìòùÁÉÍÓÚÄËÏÖÜÑçÇ ]+")) {
                	JOptionPane.showMessageDialog(frame, "Devi inserire un genere valido", "Errore", JOptionPane.ERROR_MESSAGE);
                	return;
                }
                if(title.isEmpty() || ! title.matches(".*[a-zA-ZàèìòùÁÉÍÓÚÄËÏÖÜÑçÇ].*")) {
                	JOptionPane.showMessageDialog(frame, "Devi inserire un titolo valido", "Errore", JOptionPane.ERROR_MESSAGE);
                	return;
                }
                if(director.isEmpty()|| ! director.matches("[a-zA-ZàèìòùÁÉÍÓÚÄËÏÖÜÑçÇ ]+")) {
                	JOptionPane.showMessageDialog(frame, "Devi inserire un regista valido", "Errore", JOptionPane.ERROR_MESSAGE);
                	return;
                }
                String lowerGenere = id.toLowerCase();
                String lowerTitolo = title.toLowerCase();
                for (Film f : FilmFactory.getAllFilms()) {          	
                	if (f.getGenere().toLowerCase().equals(lowerGenere) && f.getTitolo().toLowerCase().equals(lowerTitolo)) {
                		JOptionPane.showMessageDialog(frame, "Il film è già presente", "Errore", JOptionPane.ERROR_MESSAGE);
                		return;
                	}
                }
                
           try {
                int year = Integer.parseInt(yearField.getText());
                Stato_visione stato = (Stato_visione) statoBox.getSelectedItem();
                Valutazione_personale val = (Valutazione_personale) valBox.getSelectedItem();
                FilmFactory.createFilm(id,title, director, year, stato, val);
                idField.setText("");titleField.setText(""); directorField.setText(""); yearField.setText("");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(frame, "Anno non valido!");
            }
        });

        // Rimuovi selezionato
        removeButton.addActionListener((ActionEvent e) -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                String id = (String) tableModel.getValueAt(row, 0);
                String titolo = (String) tableModel.getValueAt(row, 1);
                List<Film> f = FilmFactory.filterById(id);
                for(Film f1 : f) {
                	if(f1.getTitolo().equals(titolo)) {
                		FilmFactory.removeFilm(f1);
                	}
                }
            }
        });

        // Ricerca titolo
        searchTitleButton.addActionListener((ActionEvent e) -> {
        	if (searchTitleField.getText().isEmpty() || ! searchTitleField.getText().matches(".*[a-zA-ZàèìòùÁÉÍÓÚÄËÏÖÜÑçÇ].*")) {
        		JOptionPane.showMessageDialog(frame, "Titolo non valido!", "errore", JOptionPane.ERROR_MESSAGE);
        		return;
        	}
            tableModel.setRowCount(0);
            for (var f : FilmFactory.searchByTitle(searchTitleField.getText())) {
                tableModel.addRow(new Object[]{f.getGenere(), f.getTitolo(), f.getRegista(),
                        f.getAnno(), f.getSv(), f.getVp()});
            }
        });

        // Ricerca regista
        searchDirectorButton.addActionListener((ActionEvent e) -> {
        	if(searchDirectorField.getText().isEmpty() || ! searchDirectorField.getText().matches("[a-zA-ZàèìòùÁÉÍÓÚÄËÏÖÜÑçÇ ]+")) {
        		JOptionPane.showMessageDialog(frame, "Regista non valido!", "errore", JOptionPane.ERROR_MESSAGE);
        	}
            tableModel.setRowCount(0);
            for (var f : FilmFactory.searchByDirector(searchDirectorField.getText())) {
                tableModel.addRow(new Object[]{f.getGenere(), f.getTitolo(), f.getRegista(),
                        f.getAnno(), f.getSv(), f.getVp()});
            }
        });

        // Filtra per ID
        filterIdButton.addActionListener((ActionEvent e) -> {
        	if(filterIdField.getText().isEmpty() || ! filterIdField.getText().matches("[a-zA-ZàèìòùÁÉÍÓÚÄËÏÖÜÑçÇ ]+")) {
        		JOptionPane.showMessageDialog(frame, "Genere non valido!", "errore", JOptionPane.ERROR_MESSAGE);
        	}
            tableModel.setRowCount(0);
            for (var f : FilmFactory.filterById(filterIdField.getText())) {
                tableModel.addRow(new Object[]{f.getGenere(), f.getTitolo(), f.getRegista(),
                        f.getAnno(), f.getSv(), f.getVp()});
            } 
        });

        // Filtra per stato
        filterStatoButton.addActionListener((ActionEvent e) -> {
            tableModel.setRowCount(0);
            Stato_visione stato = (Stato_visione) filterStatoBox.getSelectedItem();
            for (var f : FilmFactory.filterByStato(stato)) {
                tableModel.addRow(new Object[]{f.getGenere(), f.getTitolo(), f.getRegista(),
                        f.getAnno(), f.getSv(), f.getVp()});
            }
        });
        
        // Filtra per valutazione
        filterValButton.addActionListener((ActionEvent e) -> {
            tableModel.setRowCount(0);
            Valutazione_personale vp = (Valutazione_personale) filterValBox.getSelectedItem();
            for (var f : FilmFactory.filterByValutazione(vp)) {
                tableModel.addRow(new Object[]{f.getGenere(), f.getTitolo(), f.getRegista(),
                        f.getAnno(), f.getSv(), f.getVp()});
            }
        });
 
        // Ordinamento Titolo
        sortTitleAscButton.addActionListener((ActionEvent e) -> {
            tableModel.setRowCount(0);
            for (var f : FilmFactory.sortByTitle(true))
                tableModel.addRow(new Object[]{f.getGenere(), f.getTitolo(), f.getRegista(),
                        f.getAnno(), f.getSv(), f.getVp()});
        });
        sortTitleDescButton.addActionListener((ActionEvent e) -> {
            tableModel.setRowCount(0);
            for (var f : FilmFactory.sortByTitle(false))
                tableModel.addRow(new Object[]{f.getGenere(), f.getTitolo(), f.getRegista(),
                        f.getAnno(), f.getSv(), f.getVp()});
        });

        // Ordinamento Anno
        sortYearAscButton.addActionListener((ActionEvent e) -> {
            tableModel.setRowCount(0);
            for (var f : FilmFactory.sortByYear(true))
                tableModel.addRow(new Object[]{f.getGenere(), f.getTitolo(), f.getRegista(),
                        f.getAnno(), f.getSv(), f.getVp()});
        });
        sortYearDescButton.addActionListener((ActionEvent e) -> {
            tableModel.setRowCount(0);
            for (var f : FilmFactory.sortByYear(false))
                tableModel.addRow(new Object[]{f.getGenere(), f.getTitolo(), f.getRegista(),
                        f.getAnno(), f.getSv(), f.getVp()});
        });

        // Ordinamento Valutazione
        sortValAscButton.addActionListener((ActionEvent e) -> {
            tableModel.setRowCount(0);
            for (var f : FilmFactory.sortByValutazione(true))
                tableModel.addRow(new Object[]{f.getGenere(), f.getTitolo(), f.getRegista(),
                        f.getAnno(), f.getSv(), f.getVp()});
        });
        sortValDescButton.addActionListener((ActionEvent e) -> {
            tableModel.setRowCount(0);
            for (var f : FilmFactory.sortByValutazione(false))
                tableModel.addRow(new Object[]{f.getGenere(), f.getTitolo(), f.getRegista(),
                        f.getAnno(), f.getSv(), f.getVp()});
        });
        
        //Bottone modifica
        editButton.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(frame, "Seleziona un film dalla tabella");
                return;
            }

            // Prendo i dati dalla tabella
            String oldId = tableModel.getValueAt(row, 0).toString();
            String oldTitolo = tableModel.getValueAt(row, 1).toString();
            String oldRegista = tableModel.getValueAt(row, 2).toString();
            String oldAnno = tableModel.getValueAt(row, 3).toString();
            Valutazione_personale oldVp = Valutazione_personale.valueOf(
                    tableModel.getValueAt(row, 5).toString()
            );
            Stato_visione oldSv = Stato_visione.valueOf(
                    tableModel.getValueAt(row, 4).toString()
            );
            //nuove modifiche ultime
           /* List<Film> f = FilmFactory.filterById(oldId);
            for(Film f1 : f) {
            	if(f1.getTitolo().equals(oldTitolo)) {
            		FilmFactory.removeFilm(f1);
            	}
            } */
            // Campi editabili
            JTextField idFieldEdit = new JTextField(oldId);
            JTextField titoloFieldEdit = new JTextField(oldTitolo);
            JTextField registaFieldEdit = new JTextField(oldRegista);
            JTextField annoFieldEdit = new JTextField(oldAnno);
            JComboBox<Valutazione_personale> vpBoxEdit = new JComboBox<>(Valutazione_personale.values());
            vpBoxEdit.setSelectedItem(oldVp);
            JComboBox<Stato_visione> svBoxEdit = new JComboBox<>(Stato_visione.values());
            svBoxEdit.setSelectedItem(oldSv);

            // Mostra popup
            JPanel panel2 = new JPanel(new GridLayout(6, 2));
            panel2.add(new JLabel("ID:"));
            panel2.add(idFieldEdit);
            panel2.add(new JLabel("Titolo:"));
            panel2.add(titoloFieldEdit);
            panel2.add(new JLabel("Regista:"));
            panel2.add(registaFieldEdit);
            panel2.add(new JLabel("Anno:"));
            panel2.add(annoFieldEdit);
            panel2.add(new JLabel("Valutazione:"));
            panel2.add(vpBoxEdit);
            panel2.add(new JLabel("Stato visione:"));
            panel2.add(svBoxEdit);

            int result = JOptionPane.showConfirmDialog(
                    frame, panel2, "Modifica Film", JOptionPane.OK_CANCEL_OPTION
            );

            if (result == JOptionPane.OK_OPTION) {

                // Validazione minima
                if (idFieldEdit.getText().isBlank() || titoloFieldEdit.getText().isBlank() || registaFieldEdit.getText().isBlank() ||
                   ! idFieldEdit.getText().matches("[a-zA-ZàèìòùÁÉÍÓÚÄËÏÖÜÑçÇ ]+") || ! titoloFieldEdit.getText().matches(".*[a-zA-ZàèìòùÁÉÍÓÚÄËÏÖÜÑçÇ].*") ||
                   ! registaFieldEdit.getText().matches("[a-zA-ZàèìòùÁÉÍÓÚÄËÏÖÜÑçÇ ]+")) {
                    JOptionPane.showMessageDialog(frame,
                            "Genere e/o Titolo e/o Regista non possono essere vuoti o non validi!",
                            "Errore", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                

                try {
                    int annoNew = Integer.parseInt(annoFieldEdit.getText());
                    //nuove
                    List<Film> f = FilmFactory.filterById(oldId);
                    for(Film f1 : f) {
                    	if(f1.getTitolo().equals(oldTitolo)) {
                    		FilmFactory.removeFilm(f1);
                    	}	
                    }
                    //Controllo che serve ad annullare modifica se essa corrisponde ad un film già inserito
                    String lowerId = idFieldEdit.getText().toLowerCase();
                    String lowerTitolo = titoloFieldEdit.getText().toLowerCase();
                    for (Film fs : FilmFactory.getAllFilms()) {
                    	if(fs.getGenere().toLowerCase().equals(lowerId) && fs.getTitolo().toLowerCase().equals(lowerTitolo)) {
                    		JOptionPane.showMessageDialog(frame, "Modifica non valida, poichè il film è già esistente", "Errore",
                    				JOptionPane.ERROR_MESSAGE);
                        FilmFactory.createFilm(oldId, oldTitolo,oldRegista, Integer.parseInt(oldAnno), oldSv, oldVp);
                    		return;
                    	}
                    }

               
                    FilmFactory.createFilm(idFieldEdit.getText(),titoloFieldEdit.getText(),registaFieldEdit.getText(),annoNew, 
                    		(Stato_visione) svBoxEdit.getSelectedItem(), (Valutazione_personale) vpBoxEdit.getSelectedItem());

                    // Sostituisco nella factory
                    //FilmFactory.removeFilm(vecchio_film);
                   
                    //FilmFactory.modifyFilm(vecchio_film, nuovoFilm);

                    // Aggiorno tabella
                    tableModels.refreshTable();

                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(frame,
                            "Anno non valido!",
                            "Errore", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        
        //Mostra tutti
        /*showAllButton.addActionListener(e -> refreshTable(FilmFactory.getAllFilms(), tableModel));
        buttonPanel.add(sortTitleAscButton);
        buttonPanel.add(sortYearAscButton);
        buttonPanel.add(sortYearDescButton);
        buttonPanel.add(sortValAscButton);
        buttonPanel.add(sortValDescButton);
        buttonPanel.add(showAllButton);*/
        
        //add(buttonPanel, BorderLayout.SOUTH);
        

        frame.setVisible(true);
    } 
    
    /*private static void refreshTable (List<Film> films, DefaultTableModel tb) {
        tb.setRowCount(0);
        for (Film f : films) {
            tb.addRow(new Object[]{
                    f.getGenere(), f.getTitolo(), f.getRegista(), f.getAnno(),
                    f.getSv(), f.getVp()
            });
        }
    }*/

    
    
        public static void main(String[] args) {
            javax.swing.SwingUtilities.invokeLater(() -> {
                MainGUI.createAndShowGUI();
            });
        }
    
}