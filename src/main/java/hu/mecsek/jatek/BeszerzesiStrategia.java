package hu.mecsek.jatek;

import hu.mecsek.modell.Eroforras;
import hu.mecsek.modell.JatekAllapot;

public abstract class BeszerzesiStrategia {
    public abstract String ajanlat(JatekAllapot allapot, Eroforras cel);
    public abstract String beszerez(JatekAllapot allapot, Eroforras cel);
}
