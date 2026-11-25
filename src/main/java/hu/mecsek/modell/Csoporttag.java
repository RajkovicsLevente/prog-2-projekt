package hu.mecsek.modell;

public final class Csoporttag {
    private final String nev;
    private final Foglalkozas foglalkozas;
    private int eletero;
    private int moral = 55;
    private int serultNapok;

    public int moral() { return moral; }
    public int serultNapok() { return serultNapok; }
    public boolean csapatbanVan() { return eletbenVan() && moral > 0; }

    void moraltModosit(int valtozas) {
        if (csapatbanVan()) moral = Math.max(0, Math.min(100, moral + valtozas));
    }

    int estiMoralBuntetes() {
        serultNapok = eletero < 100 ? serultNapok + 1 : 0;
        return 2 * serultNapok;
    }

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
        if (csapatbanVan()) {
            eletero = Math.max(0, Math.min(100, eletero + valtozas));
            if (eletero == 100) serultNapok = 0;
        }
    }

    public boolean eletbenVan() {
        return eletero > 0;
    }
}
