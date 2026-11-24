package hu.mecsek.modell;

import java.util.ArrayList;
import java.util.List;

public final class JatekAllapot {
    public static final List<String> NEVSOR = List.of("Bálint", "Imre", "Feri", "Jóska");
    public static final int ALAP_ELELEM = 10;
    public static final int ALAP_GYOGYSZER = 2;
    public static final int ALAP_FELSZERELES = 2;
    private final List<Csoporttag> tagok;
    private int elelem = ALAP_ELELEM;
    private int gyogyszer = ALAP_GYOGYSZER;
    private int felszereles = ALAP_FELSZERELES;
    private int moral = 55;
    private int veszely = 10;

    public JatekAllapot(List<Foglalkozas> foglalkozasok) {
        if (foglalkozasok.size() != NEVSOR.size()) {
            throw new IllegalArgumentException("Mind a négy tagnak válassz foglalkozást.");
        }
        List<Csoporttag> ujTagok = new ArrayList<>();
        for (int i = 0; i < NEVSOR.size(); i++) {
            Foglalkozas szakma = foglalkozasok.get(i);
            ujTagok.add(new Csoporttag(NEVSOR.get(i), 80, szakma));
            keszletetNovel(szakma.eroforras(), szakma.bonusz());
        }
        tagok = List.copyOf(ujTagok);
    }

    public List<Csoporttag> tagok() { return tagok; }
    public int elelem() { return elelem; }
    public int gyogyszer() { return gyogyszer; }
    public int felszereles() { return felszereles; }
    public int moral() { return moral; }
    public int veszely() { return veszely; }

    public long eloTagokSzama() {
        return tagok.stream().filter(Csoporttag::eletbenVan).count();
    }

    public void keszletetNovel(Eroforras cel, int adag) {
        if (adag < 0) {
            throw new IllegalArgumentException("A mennyiség nem lehet negatív.");
        }
        switch (cel) {
            case ELELEM -> elelem += adag;
            case GYOGYSZER -> gyogyszer += adag;
            case FELSZERELES -> felszereles += adag;
        }
    }

    public boolean felszerelestFelhasznal() {
        if (felszereles == 0) {
            return false;
        }
        felszereles--;
        return true;
    }

    public void veszelytNovel(int novekedes) {
        if (novekedes < 0) {
            throw new IllegalArgumentException("A növekedés nem lehet negatív.");
        }
        veszely += Math.min(novekedes, 100 - veszely);
    }
}
