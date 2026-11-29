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
    private static final String HARCKOCSI = """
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
        szoveg("                  MECSEKI LÁTHATATLANOK\n                  Mecsek, 1956 novembere");
        rajz(HARCKOCSI);
        while (true) {
            szakasz("Főmenü");
            szoveg("""
                      [1] Új játék
                      [2] Ranglista
                      [3] Játékszabályok
                      [0] Kilépés
                      (Complementary zene shuffleön érdemes hallgatni: https://open.spotify.com/playlist/6WPRztbO5zNPJBdV14YAva?si=09c64799cc5545d9)""".indent(2));
            switch (valasztas(0, 3)) {
                case 1 -> ujJatek();
                case 2 -> ranglistatMutat();
                case 3 -> szabalyokatMutat();
                default -> { return; }
            }
        }
    }

    private void szakasz(String cim) {
        String felirat = "== " + cim + " ";
        szoveg(felirat + "=".repeat(Math.max(2, 68 - felirat.length())));
    }

    private void szoveg(String tartalom) {
        tartalom.lines().forEach(sor -> {
            kimenet.println(sor.stripTrailing());
            if (!sor.isBlank()) kimenet.println();
        });
    }

    private void formazottSor(String minta, Object... adatok) {
        szoveg(minta.formatted(adatok));
    }

    private void rajz(String kep) {
        kimenet.print(kep.indent(2));
        kimenet.println();
    }

    private void szabalyokatMutat() {
        szakasz("Játékszabályok");
        szoveg("""
                  Akkor nyersz, ha a tizedik vacsora után még van ember a táborban.
                  Ha a veszély eléri a 100-at, a csapatot elfogják.

                  Reggel, délután és este egy-egy akciót választhatsz.
                  A helyi út biztonságos. Pécsről több készletet hozhattok,
                  de nőhet a veszély, és bárki megsérülhet.
                  Pihenéssel a csapat morálját, gyógyszerrel egy társ életerejét
                  javíthatod. A veszély kezdetben 10 pont. A második naptól
                  minden reggel 3 ponttal csökken, legfeljebb nulláig.
                  Rádióhallgatással tovább csökkentheted. Ha átmeneti amnesztiát
                  hirdetnek, a pécsi kórházban minden sérült társatok felgyógyul.

                  Vacsorára fejenként egy adag étel kell. Minden hiányzó adag
                  miatt minden táborban maradt társ 5 életerőpontot veszít.
                  Aki pótadagot kap, 18 morálpontot nyer.
                  Egy sérült az első este 2, a következőn 4, majd 6 morálpontot
                  veszít, és így tovább. Teljes gyógyulással a sorozat véget ér.
                  Aki elveszíti az összes életerejét, meghal. Akinek a morálja
                  fogy el, elhagyja a tábort, és 25 ponttal növeli a veszélyt.

                  A pécsi sérülés esélye kezdetben fejenként 20%. A második naptól
                  reggelente 4,5 százalékponttal nő. Minden társ halála vagy
                  távozása 10 százalékponttal csökkenti a következő út kockázatát."""
                .indent(2));
    }

    private void ujJatek() {
        szakasz("Új játék");
        szoveg("""
                  Elolvasod a bevezetőt?
                  [1] Elolvasom
                  [2] Tovább a foglalkozásokhoz""".indent(2));
        int bevezeto = valasztas(1, 2);
        if (bevezeto == -1) {
            return;
        }
        if (bevezeto == 1) {
            szakasz("A kockás füzet");
            rajz(KarakterRajzok.FUZET);
            szoveg("""
                      1956 novembere, Mecsek. Az asztalon négy bádogbögre áll,
                      mellettük egy kockás füzet. Ferenc négy egyforma szeletet
                      vág a kenyérből.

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
            } else {
                szakasz(cim);
            }
            nevsor(jatek.allapot());
            keszletetMutat(jatek.allapot());
            List<Csoporttag> elok = jatek.allapot().tagok().stream().filter(Csoporttag::eletbenVan).toList();
            String valasz = jatek.napszak() == Napszak.VACSORA ? vacsoratValaszt(jatek) : akciotValaszt(jatek);
            if (valasz == null) return;
            szakasz("Beszámoló");
            beszamolotMutat(valasz);
            for (Csoporttag tag : elok) {
                if (!tag.eletbenVan()) szoveg("  " + tag.nev() + " meghalt.");
            }
        }
        befejezes(jatek);
    }

    private void nevsor(JatekAllapot allapot) {
        szakasz("A csapat");
        formazottSor("  %-10s %-12s %-14s %-7s %s", "Név", "Foglalkozás", "Életerő", "Morál", "Sérülten töltött esték");
        for (Csoporttag tag : allapot.tagok()) {
            String allapota = !tag.eletbenVan() ? "meghalt" : tag.csapatbanVan() ? tag.eletero() + "/100" : "távozott";
            formazottSor("  %-10s %-12s %-14s %-7d %d", tag.nev(), tag.foglalkozas().nev(), allapota, tag.moral(), tag.serultNapok());
        }
    }

    private void beszamolotMutat(String szoveg) {
        for (String sor : szoveg.split("\n")) {
            while (sor.length() > 64) {
                int szokoz = sor.lastIndexOf(' ', 64);
                if (szokoz < 1) break;
                szoveg("  " + sor.substring(0, szokoz));
                sor = sor.substring(szokoz + 1);
            }
            szoveg("  " + sor);
        }
    }

    private List<Foglalkozas> foglalkozasokatValaszt() {
        szakasz("Mi volt a foglalkozásotok?");
        rajz(KarakterRajzok.CSOPORT);
        formazottSor("    %-16s %-16s %-15s %s", JatekAllapot.NEVSOR.toArray());
        formazottSor("  Alapkészlet: %d élelem, %d gyógyszer, %d felszerelés.",
                JatekAllapot.ALAP_ELELEM, JatekAllapot.ALAP_GYOGYSZER, JatekAllapot.ALAP_FELSZERELES);
        szoveg("  A kezdőbónuszok összeadódnak. Egy szakmát többször is választhatsz.");
        Foglalkozas[] szakmak = Foglalkozas.values();
        for (int i = 0; i < szakmak.length; i++) {
            Foglalkozas szakma = szakmak[i];
            formazottSor("  [%d] %-8s +%d %s", i + 1, szakma.nev(), szakma.bonusz(), szakma.eroforras().nev());
        }
        List<Foglalkozas> valasztott = new ArrayList<>();
        for (String nev : JatekAllapot.NEVSOR) {
            formazottSor("  %s foglalkozása?", nev);
            int szam = valasztas(1, szakmak.length);
            if (szam == -1) {
                break;
            }
            Foglalkozas szakma = szakmak[szam - 1];
            valasztott.add(szakma);
            formazottSor("  %s – %s (+%d %s)", nev, szakma.nev(), szakma.bonusz(), szakma.eroforras().nev());
        }
        return valasztott;
    }

    private String akciotValaszt(JatekVezerlo jatek) {
        PecsiBeszerzout pecsiUt = new PecsiBeszerzout();
        JatekAllapot allapot = jatek.allapot();
        while (true) {
            szakasz("Mit tesztek?");
            szoveg("""
                      [1] Pihenés – fejenként +%d morál
                      [2] Helyi beszerzés – kisebb utánpótlás, biztonságos út
                      [3] Pécsi beszerzőút – kockázatos út
                          Sikeres úton hazahozható: %s, %s vagy %s.
                      [4] Gyógyítás – 1 adag gyógyszerért legfeljebb +25 életerő egy társnak
                      [5] Rádióhallgatás – 10 vagy 13 ponttal csökken a veszély.
                          Átmeneti amnesztia esetén (15%%) 30 ponttal csökken, és mindenki felgyógyul.
                      [0] Menet félbehagyása""".formatted(JatekVezerlo.PIHENES_MORAL,
                    pecsiUt.ajanlat(allapot, Eroforras.ELELEM), pecsiUt.ajanlat(allapot, Eroforras.GYOGYSZER),
                    pecsiUt.ajanlat(allapot, Eroforras.FELSZERELES)).indent(2));
            int valasz = valasztas(0, 5);
            switch (valasz) {
                case -1 -> { return null; }
                case 0 -> {
                    szakasz("Félbehagyod a menetet?");
                    szoveg("  [1] Igen, kilépek\n  [2] Folytatom");
                    if (valasztas(1, 2) != 2) return null;
                }
                case 1 -> { return jatek.pihen(); }
                case 5 -> {
                    rajz(KarakterRajzok.RADIO);
                    return jatek.radiozik();
                }
                case 2, 3 -> {
                    BeszerzesiStrategia ut = valasz == 2 ? new HelyiBeszerzes() : pecsiUt;
                    Eroforras[] celok = Eroforras.values();
                    szakasz(valasz == 2 ? "Helyi beszerzés" : "Pécsi beszerzőút");
                    rajz(valasz == 2 ? KarakterRajzok.ERDO : KarakterRajzok.PECS);
                    beszamolotMutat(ut.utleiras(jatek.allapot()));
                    for (int i = 0; i < celok.length; i++) {
                        formazottSor("  [%d] %s", i + 1, ut.ajanlat(jatek.allapot(), celok[i]));
                    }
                    szoveg("  [0] Vissza az akciókhoz");
                    int cel = valasztas(0, celok.length);
                    if (cel == -1) return null;
                    if (cel > 0) return jatek.beszerzes(ut, celok[cel - 1]);
                }
                case 4 -> {
                    List<Csoporttag> betegek = jatek.allapot().kezelhetoTagok();
                    if (betegek.isEmpty()) {
                        szoveg("  Most senki sem szorul ellátásra.");
                        continue;
                    }
                    szakasz("Kit szeretnél ellátni?");
                    for (int i = 0; i < betegek.size(); i++) {
                        Csoporttag tag = betegek.get(i);
                        formazottSor("  [%d] %s – %d/100 életerő", i + 1, tag.nev(), tag.eletero());
                    }
                    szoveg("  [0] Vissza az akciókhoz");
                    int beteg = valasztas(0, betegek.size());
                    if (beteg == -1) return null;
                    if (beteg == 0) continue;
                    try {
                        return jatek.kezel(betegek.get(beteg - 1));
                    } catch (NincsGyogyszerException hiany) {
                        szoveg("  " + hiany.getMessage());
                    }
                }
            }
        }
    }

    private String vacsoratValaszt(JatekVezerlo jatek) {
        JatekAllapot allapot = jatek.allapot();
        Set<Csoporttag> duplaAdag = new HashSet<>();
        szakasz("Az esti adagok");
        rajz(KarakterRajzok.CSAJKA);
        String alapadag = "  [1] Egy adag";
        if (allapot.elelem() == 0) {
            szoveg("  Elfogyott az élelem. Ma mindenki éhes marad.");
            alapadag = "  [1] Tovább";
        } else if (allapot.elelem() < allapot.csapatLetszama()) {
            szoveg("  Kevés az étel. A megmaradt készleten egyenlően osztoztok.");
            alapadag = "  [1] Csökkentett adag";
        } else if (allapot.kioszthatoPotadag() > 0) {
            formazottSor("  Aki pótadagot kap, %d morálpontot nyer.", JatekAllapot.DUPLA_ADAG_BONUSZ);
        }
        for (Csoporttag tag : allapot.tagok()) {
            if (!tag.csapatbanVan()) continue;
            int maradek = allapot.kioszthatoPotadag() - duplaAdag.size();
            formazottSor("  %s – életerő: %d/100, morál: %d/100. Szabad pótadag: %d.",
                    tag.nev(), tag.eletero(), tag.moral(), maradek);
            szoveg(alapadag);
            if (maradek > 0) szoveg("  [2] Két adag");
            int adag = valasztas(1, maradek > 0 ? 2 : 1);
            if (adag == -1) return null;
            if (adag == 2) duplaAdag.add(tag);
        }
        return jatek.vacsora(duplaAdag);
    }

    private void befejezes(JatekVezerlo jatek) {
        Eredmeny e = jatek.eredmeny();
        szakasz(e.gyozelem() ? "Győzelem" : "Vereség");
        rajz(KarakterRajzok.FUZET);
        if (e.gyozelem()) {
            beszamolotMutat("A tizedik estét " + e.elok() + " ember érte meg. Beírod a számot. Alatta ott vannak a nevek. Kiadtok egy nyugodt sóhajt és megindultok a város felé.");
            szoveg("  " + jatek.allapot().tagok().stream().filter(Csoporttag::csapatbanVan)
                    .map(Csoporttag::nev).collect(Collectors.joining(", ")));
        } else if (e.elok() == 0) {
            beszamolotMutat("Senki sem maradt a csapatban. A füzet következő lapja üresen marad.");
        } else {
            beszamolotMutat("A füzet az asztalon marad. A csoportot elfogták.");
        }
        formazottSor("  Lezárt napok: %d | Csapatban: %d | Élelem: %d | Gyógyszer: %d | Felszerelés: %d",
                e.befejezettNapok(), e.elok(), e.elelem(), e.gyogyszer(), e.felszereles());
        try {
            tarolo.ment(e);
        } catch (IOException hiba) {
            szoveg("  Az eredmény mentése sikertelen: " + hiba.getMessage());
        }
        ranglistatMutat();
    }

    private void ranglistatMutat() {
        szakasz("Ranglista");
        try {
            var lista = tarolo.olvas();
            if (lista.hibasSorok() > 0) szoveg("  Kihagyott hibás sorok: " + lista.hibasSorok());
            if (lista.sorok().isEmpty()) {
                szoveg("  Még nincs rögzített eredmény.");
                return;
            }
            formazottSor("  %4s  %-8s  %3s  %4s  %6s  %9s  %11s", "Hely", "Eredmény", "Nap", "Fő", "Élelem", "Gyógyszer", "Felszerelés");
            for (int i = 0; i < Math.min(10, lista.sorok().size()); i++) {
                Eredmeny e = lista.sorok().get(i);
                formazottSor("  %4d  %-8s  %3d  %4d  %6d  %9d  %11d", i + 1,
                        e.gyozelem() ? "Győzelem" : "Vereség", e.befejezettNapok(), e.elok(),
                        e.elelem(), e.gyogyszer(), e.felszereles());
            }
        } catch (IOException hiba) {
            szoveg("  A ranglista olvasása sikertelen: " + hiba.getMessage());
        }
    }

    private void keszletetMutat(JatekAllapot allapot) {
        szakasz("A tábor állapota");
        formazottSor("  Élelem: %d adag   (estére %d kell)", allapot.elelem(), allapot.csapatLetszama());
        formazottSor("  Gyógyszer: %-3d     Felszerelés: %d", allapot.gyogyszer(), allapot.felszereles());
        formazottSor("  Átlagos morál: %d/100      Veszély: %d/100", allapot.atlagMoral(), allapot.veszely());
    }

    private int valasztas(int minimum, int maximum) {
        while (true) {
            kimenet.print("  Választás > ");
            kimenet.flush();
            if (!bemenet.hasNextLine()) {
                return -1;
            }
            String sor = bemenet.nextLine().strip();
            kimenet.println();
            kimenet.println();
            if (sor.length() == 1 && sor.charAt(0) >= '0' && sor.charAt(0) <= '9') {
                int szam = sor.charAt(0) - '0';
                if (szam >= minimum && szam <= maximum) {
                    return szam;
                }
            }
            formazottSor("Adj meg egy menüszámot %d és %d között.", minimum, maximum);
        }
    }
}
