package hu.mecsek.jatek;

import hu.mecsek.modell.JatekAllapot;

import hu.mecsek.modell.Eroforras;
import hu.mecsek.modell.Foglalkozas;
import java.util.List;

public final class JatekVezerlo {
    private final JatekAllapot allapot;

    public JatekVezerlo(List<Foglalkozas> foglalkozasok) {
        allapot = new JatekAllapot(foglalkozasok);
    }

    public JatekAllapot allapot() {
        return allapot;
    }

    public String beszerzes(BeszerzesiStrategia strategia, Eroforras cel) {
        return strategia.beszerez(allapot, cel);
    }
}
