package hu.mecsek.modell;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.StringJoiner;
import java.util.random.RandomGenerator;

public final class JatekAllapot {
    public static final List<String> NEVSOR = List.of("Ferenc", "József", "Sándor", "Ottó");
    public static final int ALAP_ELELEM = 10;
    public static final int ALAP_GYOGYSZER = 2;
    public static final int ALAP_FELSZERELES = 2;
    public static final int PECSI_SERULES = 20;
    private static final int NAPI_NOVEKEDES_EZRELEK = 45;
    private static final int KIESO_TARS_EZRELEKE = 100;
    private final List<Csoporttag> tagok;
    private int elelem = ALAP_ELELEM;
    private int gyogyszer = ALAP_GYOGYSZER;
    private int felszereles = ALAP_FELSZERELES;
    public static final int DUPLA_ADAG_BONUSZ = 18;
    public static final int ARULAS_VESZELYE = 25;
    private int veszely = 10;
    private int pecsiSerulesEzrelek = 200;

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
    public int atlagMoral() {
        return (int) tagok.stream().filter(Csoporttag::csapatbanVan).mapToInt(Csoporttag::moral).average().orElse(0);
    }
    public int veszely() { return veszely; }

    public String pecsiSerulesEsely() {
        return String.format(Locale.forLanguageTag("hu-HU"), "%.1f%%", pecsiSerulesEzrelek / 10.0);
    }

    public void pecsiSerulesEselytNovel() {
        pecsiSerulesEzrelek = Math.min(1000, pecsiSerulesEzrelek + NAPI_NOVEKEDES_EZRELEK);
    }

    public String pecsiSerulesek(RandomGenerator veletlen) {
        int indulasiEsely = pecsiSerulesEzrelek;
        StringJoiner serultek = new StringJoiner("\n");
        for (Csoporttag tag : tagok) {
            if (tag.csapatbanVan() && veletlen.nextInt(1000) < indulasiEsely) {
                int elotte = tag.eletero();
                eleterotLevon(tag, PECSI_SERULES);
                serultek.add("%s megsérült. Életerő: %d → %d.".formatted(tag.nev(), elotte, tag.eletero()));
            }
        }
        return serultek.length() == 0 ? "Mindenki sérülés nélkül tért vissza." : serultek.toString();
    }

    private void tarsKiesett() {
        pecsiSerulesEzrelek = Math.max(0, pecsiSerulesEzrelek - KIESO_TARS_EZRELEKE);
    }

    private void eleterotLevon(Csoporttag tag, int pont) {
        tag.eleterotModosit(-pont);
        if (!tag.eletbenVan()) tarsKiesett();
    }

    public long csapatLetszama() {
        return tagok.stream().filter(Csoporttag::csapatbanVan).count();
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
        return tagok.stream().filter(t -> t.csapatbanVan() && t.eletero() < 100)
                .sorted(Comparator.comparingInt(Csoporttag::eletero)).toList();
    }

    public void csapatotMeggyogyit() {
        for (Csoporttag tag : kezelhetoTagok()) {
            tag.eleterotModosit(100 - tag.eletero());
        }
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
        if (!tagok.contains(tag) || !tag.csapatbanVan()) throw new IllegalArgumentException("Érvénytelen beteg.");
        int elotte = tag.eletero();
        eleterotLevon(tag, 10);
        return "%s életereje: %d → %d.".formatted(tag.nev(), elotte, tag.eletero());
    }

    public String moraltModosit(int mennyiseg) {
        StringJoiner hatas = new StringJoiner("\n");
        for (Csoporttag tag : tagok) {
            if (tag.csapatbanVan()) hatas.add(egyeniMoral(tag, mennyiseg));
        }
        return hatas.toString();
    }

    private String egyeniMoral(Csoporttag tag, int valtozas) {
        int elotte = tag.moral();
        tag.moraltModosit(valtozas);
        String sor = "%s morálja: %d → %d.".formatted(tag.nev(), elotte, tag.moral());
        if (!tag.csapatbanVan()) {
            tarsKiesett();
            sor += " Elhagyta a csapatot és feladta a társait a szovjet katonáknak. "
                    + veszelytModosit(ARULAS_VESZELYE);
        }
        return sor;
    }

    public String elelmetLevon(int adag) {
        if (adag < 0) throw new IllegalArgumentException("A levonás nem lehet negatív.");
        int elotte = elelem;
        elelem -= Math.min(elelem, adag);
        return "Élelem: %d → %d adag.".formatted(elotte, elelem);
    }

    public int kioszthatoPotadag() {
        return Math.max(0, elelem - (int) csapatLetszama());
    }

    public String estiElszamolas(Set<Csoporttag> duplaAdag) {
        if (duplaAdag.size() > kioszthatoPotadag()
                || !duplaAdag.stream().allMatch(t -> tagok.contains(t) && t.csapatbanVan())) {
            throw new IllegalArgumentException("A megjelölt pótadagokat nem lehet kiosztani.");
        }
        int igeny = (int) csapatLetszama();
        int hiany = Math.max(0, igeny - elelem);
        String vacsora = elelmetLevon(igeny + duplaAdag.size());
        if (hiany > 0) {
            int veszteseg = 5 * hiany;
            StringJoiner eletero = new StringJoiner(", ");
            for (Csoporttag tag : tagok) {
                if (tag.csapatbanVan()) {
                    int elotte = tag.eletero();
                    eleterotLevon(tag, veszteseg);
                    eletero.add("%s %d → %d".formatted(tag.nev(), elotte, tag.eletero()));
                }
            }
            vacsora += " Hiány: %d adag.\nÉleterő: %s.".formatted(hiany, eletero);
        }
        StringJoiner beszamolo = new StringJoiner("\n");
        beszamolo.add(vacsora);
        for (Csoporttag tag : tagok) {
            if (!tag.csapatbanVan()) continue;
            int bonusz = duplaAdag.contains(tag) ? DUPLA_ADAG_BONUSZ : 0;
            int buntetes = tag.estiMoralBuntetes();
            StringJoiner okok = new StringJoiner(", ", " (", ")").setEmptyValue("");
            if (bonusz > 0) okok.add("pótadag +" + bonusz);
            if (buntetes > 0) okok.add("sérülés −" + buntetes);
            beszamolo.add(egyeniMoral(tag, bonusz - buntetes) + okok);
        }
        return beszamolo.toString();
    }

    public String veszelytModosit(int valtozas) {
        int elotte = veszely;
        veszely = Math.max(0, Math.min(100, veszely + valtozas));
        return veszelyValtozasLeirasa(elotte, veszely);
    }

    public static String veszelyValtozasLeirasa(int elotte, int utana) {
        if (elotte == utana) return "A veszély változatlan (%d/100).".formatted(utana);
        return "A veszély %d ponttal %s (%d → %d/100).".formatted(
                Math.abs(utana - elotte), utana > elotte ? "nő" : "csökken", elotte, utana);
    }
}
