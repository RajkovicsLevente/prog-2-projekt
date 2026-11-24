package hu.mecsek.jatek;

import hu.mecsek.modell.Csoporttag;
import hu.mecsek.modell.Eroforras;
import hu.mecsek.modell.Foglalkozas;
import hu.mecsek.modell.JatekAllapot;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static hu.mecsek.modell.Foglalkozas.*;
import static org.junit.jupiter.api.Assertions.*;

class BeszerzesTest {
    private final List<Foglalkozas> szakmak = List.of(PEK, APOLO, SZERELO, PEK);

    @Test
    void aBonuszEgyszerJarSzemelyenkent() {
        for (int menet = 0; menet < 2; menet++) {
            JatekAllapot allapot = new JatekAllapot(szakmak);
            assertEquals(JatekAllapot.NEVSOR, allapot.tagok().stream().map(Csoporttag::nev).toList());
            assertEquals(szakmak, allapot.tagok().stream().map(Csoporttag::foglalkozas).toList());
            assertEquals(4, allapot.eloTagokSzama());
            assertEquals(16, allapot.elelem());
            assertEquals(3, allapot.gyogyszer());
            assertEquals(3, allapot.felszereles());
        }
        assertThrows(IllegalArgumentException.class, () -> new JatekAllapot(List.of(PEK)));
        assertEquals(22, new JatekAllapot(List.of(PEK, PEK, PEK, PEK)).elelem());
    }

    @ParameterizedTest
    @CsvSource({"ELELEM,21,3,3","GYOGYSZER,16,4,3","FELSZERELES,16,3,4"})
    void helyiUtCsakACeltNoveli(Eroforras cel, int elelem, int gyogyszer, int felszereles) {
        JatekVezerlo jatek = new JatekVezerlo(szakmak);
        jatek.beszerzes(new HelyiBeszerzes(), cel);
        keszletetEllenoriz(jatek.allapot(), elelem, gyogyszer, felszereles, 10);
    }

    @ParameterizedTest
    @CsvSource({"ELELEM,24,3,2","GYOGYSZER,16,6,2","FELSZERELES,16,3,5"})
    void pecsiUtACeltHozzaEsElszamoljaAzUtat(Eroforras cel, int elelem, int gyogyszer, int felszereles) {
        JatekVezerlo jatek = new JatekVezerlo(szakmak);
        jatek.beszerzes(new PecsiBeszerzout(), cel);
        keszletetEllenoriz(jatek.allapot(), elelem, gyogyszer, felszereles, 28);
    }

    @Test
    void felszerelesNelkulIsLehetIndulniEsElfogaskorNincsKoltsegVagyHozam() {
        JatekVezerlo jatek = new JatekVezerlo(szakmak);
        PecsiBeszerzout ut = new PecsiBeszerzout();
        for (int i = 0; i < 3; i++) jatek.beszerzes(ut, Eroforras.ELELEM);
        keszletetEllenoriz(jatek.allapot(), 40, 3, 0, 64);
        jatek.beszerzes(ut, Eroforras.FELSZERELES);
        keszletetEllenoriz(jatek.allapot(), 40, 3, 2, 82);
        jatek.beszerzes(ut, Eroforras.GYOGYSZER);
        keszletetEllenoriz(jatek.allapot(), 40, 3, 2, 100);
    }

    private void keszletetEllenoriz(JatekAllapot allapot, int elelem, int gyogyszer, int felszereles, int veszely) {
        assertEquals(elelem, allapot.elelem());
        assertEquals(gyogyszer, allapot.gyogyszer());
        assertEquals(felszereles, allapot.felszereles());
        assertEquals(veszely, allapot.veszely());
    }
}
