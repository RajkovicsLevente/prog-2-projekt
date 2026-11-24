package hu.mecsek.modell;

public record Csoporttag(String nev, int eletero, Foglalkozas foglalkozas) {
    public Csoporttag {
        if (nev == null || nev.isBlank()) {
            throw new IllegalArgumentException("A csoporttagnak név kell.");
        }
        if (eletero < 0 || eletero > 100) {
            throw new IllegalArgumentException("Az életerő 0 és 100 közé eshet.");
        }
        if (foglalkozas == null) {
            throw new IllegalArgumentException("Válassz foglalkozást a csoporttagnak.");
        }
    }

    public boolean eletbenVan() {
        return eletero > 0;
    }
}
