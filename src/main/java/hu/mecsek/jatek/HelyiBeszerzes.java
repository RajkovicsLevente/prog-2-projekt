package hu.mecsek.jatek;

import hu.mecsek.modell.Eroforras;
import hu.mecsek.modell.JatekAllapot;

import java.util.random.RandomGenerator;

public final class HelyiBeszerzes extends BeszerzesiStrategia {
    private int hozam(JatekAllapot allapot, Eroforras cel) {
        if (cel == Eroforras.ELELEM) {
            return allapot.atlagMoral() >= 40 ? 3 : 2;
        }
        return 1;
    }

    @Override
    public String utleiras(JatekAllapot allapot) {
        return "A helyi út biztonságos. Válassz, mit hozzatok vissza.";
    }

    @Override
    public String ajanlat(JatekAllapot allapot, Eroforras cel) {
        return cel.mennyiseg(hozam(allapot, cel));
    }

    @Override
    public String beszerez(JatekAllapot allapot, Eroforras cel, RandomGenerator veletlen) {
        int mennyiseg = hozam(allapot, cel);
        allapot.keszletetNovel(cel, mennyiseg);
        return "Ezzel tértetek vissza a táborba: " + cel.mennyiseg(mennyiseg) + ".";
    }
}
