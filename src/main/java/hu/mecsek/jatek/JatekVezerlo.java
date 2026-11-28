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
    private record Radiohir(int enyhules, String szoveg) {}

    private static final Radiohir HELYREIGAZITAS = new Radiohir(10,
            "A hírolvasó helyesbít: az erdészház tüze a kályhából pattant ki. Már nem gyanúsítják gyújtogatással a tábor lakóit.");
    private static final Radiohir POSTAS = new Radiohir(13,
            "Megszólal az eltűnt postás a rádióban. Elmondja, hogy épségben hazaért. Lefújták a keresést az erdőben.");
    private static final Radiohir GYOGYSZERES_LADA = new Radiohir(13,
            "A körzeti orvos üzeni: előkerült a hiányzó gyógyszeres láda. Visszavonták a tábor lakói ellen tett feljelentést.");
    private static final Radiohir ATMENETI_AMNESZTIA = new Radiohir(30,
            "A rádióban átmeneti amnesztiát hirdetnek a mecseki felkelőknek. A pécsi kórház kapujában félreáll az őr. „Gyertek csak beljebb” – int a nővér. Odabent az orvos mindenkit ellát.");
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
        int dobas = veletlen.nextInt(100);
        Radiohir hir;
        if (dobas < 15) hir = HELYREIGAZITAS;
        else if (dobas < 50) hir = POSTAS;
        else if (dobas < 85) hir = GYOGYSZERES_LADA;
        else hir = ATMENETI_AMNESZTIA;
        String beszamolo = hir.szoveg() + "\n" + allapot.veszelytModosit(-hir.enyhules());
        if (hir == ATMENETI_AMNESZTIA) {
            allapot.csapatotMeggyogyit();
            beszamolo += "\nA csapat minden tagjának életereje 100/100.";
        }
        return akcioUtan(beszamolo);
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
