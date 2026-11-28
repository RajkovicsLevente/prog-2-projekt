package hu.mecsek.modell;

public enum Eroforras {
    ELELEM("élelem"), GYOGYSZER("gyógyszer"), FELSZERELES("felszerelés");

    private final String nev;

    Eroforras(String nev) {
        this.nev = nev;
    }

    public String nev() { return nev; }

    public String mennyiseg(int darab) {
        return darab + (this == FELSZERELES ? " egység " : " adag ") + nev;
    }
}
