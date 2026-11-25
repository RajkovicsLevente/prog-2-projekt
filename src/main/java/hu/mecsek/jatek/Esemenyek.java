package hu.mecsek.jatek;

import hu.mecsek.modell.JatekAllapot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Random;

final class Esemenyek {
    private static final List<NapiJelenet> NAPLO = List.of(
            new NapiJelenet("Névsor",
                    "Bálint a füzet első lapjára írja: Imre, Feri, Jóska. A saját nevét majdnem elfelejti. A négy név alá odakerül az első dátum.", 0, 0),
            new NapiJelenet("A villamosjegy",
                    "A második laphoz pécsi villamosjegy tapad. A hátán Imre írása: „Ezzel utaztam utoljára hazáig.”", 0, 0),
            new NapiJelenet("Az alsó polc",
                    "Éjjel beázott az alsó polc. Ahol tegnap a kétszersültet tartottátok, barna papír tapad a deszkához. Újra kell számolni, mi maradt szárazon.", 2, 0),
            new NapiJelenet("A pék receptje",
                    "Az öreg pék beköszön. A füzetben meglátja a „vasárnapi leves” feliratot, ceruzát kér, és aláírja: „A galuskát kisebbre! Megdagad.” A nevét nem teszi oda.", 0, 0),
            new NapiJelenet("A kék pulóver",
                    "Egy pécsi asszony összehajtott cédulát tesz az asztalra. „A kék pulóvered kész. Anyád.” Aláírás nincs. Az üzenetet még egyszer felolvassátok.", 0, 8),
            new NapiJelenet("Négy szó",
                    "A pulóverről szóló cédulával szemközt négy szó áll apró betűkkel: „Jó lesz. Köszönöm, anyám.” A lapot valaki már gondosan körbehajtotta, hogy borítékba férjen.", 0, 0),
            new NapiJelenet("Az üres hely",
                    "Az asszony mára ígérte, hogy visszajön a válaszért. A reggeli után is ott fekszik az összehajtott lap az üres pad szélén.", 0, -8),
            new NapiJelenet("Az erdész rajza",
                    "Az erdész megáll az ajtóban, és belelapoz a füzetbe. Egy perc múlva ott a névsor mellett egy apró szarvas. „A lába túl hosszú lett” – mondja, de már nem radírozza ki.", 0, 0),
            new NapiJelenet("Odahaza",
                    "Az utolsó előtti lap tetején egy kérdés: „Mit csinálsz először odahaza?” Alatta Feri régi bejegyzése: „Leveszem a cipőmet. Egyszer én is mezítláb megyek be a konyhába.”", 0, 0),
            new NapiJelenet("Az utolsó oldal",
                    "A füzet az első lapnál nyílik ki. A névsor alatt maradt még egy sornyi hely. Az esti számot majd oda írod.", 0, 0));

    private final Random veletlen;
    private final List<Boolean> sorrend = new ArrayList<>(List.of(true, true, false, false));
    private final EnumSet<VeletlenEsemeny> hatralevo = EnumSet.allOf(VeletlenEsemeny.class);

    Esemenyek(Random veletlen) {
        this.veletlen = veletlen;
        Collections.shuffle(sorrend, veletlen);
    }

    static NapiJelenet jelenet(int nap) {
        return NAPLO.get(nap - 1);
    }

    String reggeliAkcioUtan(int nap, JatekAllapot allapot) {
        if (nap % 2 != 0 || nap > 8) return "";
        boolean kedvezo = sorrend.get(nap / 2 - 1);
        List<VeletlenEsemeny> jeloltek = hatralevo.stream()
                .filter(e -> e.kedvezo() == kedvezo && e.alkalmazhato(allapot)).toList();
        VeletlenEsemeny esemeny = jeloltek.get(veletlen.nextInt(jeloltek.size()));
        hatralevo.remove(esemeny);
        return esemeny.alkalmaz(allapot, veletlen);
    }
}
