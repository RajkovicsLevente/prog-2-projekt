package hu.mecsek.jatek;

public enum Napszak {
    REGGEL("Reggel"), DELUTAN("Délután"), ESTE("Este"), VACSORA("Vacsora");

    private final String nev;

    Napszak(String nev) { this.nev = nev; }
    public String nev() { return nev; }
}
