package hu.mecsek.jatek;

import hu.mecsek.modell.Eroforras;
import hu.mecsek.modell.JatekAllapot;

import java.util.random.RandomGenerator;

public final class PecsiBeszerzout extends BeszerzesiStrategia {
    private static final int VESZELY_NOVEKEDES = 18;

    private static final int KIUGRO_VESZELY = 38;
    private static final int PLETYKA_ENYHITES = 10;

    private int utVegsoVeszelye(int kezdeti, boolean kiugro, boolean pletyka) {
        int vegso = Math.min(100, kezdeti + (kiugro ? KIUGRO_VESZELY : VESZELY_NOVEKEDES));
        return pletyka ? Math.max(kezdeti, vegso - PLETYKA_ENYHITES) : vegso;
    }

    private int hozam(JatekAllapot allapot, Eroforras cel) {
        boolean vanFelszereles = allapot.felszereles() > 0;
        if (cel == Eroforras.ELELEM) {
            return vanFelszereles ? 8 : 6;
        }
        return vanFelszereles ? 3 : 2;
    }

    @Override
    public String utleiras(JatekAllapot allapot) {
        int veszely = allapot.veszely();
        String szokasos = JatekAllapot.veszelyValtozasLeirasa(veszely, utVegsoVeszelye(veszely, false, false));
        String pletykaval = JatekAllapot.veszelyValtozasLeirasa(veszely, utVegsoVeszelye(veszely, false, true));
        String kiugro = JatekAllapot.veszelyValtozasLeirasa(veszely, utVegsoVeszelye(veszely, true, false));
        String koltseg = allapot.felszereles() > 0
                ? "Sikeres úton 1 egység felszerelést használtok el."
                : "Felszerelés nélkül kevesebbet tudtok hazahozni.";
        return "Sérülési esély fejenként: %s (sérülésenként −%d életerő).\n"
                .formatted(allapot.pecsiSerulesEsely(), JatekAllapot.PECSI_SERULES)
                + "Ha a veszély eléri a 100-at, elfognak benneteket.\n"
                + "Élelemért vagy gyógyszerért:\n"
                + "  55%% – %s\n  45%% (hasznos hír) – %s\n".formatted(szokasos, pletykaval)
                + "Felszerelésért:\n"
                + "  70%% – %s\n  30%% (feltűnést keltetek) – %s\n".formatted(szokasos, kiugro)
                + koltseg + "\nMit hozzatok haza?";
    }

    @Override
    public String ajanlat(JatekAllapot allapot, Eroforras cel) {
        return cel.mennyiseg(hozam(allapot, cel));
    }

    @Override
    public String beszerez(JatekAllapot allapot, Eroforras cel, RandomGenerator veletlen) {
        int dobas = veletlen.nextInt(100);
        boolean kiugro = cel == Eroforras.FELSZERELES && dobas < 30;
        boolean pletyka = cel != Eroforras.FELSZERELES && dobas < 45;
        int kezdeti = allapot.veszely();
        int vegso = utVegsoVeszelye(kezdeti, kiugro, pletyka);
        String esemeny = kiugro ? "Feltűnést keltettetek a felszereléssel. " : "";
        if (pletyka) esemeny = "Útközben hasznos hírt hallottatok. ";
        String hatas = esemeny + allapot.veszelytModosit(vegso - kezdeti);
        if (allapot.veszely() == 100) return hatas;
        String serulesek = allapot.pecsiSerulesek(veletlen);
        if (allapot.csapatLetszama() == 0) return hatas + "\n" + serulesek + "\nSenki sem tért vissza Pécsről.";
        int mennyiseg = hozam(allapot, cel);
        boolean fizetett = allapot.felszerelestFelhasznal();
        allapot.keszletetNovel(cel, mennyiseg);
        String ar = fizetett ? "\nAz úton elhasználtatok 1 egység felszerelést." : "";
        return "Ezt hoztátok Pécsről: " + cel.mennyiseg(mennyiseg) + "." + ar + "\n" + hatas
                + "\n" + serulesek;
    }
}
