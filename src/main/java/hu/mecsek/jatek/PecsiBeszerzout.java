package hu.mecsek.jatek;

import hu.mecsek.modell.Eroforras;
import hu.mecsek.modell.JatekAllapot;

public final class PecsiBeszerzout extends BeszerzesiStrategia {
    private static final int VESZELY_NOVEKEDES = 18;

    private int hozam(JatekAllapot allapot, Eroforras cel) {
        boolean vanFelszereles = allapot.felszereles() > 0;
        if (cel == Eroforras.ELELEM) {
            return vanFelszereles ? 8 : 6;
        }
        return vanFelszereles ? 3 : 2;
    }

    @Override
    public String ajanlat(JatekAllapot allapot, Eroforras cel) {
        int veszely = Math.min(100, allapot.veszely() + VESZELY_NOVEKEDES);
        String ut = "Pécsi beszerzőút\nVeszély: " + allapot.veszely() + " → " + veszely + "/100.";
        if (veszely == 100) {
            return ut + " A csoportot elfogják. Hozam: 0.";
        }
        String ar = allapot.felszereles() > 0 ? " Útiköltség: 1 felszerelés." : "";
        return ut + ar + "\nHozam: +" + hozam(allapot, cel) + " " + cel.nev() + ".";
    }

    @Override
    public String beszerez(JatekAllapot allapot, Eroforras cel) {
        allapot.veszelytNovel(VESZELY_NOVEKEDES);
        if (allapot.veszely() == 100) {
            return "A csoportot elfogták.";
        }
        int mennyiseg = hozam(allapot, cel);
        boolean fizetett = allapot.felszerelestFelhasznal();
        allapot.keszletetNovel(cel, mennyiseg);
        String ar = fizetett ? " Az útra elhasználtatok 1 felszerelést." : "";
        return "Pécsről megérkezett: " + mennyiseg + " " + cel.nev() + "." + ar;
    }
}
