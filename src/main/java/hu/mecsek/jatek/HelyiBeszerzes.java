package hu.mecsek.jatek;

import hu.mecsek.modell.Eroforras;
import hu.mecsek.modell.JatekAllapot;

public final class HelyiBeszerzes extends BeszerzesiStrategia {
    private int hozam(JatekAllapot allapot, Eroforras cel) {
        if (cel == Eroforras.ELELEM) {
            return allapot.moral() >= 40 ? 5 : 3;
        }
        return 1;
    }

    @Override
    public String ajanlat(JatekAllapot allapot, Eroforras cel) {
        return "Helyi beszerzés\n+" + hozam(allapot, cel) + " " + cel.nev() + ".";
    }

    @Override
    public String beszerez(JatekAllapot allapot, Eroforras cel) {
        int mennyiseg = hozam(allapot, cel);
        allapot.keszletetNovel(cel, mennyiseg);
        return "A táborba érkezett: " + mennyiseg + " " + cel.nev() + ".";
    }
}
