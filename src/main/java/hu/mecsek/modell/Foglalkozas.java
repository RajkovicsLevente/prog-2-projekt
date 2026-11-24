package hu.mecsek.modell;

public enum Foglalkozas {
    PEK("Pék", Eroforras.ELELEM, 3),
    APOLO("Ápoló", Eroforras.GYOGYSZER, 1),
    SZERELO("Szerelő", Eroforras.FELSZERELES, 1);

    private final String nev;
    private final Eroforras eroforras;
    private final int bonusz;

    Foglalkozas(String nev, Eroforras eroforras, int bonusz) {
        this.nev = nev;
        this.eroforras = eroforras;
        this.bonusz = bonusz;
    }

    public String nev() { return nev; }
    public Eroforras eroforras() { return eroforras; }
    public int bonusz() { return bonusz; }
}
