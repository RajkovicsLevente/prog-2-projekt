package hu.mecsek.felulet;

import hu.mecsek.jatek.BeszerzesiStrategia;
import hu.mecsek.jatek.HelyiBeszerzes;
import hu.mecsek.jatek.JatekVezerlo;
import hu.mecsek.jatek.PecsiBeszerzout;
import hu.mecsek.modell.Csoporttag;
import hu.mecsek.modell.Eroforras;
import hu.mecsek.modell.Foglalkozas;
import hu.mecsek.modell.JatekAllapot;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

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

    public KonzolMenu(Scanner bemenet, PrintStream kimenet) {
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
                case 2 -> {
                    szakasz("Ranglista");
                    kimenet.println("  A próbakör eredményét még nem rögzíti a játék.");
                }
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
                            A gyógyszer egy társon segít, a pihenés
                            az egész csoport morálját javítja.

                  A próbakör az első reggeli beszerzésig tart.""".indent(2));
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
        JatekVezerlo jatek = new JatekVezerlo(foglalkozasok);
        szakasz("1. nap – Reggel – Névsor");
        kimenet.print("""
                  Bálint a füzet első lapjára írja: Imre, Feri, Jóska.
                  A saját nevét majdnem elfelejti. A négy név alá odakerül
                  az első dátum.""".indent(2));
        JatekAllapot allapot = jatek.allapot();
        szakasz("Reggeli állapot");
        kimenet.printf("  %-10s %-12s %s%n", "Név", "Foglalkozás", "Életerő");
        for (Csoporttag tag : allapot.tagok()) {
            kimenet.printf("  %-10s %-12s %d/100%n", tag.nev(), tag.foglalkozas().nev(), tag.eletero());
        }
        kimenet.println();
        keszletetMutat(allapot);
        beszerzestValaszt(jatek);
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

    private void beszerzestValaszt(JatekVezerlo jatek) {
        BeszerzesiStrategia helyi = new HelyiBeszerzes();
        BeszerzesiStrategia pecsi = new PecsiBeszerzout();
        Eroforras[] celok = Eroforras.values();
        while (true) {
            szakasz("Mire van szüksége a csoportnak?");
            for (int i = 0; i < celok.length; i++) {
                kimenet.printf("  [%d] %s%n", i + 1, celok[i].nev());
            }
            int celSzama = valasztas(1, celok.length);
            if (celSzama == -1) return;
            Eroforras cel = celok[celSzama - 1];

            szakasz("Beszerzés • " + cel.nev());
            ajanlatotMutat(2, helyi.ajanlat(jatek.allapot(), cel));
            kimenet.println();
            ajanlatotMutat(3, pecsi.ajanlat(jatek.allapot(), cel));
            kimenet.println("  [1] Másik erőforrást választok");
            int ut = valasztas(1, 3);
            if (ut == -1) return;
            if (ut == 1) continue;

            szakasz("A beszerzés eredménye");
            kimenet.println("  " + jatek.beszerzes(ut == 2 ? helyi : pecsi, cel));
            kimenet.println();
            keszletetMutat(jatek.allapot());
            kimenet.println();
            kimenet.println("  Itt ér véget az első reggeli próbakör.");
            return;
        }
    }

    private void ajanlatotMutat(int szam, String ajanlat) {
        kimenet.printf("  [%d] %s%n", szam, ajanlat.replace("\n", System.lineSeparator() + "      "));
    }

    private void keszletetMutat(JatekAllapot allapot) {
        kimenet.printf("  Élelem: %d adag   (estére %d kell)%n", allapot.elelem(), allapot.eloTagokSzama());
        kimenet.printf("  Gyógyszer: %-3d     Felszerelés: %d%n", allapot.gyogyszer(), allapot.felszereles());
        kimenet.printf("  Morál: %d/100      Veszély: %d/100%n", allapot.moral(), allapot.veszely());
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
