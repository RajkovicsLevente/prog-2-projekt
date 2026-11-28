package hu.mecsek.jatek;

import hu.mecsek.modell.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.util.List;
import java.util.Random;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

class NehezsegTest {
    private final List<Foglalkozas> szakmak = java.util.Collections.nCopies(4, Foglalkozas.PEK);
    private final JatekAllapot a = new JatekAllapot(szakmak);

    @Test
    void egyeniAdagSerultNapokEsTeljesGyogyulas() {
        Csoporttag ferenc = a.tagok().get(0);
        Csoporttag sandor = a.tagok().get(2);
        a.estiElszamolas(Set.of(ferenc));
        assertEquals(17, a.elelem());
        assertEquals(66, ferenc.moral());
        assertEquals(48, sandor.moral());
        a.estiElszamolas(Set.of());
        assertEquals(44, sandor.moral());
        assertEquals(2, sandor.serultNapok());
        a.kezel(sandor);
        assertEquals(0, sandor.serultNapok());
        a.estiElszamolas(Set.of());
        assertEquals(44, sandor.moral());
        a.laz(sandor);
        a.estiElszamolas(Set.of());
        assertEquals(42, sandor.moral());
        assertEquals(1, sandor.serultNapok());
    }

    @Test
    void kotelezoAdagokEsUjraprobalhatoVacsora() {
        JatekVezerlo j = new JatekVezerlo(szakmak);
        j.pihen(); j.pihen(); j.pihen();
        JatekAllapot allapot = j.allapot();
        allapot.elelmetLevon(allapot.elelem() - 5);
        List<Csoporttag> tagok = allapot.tagok();
        assertThrows(IllegalArgumentException.class, () -> j.vacsora(Set.of(tagok.get(0), tagok.get(1))));
        assertEquals(5, allapot.elelem());
        assertEquals(Napszak.VACSORA, j.napszak());
        assertThrows(IllegalStateException.class, j::radiozik);
        j.vacsora(Set.of(tagok.get(0)));
        assertEquals(0, allapot.elelem());
        assertEquals(2, j.nap());
        assertThrows(IllegalStateException.class, () -> j.vacsora(Set.of()));
    }

    @Test
    void arulasEgyszerNovelVeszelytEsATavozoNemFogyaszt() {
        Csoporttag ferenc = a.tagok().get(0);
        a.moraltModosit(-47);
        a.estiElszamolas(Set.of(ferenc));
        a.moraltModosit(-1);
        assertEquals(1, a.csapatLetszama());
        assertEquals(85, a.veszely());
        Csoporttag tavozo = a.tagok().get(1);
        assertTrue(tavozo.eletbenVan());
        assertFalse(tavozo.csapatbanVan());
        assertEquals(0, tavozo.moral());
        assertThrows(IllegalArgumentException.class, () -> a.kezel(tavozo));
        assertThrows(IllegalArgumentException.class, () -> a.estiElszamolas(Set.of(tavozo)));
        int keszlet = a.elelem();
        a.moraltModosit(8);
        a.estiElszamolas(Set.of());
        assertEquals(keszlet - 1, a.elelem());
        assertEquals(85, a.veszely());
        assertEquals(0, tavozo.moral());
        assertEquals(ferenc.moral(), a.atlagMoral());
    }

    private Random adottDobas(int dobas) {
        return new Random() {
            @Override public int nextInt(int bound) { return dobas % bound; }
        };
    }

    @ParameterizedTest
    @CsvSource({"FELSZERELES,29,46","FELSZERELES,30,28","ELELEM,44,18",
            "ELELEM,45,28","GYOGYSZER,44,18","GYOGYSZER,45,28"})
    void celSzerintiVarosiEsemeny(Eroforras cel, int dobas, int veszely) {
        var ut = new PecsiBeszerzout();
        ut.ajanlat(a, cel);
        assertEquals(10, a.veszely());
        ut.beszerez(a, cel, adottDobas(dobas));
        assertEquals(veszely, a.veszely());
    }

    @Test
    void pletykaNemCsokkentiAzInduloVeszelyt() {
        a.veszelytModosit(87);
        new PecsiBeszerzout().beszerez(a, Eroforras.GYOGYSZER, adottDobas(0));
        assertEquals(97, a.veszely());
        assertEquals(5, a.gyogyszer());
    }

    @Test
    void utolsoVacsoranalAzArulasMegelozhetiAGyozelmet() {
        JatekVezerlo j = new JatekVezerlo(szakmak, adottDobas(99));
        for (int nap = 1; nap <= 10; nap++) {
            j.beszerzes(new HelyiBeszerzes(), Eroforras.ELELEM);
            j.pihen();
            j.pihen();
            if (nap < 10) j.vacsora(Set.of());
        }
        JatekAllapot allapot = j.allapot();
        allapot.moraltModosit(100);
        allapot.moraltModosit(-95);
        allapot.veszelytModosit(75);
        j.vacsora(Set.of(allapot.tagok().get(0)));
        assertEquals(100, allapot.veszely());
        assertFalse(j.eredmeny().gyozelem());
        assertEquals(10, j.eredmeny().befejezettNapok());
        assertEquals(1, j.eredmeny().elok());
    }

    @ParameterizedTest
    @CsvSource({"0,10,erdészház", "14,10,erdészház", "15,13,postás", "49,13,postás",
            "50,13,gyógyszeres láda", "84,13,gyógyszeres láda", "85,30,átmeneti amnesztiát", "99,30,átmeneti amnesztiát"})
    void radioEgyNapszakotFogyasztEsMindenReggelEnyhulAVeszely(int dobas, int enyhules, String hir) {
        JatekVezerlo j = new JatekVezerlo(szakmak, adottDobas(dobas));
        assertEquals(7, j.allapot().veszely());
        j.allapot().veszelytModosit(40);
        String adas = j.radiozik();
        assertTrue(adas.contains(hir));
        for (Csoporttag tag : j.allapot().tagok()) {
            assertEquals(enyhules == 30 ? 100 : 80, tag.eletero());
        }
        assertEquals(47 - enyhules, j.allapot().veszely());
        assertEquals(Napszak.DELUTAN, j.napszak());
        j.pihen(); j.pihen(); j.vacsora(Set.of());
        assertEquals(44 - enyhules, j.allapot().veszely());
        j.allapot().veszelytModosit(3 - j.allapot().veszely());
        assertTrue(j.radiozik().contains("Veszély: 3 → 0/100."));
        assertEquals(0, j.allapot().veszely());
    }

    @Test
    void amnesztiaIdejenCsakATaborbanMaradtakGyogyulnak() {
        var jatek = new JatekVezerlo(szakmak, adottDobas(85));
        var allapot = jatek.allapot();
        var tagok = allapot.tagok();
        var halott = tagok.get(2);
        var tavozo = tagok.get(3);
        while (halott.eletbenVan()) allapot.laz(halott);
        allapot.moraltModosit(-47);
        allapot.estiElszamolas(Set.of(tagok.get(0), tagok.get(1)));
        allapot.moraltModosit(-1);
        assertFalse(tavozo.csapatbanVan());
        int gyogyszer = allapot.gyogyszer();
        jatek.radiozik();
        assertEquals(List.of(100, 100, 0, 80), tagok.stream().map(Csoporttag::eletero).toList());
        assertEquals(0, tagok.get(0).serultNapok());
        assertEquals(0, tagok.get(1).serultNapok());
        assertEquals(2, allapot.csapatLetszama());
        assertEquals(gyogyszer, allapot.gyogyszer());
    }
}
