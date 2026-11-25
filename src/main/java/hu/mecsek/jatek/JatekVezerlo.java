package hu.mecsek.jatek;

import hu.mecsek.modell.Csoporttag;
import hu.mecsek.modell.Eredmeny;
import hu.mecsek.modell.Eroforras;
import hu.mecsek.modell.Foglalkozas;
import hu.mecsek.modell.JatekAllapot;

import java.util.List;
import java.util.Random;

public final class JatekVezerlo {
    private final JatekAllapot allapot;
    private final Esemenyek esemenyek;
    private int befejezettNapok;
    private Napszak napszak = Napszak.REGGEL;
    private String reggeliHatas;

    public JatekVezerlo(List<Foglalkozas> foglalkozasok) {
        this(foglalkozasok, new Random());
    }

    public JatekVezerlo(List<Foglalkozas> foglalkozasok, Random veletlen) {
        allapot = new JatekAllapot(foglalkozasok);
        esemenyek = new Esemenyek(veletlen);
        reggeliHatas = jelenet().alkalmaz(allapot);
    }

    public JatekAllapot allapot() {
        return allapot;
    }

    public int nap() { return Math.min(10, befejezettNapok + 1); }
    public Napszak napszak() { return napszak; }
    public NapiJelenet jelenet() { return Esemenyek.jelenet(nap()); }
    public String reggeliHatas() { return reggeliHatas; }

    public boolean vege() {
        return allapot.veszely() == 100 || allapot.eloTagokSzama() == 0 || befejezettNapok == 10;
    }

    public Eredmeny eredmeny() {
        if (!vege()) throw new IllegalStateException("A menet még tart.");
        boolean gyozelem = befejezettNapok == 10 && allapot.eloTagokSzama() > 0 && allapot.veszely() < 100;
        return new Eredmeny(gyozelem, befejezettNapok, (int) allapot.eloTagokSzama(),
                allapot.elelem(), allapot.gyogyszer(), allapot.felszereles());
    }

    private void aktivMenetKell() {
        if (vege()) throw new IllegalStateException("A menet már véget ért.");
    }

    public String beszerzes(BeszerzesiStrategia strategia, Eroforras cel) {
        aktivMenetKell();
        return akcioUtan(strategia.beszerez(allapot, cel));
    }

    public String pihen() {
        aktivMenetKell();
        return akcioUtan("Végre jut idő egy forró teára. " + allapot.moraltModosit(8));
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
            case ESTE -> {
                beszamolo += "\n\nEsti étkezés\n" + allapot.estiElszamolas();
                befejezettNapok++;
                if (!vege()) {
                    napszak = Napszak.REGGEL;
                    reggeliHatas = jelenet().alkalmaz(allapot);
                }
            }
        }
        return beszamolo;
    }
}
