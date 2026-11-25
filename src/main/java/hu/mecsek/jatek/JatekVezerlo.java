package hu.mecsek.jatek;

import hu.mecsek.modell.Csoporttag;
import hu.mecsek.modell.Eredmeny;
import hu.mecsek.modell.Eroforras;
import hu.mecsek.modell.Foglalkozas;
import hu.mecsek.modell.JatekAllapot;

import java.util.List;
import java.util.Random;
import java.util.Set;

public final class JatekVezerlo {
    public static final int PIHENES_MORAL = 3;
    private final JatekAllapot allapot;
    private final Esemenyek esemenyek;
    private final Random veletlen;
    private static final int[] RADIO_CSOKKENES = {4, 8, 12, 16};
    private int befejezettNapok;
    private Napszak napszak = Napszak.REGGEL;
    private String reggeliHatas;

    public JatekVezerlo(List<Foglalkozas> foglalkozasok) {
        this(foglalkozasok, new Random());
    }

    public JatekVezerlo(List<Foglalkozas> foglalkozasok, Random veletlen) {
        allapot = new JatekAllapot(foglalkozasok);
        this.veletlen = veletlen;
        esemenyek = new Esemenyek(veletlen);
        reggeltKezd();
    }

    public JatekAllapot allapot() {
        return allapot;
    }

    public int nap() { return Math.min(10, befejezettNapok + 1); }
    public Napszak napszak() { return napszak; }
    public NapiJelenet jelenet() { return Esemenyek.jelenet(nap()); }
    public String reggeliHatas() { return reggeliHatas; }

    public boolean vege() {
        return allapot.veszely() == 100 || allapot.csapatLetszama() == 0 || befejezettNapok == 10;
    }

    public Eredmeny eredmeny() {
        if (!vege()) throw new IllegalStateException("A menet még tart.");
        boolean gyozelem = befejezettNapok == 10 && allapot.csapatLetszama() > 0 && allapot.veszely() < 100;
        return new Eredmeny(gyozelem, befejezettNapok, (int) allapot.csapatLetszama(),
                allapot.elelem(), allapot.gyogyszer(), allapot.felszereles());
    }

    private void aktivMenetKell() {
        if (vege() || napszak == Napszak.VACSORA) throw new IllegalStateException("Most nem választható akció.");
    }

    public String beszerzes(BeszerzesiStrategia strategia, Eroforras cel) {
        aktivMenetKell();
        return akcioUtan(strategia.beszerez(allapot, cel, veletlen));
    }

    public String pihen() {
        aktivMenetKell();
        return akcioUtan("Végre jut idő egy forró teára. " + allapot.moraltModosit(PIHENES_MORAL));
    }

    public String radiozik() {
        aktivMenetKell();
        int csokkenes = RADIO_CSOKKENES[veletlen.nextInt(RADIO_CSOKKENES.length)];
        return akcioUtan("Híreket kaptatok a rádión (−" + csokkenes + "). " + allapot.veszelytModosit(-csokkenes));
    }

    public String kezel(Csoporttag tag) {
        aktivMenetKell();
        return akcioUtan(allapot.kezel(tag));
    }

    private String akcioUtan(String beszamolo) {
        if (vege()) return beszamolo;
        switch (napszak) {
            case REGGEL -> {
                String esemeny = esemenyek.reggeliAkcioUtan(nap(), allapot);
                if (!esemeny.isEmpty()) beszamolo += "\n\n" + esemeny;
                napszak = Napszak.DELUTAN;
            }
            case DELUTAN -> napszak = Napszak.ESTE;
            case ESTE -> napszak = Napszak.VACSORA;
            case VACSORA -> throw new IllegalStateException("A vacsora már elkezdődött.");
        }
        return beszamolo;
    }

    public String vacsora(Set<Csoporttag> duplaAdag) {
        if (vege() || napszak != Napszak.VACSORA) throw new IllegalStateException("Most nincs vacsora.");
        String beszamolo = allapot.estiElszamolas(duplaAdag);
        befejezettNapok++;
        if (!vege()) {
            napszak = Napszak.REGGEL;
            reggeltKezd();
            if (vege()) beszamolo += "\n" + nap() + ". nap – " + jelenet().cim()
                    + "\n" + jelenet().szoveg() + "\n" + reggeliHatas;
        }
        return beszamolo;
    }

    private void reggeltKezd() {
        if (nap() > 1) allapot.pecsiSerulesEselytNovel();
        String csokkenes = "Reggeli enyhülés. " + allapot.veszelytModosit(-3);
        String tortenet = jelenet().alkalmaz(allapot);
        reggeliHatas = tortenet.isEmpty() ? csokkenes : csokkenes + "\n" + tortenet;
    }
}
