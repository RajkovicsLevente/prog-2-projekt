package hu.mecsek.felulet;

import hu.mecsek.jatek.BeszerzesiStrategia;
import hu.mecsek.jatek.HelyiBeszerzes;
import hu.mecsek.jatek.JatekVezerlo;
import hu.mecsek.jatek.PecsiBeszerzout;
import hu.mecsek.jatek.Napszak;
import hu.mecsek.modell.Csoporttag;
import hu.mecsek.modell.Eredmeny;
import hu.mecsek.modell.NincsGyogyszerException;
import hu.mecsek.tarolas.RanglistaTarolo;
import hu.mecsek.modell.Eroforras;
import hu.mecsek.modell.Foglalkozas;
import hu.mecsek.modell.JatekAllapot;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Path;
import java.util.stream.Collectors;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.Random;
import java.util.HashSet;
import java.util.Set;

public final class KonzolMenu {
    private static final String VONAL = "-".repeat(60);
    private static final String FOCIM = """
                              MECSEKI LÁTHATATLANOK
                               Mecsek, 1956 novembere

                                  ___
                             ____/___\\____
                            /             |==================]
                     ______/______________\\____
                   _/__________________________\\___
                  /________________________________\\
                  \\ (O)  (O)  (O)  (O)  (O)  (O)  /
                   '------------------------------'
            """;

    private final Scanner bemenet;
    private final PrintStream kimenet;

    private final RanglistaTarolo tarolo;
    private final Random veletlen;

    public KonzolMenu(Scanner bemenet, PrintStream kimenet) {
        this(bemenet, kimenet, new RanglistaTarolo(Path.of("data", "ranglista.tsv")));
    }

    public KonzolMenu(Scanner bemenet, PrintStream kimenet, RanglistaTarolo tarolo) {
        this(bemenet, kimenet, tarolo, new Random());
    }

    KonzolMenu(Scanner bemenet, PrintStream kimenet, RanglistaTarolo tarolo, Random veletlen) {
        this.veletlen = veletlen;
        this.tarolo = tarolo;
        this.bemenet = bemenet;
        this.kimenet = kimenet;
    }

    public void indit() {
        kimenet.print(FOCIM);
        while (true) {
            szakasz("Főmenü");
            kimenet.print("""
                      [1] Új játék
                      [2] Ranglista
                      [3] Játékszabályok
                      [0] Kilépés""".indent(2));
            switch (valasztas(0, 3)) {
                case 1 -> ujJatek();
                case 2 -> ranglistatMutat();
                case 3 -> szabalyokatMutat();
                default -> { return; }
            }
        }
    }

    private void szakasz(String cim) {
        kimenet.printf("%n%s%n  %s%n%n", VONAL, cim);
    }

    private void szabalyokatMutat() {
        szakasz("Játékszabályok");
        kimenet.print("""
                  Cél       A tizedik este még legyen életben valaki,
                            és a veszély maradjon 100 alatt.

                  Egy nap   Reggel, délután és este egyet dönthetsz.
                            Vacsorára fejenként egy adag étel kell.

                  Indulás   Minden társ szakmája egyszer növeli a kezdőkészletet.
                            Többen is választhatják ugyanazt a szakmát.

                  Ellátás   Te választod ki, hogy élelem, gyógyszer vagy
                            felszerelés kell. A helyi út biztonságos.
                            Pécsről több érkezik, de nő a veszély.
                            Pécsen az első napon fejenként 20% a sérülés esélye.
                            A második naptól minden reggel 4,5 százalékponttal nő.
                            Minden elvesztett társ után 10 százalékponttal csökken.
                            Egy sérülés 20 életerőbe kerül.
                            A gyógyszer egy társon segít, a pihenés
                            az egész csoport morálját javítja.

                  Vacsora   Fejenként egy adag kell. Egy második adag +18 morált ad.
                            Hiányzó adagonként minden tag 5 életerőt veszít.
                            100 alatti életerővel minden egymást követő este
                            2-vel nő a morállevonás. Teljes gyógyuláskor újraindul
                            a számláló. Nulla morálnál a társ távozik (+25 veszély).

                  Veszély   Reggelente −3. A rádió −4, −8, −12 vagy −16 pontot ad.
                            A városi úton az erőforrás kiválasztása előtt látod
                            a kockázatokat és a pletyka esélyét.""".indent(2));
    }

    private void ujJatek() {
        szakasz("Új játék");
        kimenet.print("""
                  Elolvasod a bevezetőt?
                  [1] Elolvasom
                  [2] Tovább a foglalkozásokhoz""".indent(2));
        int bevezeto = valasztas(1, 2);
        if (bevezeto == -1) {
            return;
        }
        if (bevezeto == 1) {
            szakasz("A kockás füzet");
            kimenet.print("""
                      1956 novembere, Mecsek. Az asztalon négy bádogbögre áll,
                      mellettük egy kockás füzet. Bálint a ceruzája hegyével
                      négyfelé oszt egy veknit.

                      „Ma még könnyű számolni” – mondja. Holnap is enni kell.

                      [Enter] Tovább a foglalkozásokhoz""".indent(2));
            if (!bemenet.hasNextLine()) {
                return;
            }
            bemenet.nextLine();
        }
        List<Foglalkozas> foglalkozasok = foglalkozasokatValaszt();
        if (foglalkozasok.size() != JatekAllapot.NEVSOR.size()) {
            return;
        }
        JatekVezerlo jatek = new JatekVezerlo(foglalkozasok, veletlen);
        while (!jatek.vege()) {
            String cim = jatek.nap() + ". nap – " + jatek.napszak().nev();
            if (jatek.napszak() == Napszak.REGGEL) {
                szakasz(cim + " – " + jatek.jelenet().cim());
                beszamolotMutat(jatek.jelenet().szoveg());
                if (!jatek.reggeliHatas().isEmpty()) beszamolotMutat(jatek.reggeliHatas());
                nevsor(jatek.allapot());
            } else {
                szakasz(cim);
            }
            keszletetMutat(jatek.allapot());
            List<Csoporttag> elok = jatek.allapot().tagok().stream().filter(Csoporttag::eletbenVan).toList();
            String valasz = jatek.napszak() == Napszak.VACSORA ? vacsoratValaszt(jatek) : akciotValaszt(jatek);
            if (valasz == null) return;
            beszamolotMutat(valasz);
            for (Csoporttag tag : elok) {
                if (!tag.eletbenVan()) kimenet.println("  " + tag.nev() + " kiesett a csoportból.");
            }
        }
        befejezes(jatek);
    }

    private void nevsor(JatekAllapot allapot) {
        kimenet.printf("%n  %-10s %-12s %-14s %-7s %s%n", "Név", "Foglalkozás", "Életerő", "Morál", "Sérült napok");
        for (Csoporttag tag : allapot.tagok()) {
            String allapota = !tag.eletbenVan() ? "meghalt" : tag.csapatbanVan() ? tag.eletero() + "/100" : "távozott";
            kimenet.printf("  %-10s %-12s %-14s %-7d %d%n", tag.nev(), tag.foglalkozas().nev(), allapota, tag.moral(), tag.serultNapok());
        }
        kimenet.println();
    }

    private void beszamolotMutat(String szoveg) {
        for (String sor : szoveg.split("\n")) {
            while (sor.length() > 64) {
                int szokoz = sor.lastIndexOf(' ', 64);
                if (szokoz < 1) break;
                kimenet.println("  " + sor.substring(0, szokoz));
                sor = sor.substring(szokoz + 1);
            }
            kimenet.println("  " + sor);
        }
    }

    private List<Foglalkozas> foglalkozasokatValaszt() {
        szakasz("Mi volt a foglalkozásotok?");
        kimenet.printf("  Alapkészlet: %d élelem, %d gyógyszer, %d felszerelés.%n",
                JatekAllapot.ALAP_ELELEM, JatekAllapot.ALAP_GYOGYSZER, JatekAllapot.ALAP_FELSZERELES);
        kimenet.println("  A kezdőbónuszok összeadódnak. Egy szakmát többször is választhatsz.");
        Foglalkozas[] szakmak = Foglalkozas.values();
        for (int i = 0; i < szakmak.length; i++) {
            Foglalkozas szakma = szakmak[i];
            kimenet.printf("  [%d] %-8s +%d %s%n", i + 1, szakma.nev(), szakma.bonusz(), szakma.eroforras().nev());
        }
        List<Foglalkozas> valasztott = new ArrayList<>();
        for (String nev : JatekAllapot.NEVSOR) {
            kimenet.printf("%n  %s foglalkozása?%n", nev);
            int szam = valasztas(1, szakmak.length);
            if (szam == -1) {
                break;
            }
            Foglalkozas szakma = szakmak[szam - 1];
            valasztott.add(szakma);
            kimenet.printf("  %s – %s (+%d %s)%n", nev, szakma.nev(), szakma.bonusz(), szakma.eroforras().nev());
        }
        return valasztott;
    }

    private String akciotValaszt(JatekVezerlo jatek) {
        while (true) {
            kimenet.println("""
                      [1] Pihenés (+%d morál)     [2] Helyi beszerzés
                      [3] Pécsi beszerzőút       [4] Társ ellátása
                      [5] Rádiós információszerzés (−4, −8, −12 vagy −16 veszély)
                      [0] Menet félbehagyása""".formatted(JatekVezerlo.PIHENES_MORAL));
            int valasz = valasztas(0, 5);
            switch (valasz) {
                case -1 -> { return null; }
                case 0 -> {
                    kimenet.println("  Félbehagyod a menetet? [1] Igen, kilépek  [2] Folytatom");
                    if (valasztas(1, 2) != 2) return null;
                }
                case 1 -> { return jatek.pihen(); }
                case 5 -> { return jatek.radiozik(); }
                case 2, 3 -> {
                    BeszerzesiStrategia ut = valasz == 2 ? new HelyiBeszerzes() : new PecsiBeszerzout();
                    Eroforras[] celok = Eroforras.values();
                    szakasz("Mire van szüksége a csoportnak?");
                    for (int i = 0; i < celok.length; i++) {
                        ajanlatotMutat(i + 1, celok[i].nev() + " – " + ut.ajanlat(jatek.allapot(), celok[i]));
                    }
                    kimenet.println("  [0] Vissza az akciókhoz");
                    int cel = valasztas(0, celok.length);
                    if (cel == -1) return null;
                    if (cel > 0) return jatek.beszerzes(ut, celok[cel - 1]);
                }
                case 4 -> {
                    List<Csoporttag> betegek = jatek.allapot().kezelhetoTagok();
                    if (betegek.isEmpty()) {
                        kimenet.println("  Most senki sem szorul ellátásra.");
                        continue;
                    }
                    szakasz("Kit szeretnél ellátni?");
                    for (int i = 0; i < betegek.size(); i++) {
                        Csoporttag tag = betegek.get(i);
                        kimenet.printf("  [%d] %s – %d/100 életerő%n", i + 1, tag.nev(), tag.eletero());
                    }
                    kimenet.println("  [0] Vissza az akciókhoz");
                    int beteg = valasztas(0, betegek.size());
                    if (beteg == -1) return null;
                    if (beteg == 0) continue;
                    try {
                        return jatek.kezel(betegek.get(beteg - 1));
                    } catch (NincsGyogyszerException hiany) {
                        kimenet.println("  " + hiany.getMessage());
                    }
                }
            }
        }
    }

    private String vacsoratValaszt(JatekVezerlo jatek) {
        JatekAllapot allapot = jatek.allapot();
        Set<Csoporttag> duplaAdag = new HashSet<>();
        kimenet.println("  (Több élelem fogyasztása esetén pozitív bónuszt kap az egyén morálja.)");
        for (Csoporttag tag : allapot.tagok()) {
            if (!tag.csapatbanVan()) continue;
            int maradek = allapot.kioszthatoPotadag() - duplaAdag.size();
            kimenet.printf("%n  %s – életerő: %d/100, morál: %d/100. Szabad pótadag: %d.%n",
                    tag.nev(), tag.eletero(), tag.moral(), maradek);
            kimenet.println(maradek > 0 ? "  [1] Egy adag   [2] Két adag (+18 morál)" : "  [1] Alapadag (nincs szabad pótadag)");
            int adag = valasztas(1, maradek > 0 ? 2 : 1);
            if (adag == -1) return null;
            if (adag == 2) duplaAdag.add(tag);
        }
        return jatek.vacsora(duplaAdag);
    }

    private void befejezes(JatekVezerlo jatek) {
        Eredmeny e = jatek.eredmeny();
        szakasz(e.gyozelem() ? "Győzelem" : "Vereség");
        if (e.gyozelem()) {
            beszamolotMutat("A tizedik estét " + e.elok() + " ember érte meg. Beírod a számot. Alatta ott vannak a nevek.");
            kimenet.println("  " + jatek.allapot().tagok().stream().filter(Csoporttag::csapatbanVan)
                    .map(Csoporttag::nev).collect(Collectors.joining(", ")));
        } else if (e.elok() == 0) {
            beszamolotMutat("Senki sem maradt a csapatban. A füzet következő lapja üresen marad.");
        } else {
            beszamolotMutat("A füzet az asztalon marad. A csoportot elfogták.");
        }
        kimenet.printf("  Lezárt napok: %d | Csapatban: %d | Élelem: %d | Gyógyszer: %d | Felszerelés: %d%n",
                e.befejezettNapok(), e.elok(), e.elelem(), e.gyogyszer(), e.felszereles());
        try {
            tarolo.ment(e);
        } catch (IOException hiba) {
            kimenet.println("  Az eredmény mentése sikertelen: " + hiba.getMessage());
        }
        ranglistatMutat();
    }

    private void ranglistatMutat() {
        szakasz("Ranglista");
        try {
            var lista = tarolo.olvas();
            if (lista.hibasSorok() > 0) kimenet.println("  Kihagyott hibás sorok: " + lista.hibasSorok());
            if (lista.sorok().isEmpty()) {
                kimenet.println("  Még nincs rögzített eredmény.");
                return;
            }
            kimenet.println("  Hely  Eredmény  Nap  Csap.  Élelem  Gyógyszer  Felszerelés");
            for (int i = 0; i < Math.min(10, lista.sorok().size()); i++) {
                Eredmeny e = lista.sorok().get(i);
                kimenet.printf("  %4d  %-8s  %2d  %4d  %6d  %9d  %11d%n", i + 1,
                        e.gyozelem() ? "Győzelem" : "Vereség", e.befejezettNapok(), e.elok(),
                        e.elelem(), e.gyogyszer(), e.felszereles());
            }
        } catch (IOException hiba) {
            kimenet.println("  A ranglista olvasása sikertelen: " + hiba.getMessage());
        }
    }

    private void ajanlatotMutat(int szam, String ajanlat) {
        kimenet.printf("  [%d] %s%n", szam, ajanlat.replace("\n", System.lineSeparator() + "      "));
    }

    private void keszletetMutat(JatekAllapot allapot) {
        kimenet.printf("  Élelem: %d adag   (estére %d kell)%n", allapot.elelem(), allapot.csapatLetszama());
        kimenet.printf("  Gyógyszer: %-3d     Felszerelés: %d%n", allapot.gyogyszer(), allapot.felszereles());
        kimenet.printf("  Csapatátlag: %d/100 morál      Veszély: %d/100%n", allapot.atlagMoral(), allapot.veszely());
        kimenet.printf("  Mai sérülésesély Pécsen: %s fejenként%n", allapot.pecsiSerulesEsely());
    }

    private int valasztas(int minimum, int maximum) {
        while (true) {
            kimenet.print("\n  Választás > ");
            kimenet.flush();
            if (!bemenet.hasNextLine()) {
                return -1;
            }
            String sor = bemenet.nextLine().strip();
            if (sor.length() == 1 && sor.charAt(0) >= '0' && sor.charAt(0) <= '9') {
                int szam = sor.charAt(0) - '0';
                if (szam >= minimum && szam <= maximum) {
                    return szam;
                }
            }
            kimenet.printf("Adj meg egy menüszámot %d és %d között.%n", minimum, maximum);
        }
    }
}
