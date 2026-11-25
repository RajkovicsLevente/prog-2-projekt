package hu.mecsek.modell;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.StringJoiner;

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

    public List<Csoporttag> kezelhetoTagok() {
        return tagok.stream().filter(t -> t.eletbenVan() && t.eletero() < 100)
                .sorted(Comparator.comparingInt(Csoporttag::eletero)).toList();
    }

    public String kezel(Csoporttag tag) {
        if (gyogyszer == 0) throw new NincsGyogyszerException();
        if (!kezelhetoTagok().contains(tag)) {
            throw new IllegalArgumentException("Csak élő, ellátásra szoruló csoporttag kezelhető.");
        }
        int elotte = tag.eletero();
        tag.eleterotModosit(25);
        gyogyszer--;
        return "%s életereje: %d → %d. Gyógyszer: %d → %d.".formatted(
                tag.nev(), elotte, tag.eletero(), gyogyszer + 1, gyogyszer);
    }

    public String laz(Csoporttag tag) {
        if (!tagok.contains(tag) || !tag.eletbenVan()) throw new IllegalArgumentException("Érvénytelen beteg.");
        int elotte = tag.eletero();
        tag.eleterotModosit(-10);
        return "%s életereje: %d → %d.".formatted(tag.nev(), elotte, tag.eletero());
    }

    public String moraltModosit(int mennyiseg) {
        int elotte = moral;
        moral = Math.max(0, Math.min(100, moral + mennyiseg));
        return "Morál: %d → %d.".formatted(elotte, moral);
    }

    public String elelmetLevon(int adag) {
        if (adag < 0) throw new IllegalArgumentException("A levonás nem lehet negatív.");
        int elotte = elelem;
        elelem -= Math.min(elelem, adag);
        return "Élelem: %d → %d adag.".formatted(elotte, elelem);
    }

    public String estiElszamolas() {
        int igeny = (int) eloTagokSzama();
        int hiany = Math.max(0, igeny - elelem);
        String vacsora = elelmetLevon(igeny);
        if (hiany > 0) {
            int veszteseg = 5 * hiany;
            StringJoiner eletero = new StringJoiner(", ");
            for (Csoporttag tag : tagok) {
                if (tag.eletbenVan()) {
                    int elotte = tag.eletero();
                    tag.eleterotModosit(-veszteseg);
                    eletero.add("%s %d → %d".formatted(tag.nev(), elotte, tag.eletero()));
                }
            }
            vacsora += " Hiány: %d adag.\nÉleterő: %s.".formatted(hiany, eletero);
        }
        return vacsora + " " + moraltModosit(-3);
    }

    public void veszelytNovel(int novekedes) {
        if (novekedes < 0) {
            throw new IllegalArgumentException("A növekedés nem lehet negatív.");
        }
        veszely += Math.min(novekedes, 100 - veszely);
    }
}
