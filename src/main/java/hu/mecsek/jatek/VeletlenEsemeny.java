package hu.mecsek.jatek;

import hu.mecsek.modell.Csoporttag;
import hu.mecsek.modell.Eroforras;
import hu.mecsek.modell.JatekAllapot;

import java.util.List;
import java.util.Random;

enum VeletlenEsemeny {
    ALMA(true, "Ráncos almák",
            "Egy asszony egy szatyor almát hagy az asztalon. „A foltosakat egyétek először.”"),
    KABAT(true, "A kabátbélés",
            "Kabátfoltozás közben egy bontatlan gyógyszeres tasak kerül elő a bélésből. A felirat még olvasható."),
    LAMPA(true, "A lámpa",
            "Valaki addig igazgatja a lámpa érintkezőjét, amíg kigyullad. Most először a füzet apró betűit is el lehet olvasni."),
    DAL(true, "A hiányzó strófa",
            "A dal eddig a második sornál mindig elakadt. Ma végre eszébe jut valakinek a folytatás."),
    LAZ(false, "Láz",
            "[Név] délben félretolja a bögréjét. Magára húzza a pokrócot. Mikor megtapintjátok a homlokát, szinte éget."),
    ZSAK(false, "A zsák szája",
            "Kicsúszik a zsák madzagja. Mire megfogjátok, egy marék dara már a sárban van."),
    FAZEK(false, "Repedt fazék",
            "A fazék alján hajszálrepedés fut végig. Mire megtöltitek vízzel, már tócsa gyűlik alatta."),
    ALOM(false, "Rossz álom",
            "A reggeli után a megkezdett mondatok újra meg újra félbeszakadnak. Az éjszaka még ott ül az asztalnál.");

    private final boolean kedvezo;
    private final String cim;
    private final String szoveg;

    VeletlenEsemeny(boolean kedvezo, String cim, String szoveg) {
        this.kedvezo = kedvezo;
        this.cim = cim;
        this.szoveg = szoveg;
    }

    boolean kedvezo() { return kedvezo; }

    boolean alkalmazhato(JatekAllapot a) {
        return switch (this) {
            case DAL -> a.atlagMoral() < 100;
            case ALOM -> a.atlagMoral() > 0;
            case ZSAK -> a.elelem() > 0;
            case FAZEK -> a.felszereles() > 0;
            case LAZ -> a.csapatLetszama() > 0;
            default -> true;
        };
    }

    String alkalmaz(JatekAllapot a, Random veletlen) {
        String tortenet = szoveg;
        String hatas = switch (this) {
            case ALMA -> { a.keszletetNovel(Eroforras.ELELEM, 2); yield "Élelem +2."; }
            case KABAT -> { a.keszletetNovel(Eroforras.GYOGYSZER, 1); yield "Gyógyszer +1."; }
            case LAMPA -> { a.keszletetNovel(Eroforras.FELSZERELES, 1); yield "Felszerelés +1."; }
            case DAL -> a.moraltModosit(5);
            case ALOM -> a.moraltModosit(-5);
            case ZSAK -> a.elelmetLevon(1);
            case FAZEK -> { a.felszerelestFelhasznal(); yield "Felszerelés −1."; }
            case LAZ -> {
                List<Csoporttag> elok = a.tagok().stream().filter(Csoporttag::csapatbanVan).toList();
                Csoporttag beteg = elok.get(veletlen.nextInt(elok.size()));
                tortenet = szoveg.replace("[Név]", beteg.nev());
                yield a.laz(beteg);
            }
        };
        return "Esemény – " + cim + "\n" + tortenet + "\n" + hatas;
    }
}
