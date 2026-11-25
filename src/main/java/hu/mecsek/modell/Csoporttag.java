package hu.mecsek.modell;

public final class Csoporttag {
    private final String nev;
    private final Foglalkozas foglalkozas;
    private int eletero;

    public Csoporttag(String nev, int eletero, Foglalkozas foglalkozas) {
        if (nev == null || nev.isBlank()) {
            throw new IllegalArgumentException("A csoporttagnak név kell.");
        }
        if (eletero < 0 || eletero > 100) {
            throw new IllegalArgumentException("Az életerő 0 és 100 közé eshet.");
        }
        if (foglalkozas == null) {
            throw new IllegalArgumentException("Válassz foglalkozást a csoporttagnak.");
        }
        this.nev = nev;
        this.eletero = eletero;
        this.foglalkozas = foglalkozas;
    }

    public String nev() { return nev; }
    public int eletero() { return eletero; }
    public Foglalkozas foglalkozas() { return foglalkozas; }

    void eleterotModosit(int valtozas) {
        if (eletbenVan()) {
            eletero = Math.max(0, Math.min(100, eletero + valtozas));
        }
    }

    public boolean eletbenVan() {
        return eletero > 0;
    }
}
