package hu.mecsek.jatek;

import hu.mecsek.modell.JatekAllapot;

public record NapiJelenet(String cim, String szoveg, int elveszettElelem, int moralValtozas) {
    String alkalmaz(JatekAllapot allapot) {
        if (elveszettElelem > 0) return allapot.elelmetLevon(elveszettElelem);
        if (moralValtozas != 0) return allapot.moraltModosit(moralValtozas);
        return "";
    }
}
