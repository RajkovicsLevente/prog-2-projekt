package hu.mecsek.jatek;

import hu.mecsek.modell.Eroforras;
import hu.mecsek.modell.JatekAllapot;

import java.util.random.RandomGenerator;

public final class PecsiBeszerzout extends BeszerzesiStrategia {
    private static final int VESZELY_NOVEKEDES = 18;

    private static final int KIUGRO_VESZELY = 36;
    private static final int PLETYKA_ENYHITES = 10;

    private int hozam(JatekAllapot allapot, Eroforras cel) {
        boolean vanFelszereles = allapot.felszereles() > 0;
        if (cel == Eroforras.ELELEM) {
            return vanFelszereles ? 8 : 6;
        }
        return vanFelszereles ? 3 : 2;
    }

    @Override
    public String ajanlat(JatekAllapot allapot, Eroforras cel) {
        String kockazat = cel == Eroforras.FELSZERELES
                ? "Veszély: 70% eséllyel +18, 30% eséllyel +36."
                : "Veszély: +18. Pletyka esélye: 45%, az út növekményéből legfeljebb −10.";
        String ut = "Pécsi beszerzőút\n" + kockazat;
        String ar = allapot.felszereles() > 0 ? " Útiköltség: 1 felszerelés." : "";
        return ut + ar + "\nSérülés esélye fejenként: " + allapot.pecsiSerulesEsely()
                + " (−" + JatekAllapot.PECSI_SERULES + " életerő).\nSikeres út hozama: +"
                + hozam(allapot, cel) + " " + cel.nev() + ".";
    }

    @Override
    public String beszerez(JatekAllapot allapot, Eroforras cel, RandomGenerator veletlen) {
        int dobas = veletlen.nextInt(100);
        boolean kiugro = cel == Eroforras.FELSZERELES && dobas < 30;
        boolean pletyka = cel != Eroforras.FELSZERELES && dobas < 45;
        int novekedes = Math.min(100 - allapot.veszely(), kiugro ? KIUGRO_VESZELY : VESZELY_NOVEKEDES);
        int enyhites = pletyka ? Math.min(PLETYKA_ENYHITES, novekedes) : 0;
        String esemeny = kiugro ? "A felszerelésút nagy feltűnést keltett. " : "";
        if (pletyka) esemeny = "Pletyka Pécsről: az út veszélynövekedése " + enyhites + " ponttal kisebb. ";
        String hatas = esemeny + allapot.veszelytModosit(novekedes - enyhites);
        if (allapot.veszely() == 100) return hatas + " A csoportot elfogták.";
        String serulesek = allapot.pecsiSerulesek(veletlen);
        if (allapot.csapatLetszama() == 0) return hatas + "\n" + serulesek + "\nSenki sem tért vissza Pécsről.";
        int mennyiseg = hozam(allapot, cel);
        boolean fizetett = allapot.felszerelestFelhasznal();
        allapot.keszletetNovel(cel, mennyiseg);
        String ar = fizetett ? " Az útra elhasználtatok 1 felszerelést." : "";
        return "Pécsről megérkezett: " + mennyiseg + " " + cel.nev() + "." + ar + "\n" + hatas
                + "\n" + serulesek;
    }
}
