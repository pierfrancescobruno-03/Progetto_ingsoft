package builder;

public class Film {
    private Valutazione_personale valutazione_personale;
    private String titolo;
    private String regista;
    private String genere;
    private int anno;
    private Stato_visione stato_visione;
    
    private Film() {}
    
    public Valutazione_personale getVp() { return valutazione_personale;}
    public String getTitolo() { return titolo;}
    public String getRegista() { return regista;}
    public String getGenere() { return genere;}
    public int getAnno() { return anno;}
    public Stato_visione getSv() {return stato_visione;}
    
    public static class Builder{
    	private Film film = new Film();
    	
    	public Builder setVp(Valutazione_personale vp) {film.valutazione_personale = vp; return this;}
    	public Builder setTitolo(String titolo) {film.titolo = titolo; return this;}
    	public Builder setRegista(String regista) {film.regista = regista; return this;}
    	public Builder setGenere(String genere) {film.genere = genere; return this;}
    	public Builder setAnno(int anno) {film.anno = anno; return this;}
    	public Builder setSv(Stato_visione sv) {film.stato_visione = sv; return this;}
    	
    	public Film build() {return film;}
    }
    
    @Override
    public String toString() {
    	return genere + ": "+ titolo +" (" + anno + ") prodotto da "+ regista + " Stato visione: "+ stato_visione + 
    			"valutazione personale: "+ valutazione_personale + " stelle";
    }
    
}
