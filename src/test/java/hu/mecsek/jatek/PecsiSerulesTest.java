package hu.mecsek.jatek;

import hu.mecsek.modell.Csoporttag;
import hu.mecsek.modell.Eroforras;
import hu.mecsek.modell.Foglalkozas;
import hu.mecsek.modell.JatekAllapot;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.Set;

import static hu.mecsek.modell.Eroforras.ELELEM;
import static org.junit.jupiter.api.Assertions.*;

class PecsiSerulesTest {
    private final JatekAllapot allapot = new JatekAllapot(Collections.nCopies(4, Foglalkozas.PEK));
    private final PecsiBeszerzout ut = new PecsiBeszerzout();

    private Random utDobasai(int... serulesDobasok) {
        return new Random() {
            private int index;

            @Override
            public int nextInt(int hatar) {
                if (hatar == 100) return 99;
                assertEquals(1000, hatar);
                return serulesDobasok[index++];
            }
        };
    }

    private List<Integer> eleterok() {
        return allapot.tagok().stream().map(Csoporttag::eletero).toList();
    }

    @ParameterizedTest
    @EnumSource(Eroforras.class)
    void aCelValasztasaUtanMindenTagKulonDobAzIndulasiEselyre(Eroforras cel) {
        assertTrue(ut.ajanlat(allapot, cel).contains("20,0%"));
        ut.beszerez(allapot, cel, utDobasai(199, 200, 0, 999));
        assertEquals(List.of(60, 80, 60, 80), eleterok());
        var ujUt = new PecsiBeszerzout();
        assertEquals("20,0%", allapot.pecsiSerulesEsely());
        allapot.pecsiSerulesEselytNovel();
        assertTrue(ujUt.ajanlat(allapot, cel).contains("24,5%"));
        ujUt.beszerez(allapot, cel, utDobasai(245, 244, 999, 0));
        assertEquals(List.of(60, 60, 60, 60), eleterok());
        assertEquals("24,5%", allapot.pecsiSerulesEsely());
    }

    @Test
    void azEselyNapkezdeskorEgyszerNoAzUtakSzamatolFuggetlenul() {
        var jatek = new JatekVezerlo(Collections.nCopies(4, Foglalkozas.PEK), new Random(1) {
            @Override public int nextInt(int hatar) { return hatar - 1; }
        });
        var csapat = jatek.allapot();
        assertEquals("20,0%", csapat.pecsiSerulesEsely());
        jatek.beszerzes(ut, ELELEM);
        jatek.beszerzes(ut, ELELEM);
        jatek.pihen();
        assertEquals("20,0%", csapat.pecsiSerulesEsely());
        jatek.vacsora(Set.of());
        assertEquals("24,5%", csapat.pecsiSerulesEsely());
        jatek.pihen();
        jatek.pihen();
        jatek.pihen();
        assertEquals("24,5%", csapat.pecsiSerulesEsely());
        jatek.vacsora(Set.of());
        assertEquals("29,0%", csapat.pecsiSerulesEsely());
    }

    @Test
    void azUtonElvesztettTarsCsakAKovetkezoUtDobasaitKonnyiti() {
        Csoporttag balint = allapot.tagok().get(0);
        while (balint.eletero() > 20) allapot.laz(balint);
        ut.beszerez(allapot, ELELEM, utDobasai(0, 199, 200, 999));
        assertEquals(List.of(0, 60, 80, 80), eleterok());
        assertEquals("10,0%", allapot.pecsiSerulesEsely());
        ut.beszerez(allapot, ELELEM, utDobasai(99, 100, 100));
        assertEquals(List.of(0, 40, 80, 80), eleterok());
        allapot.pecsiSerulesEselytNovel();
        assertEquals("14,5%", allapot.pecsiSerulesEsely());
    }

    @Test
    void aTavozoEgyszerCsokkentiAKockazatotEsTobbeNemSerulhet() {
        List<Csoporttag> tagok = allapot.tagok();
        allapot.estiElszamolas(Set.copyOf(tagok.subList(1, 4)));
        allapot.moraltModosit(-48);
        allapot.moraltModosit(1);
        assertEquals("10,0%", allapot.pecsiSerulesEsely());
        assertEquals(35, allapot.veszely());
        ut.beszerez(allapot, ELELEM, utDobasai(99, 100, 99));
        assertEquals(List.of(80, 60, 80, 60), eleterok());
    }

    @Test
    void lazEsEhsegUtanIsCsokkenAzEselyEsNullarolIsUjraNohet() {
        for (var tag : allapot.tagok().subList(0, 3)) {
            while (tag.eletero() > 10) allapot.laz(tag);
        }
        allapot.laz(allapot.tagok().get(0));
        assertEquals("10,0%", allapot.pecsiSerulesEsely());
        allapot.elelmetLevon(allapot.elelem());
        allapot.estiElszamolas(Set.of());
        assertEquals("0,0%", allapot.pecsiSerulesEsely());
        ut.beszerez(allapot, ELELEM, utDobasai(0));
        assertEquals(List.of(0, 0, 0, 65), eleterok());
        assertEquals("0,0%", allapot.pecsiSerulesEsely());
        allapot.pecsiSerulesEselytNovel();
        assertEquals("4,5%", allapot.pecsiSerulesEsely());
    }

    @Test
    void helyiEsElfogassalVegzodoUtonNincsSerulesdobas() {
        new HelyiBeszerzes().beszerez(allapot, ELELEM, utDobasai());
        allapot.veszelytModosit(85);
        ut.beszerez(allapot, ELELEM, utDobasai());
        assertEquals(100, allapot.veszely());
        assertEquals(List.of(80, 80, 80, 80), eleterok());
        assertEquals("20,0%", allapot.pecsiSerulesEsely());
    }

    @Test
    void szazSzazaleknalMindenkiMegserul() {
        for (int i = 0; i < 18; i++) {
            allapot.pecsiSerulesEselytNovel();
        }
        assertEquals("100,0%", allapot.pecsiSerulesEsely());
        ut.beszerez(allapot, ELELEM, utDobasai(999, 999, 999, 999));
        assertEquals(List.of(60, 60, 60, 60), eleterok());
        assertEquals("100,0%", allapot.pecsiSerulesEsely());
    }

    @Test
    void haSenkiNemErVisszaNincsHozamEsAMenetAzonnalLezarul() {
        JatekVezerlo j = new JatekVezerlo(Collections.nCopies(4, Foglalkozas.PEK), new Random(1) {
            @Override public int nextInt(int hatar) { return 0; }
        });
        for (var tag : j.allapot().tagok()) {
            while (tag.eletero() > 20) j.allapot().laz(tag);
        }
        int keszlet = j.allapot().elelem();
        assertTrue(j.beszerzes(ut, ELELEM).contains("Senki sem tért vissza"));
        assertEquals(keszlet, j.allapot().elelem());
        assertFalse(j.eredmeny().gyozelem());
        assertEquals(0, j.eredmeny().elok());
    }
}
