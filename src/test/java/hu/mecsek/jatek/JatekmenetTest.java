package hu.mecsek.jatek;

import hu.mecsek.modell.*;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import static hu.mecsek.modell.Foglalkozas.PEK;
import static org.junit.jupiter.api.Assertions.*;

class JatekmenetTest {
    private final List<Foglalkozas> szakmak = List.of(PEK, PEK, PEK, PEK);

    @Test
    void hianyzoAdagonkentMindenEloOtEleterotVeszit() {
        JatekAllapot a = new JatekAllapot(szakmak);
        a.elelmetLevon(a.elelem() - 2);
        a.estiElszamolas(Set.of());
        assertEquals(0, a.elelem());
        assertEquals(48, a.atlagMoral());
        assertTrue(a.tagok().stream().allMatch(t -> t.eletero() == 70));
        Csoporttag sandor = a.tagok().get(2);
        for (int i = 0; i < 7; i++) a.laz(sandor);
        assertFalse(sandor.eletbenVan());
        assertFalse(a.kezelhetoTagok().contains(sandor));
        assertThrows(IllegalArgumentException.class, () -> a.kezel(sandor));
        assertEquals(2, a.gyogyszer());
        a.estiElszamolas(Set.of());
        assertEquals(55, a.tagok().get(0).eletero());
        assertEquals(0, sandor.eletero());
    }

    @Test
    void beteglistaStabilEsGyogyszerhianyNemVisziTovabbANapot() {
        JatekVezerlo j = new JatekVezerlo(szakmak, new Random(1));
        JatekAllapot a = j.allapot();
        Csoporttag sandor = a.tagok().get(2);
        a.laz(sandor);
        assertEquals(List.of(sandor, a.tagok().get(0), a.tagok().get(1), a.tagok().get(3)), a.kezelhetoTagok());
        j.kezel(sandor);
        assertEquals(95, sandor.eletero());
        j.kezel(sandor);
        assertEquals(100, sandor.eletero());
        assertThrows(NincsGyogyszerException.class, () -> j.kezel(a.tagok().get(0)));
        assertEquals(Napszak.ESTE, j.napszak());
        assertEquals(1, j.nap());
        assertEquals(80, a.tagok().get(0).eletero());
        assertEquals(0, a.gyogyszer());
    }

    @Test
    void tizReggelHarmincAkcioEsNegyKulonbozoEsemeny() {
        for (int mag = 0; mag < 40; mag++) {
            JatekVezerlo j = new JatekVezerlo(szakmak, new Random(mag));
            Set<String> cimek = new HashSet<>();
            Set<String> reggelek = new HashSet<>();
            int kedvezo = 0;
            for (int nap = 1; nap <= 10; nap++) {
                assertEquals(nap, j.nap());
                assertEquals(Napszak.REGGEL, j.napszak());
                assertTrue(reggelek.add(j.jelenet().cim()));
                assertEquals(nap > 1, j.reggeliHatas().contains("A veszély"));
                String reggel = j.beszerzes(new HelyiBeszerzes(), Eroforras.ELELEM);
                boolean esemenynap = List.of(2, 4, 6, 8).contains(nap);
                assertEquals(esemenynap, reggel.contains("Esemény – "));
                if (esemenynap) {
                    String cim = reggel.lines().filter(s -> s.startsWith("Esemény – ")).findFirst().orElseThrow();
                    assertTrue(cimek.add(cim));
                    if (Set.of("Esemény – Ráncos almák", "Esemény – A kabátbélés",
                            "Esemény – A lámpa", "Esemény – A hiányzó strófa").contains(cim)) kedvezo++;
                }
                assertEquals(Napszak.DELUTAN, j.napszak());
                assertFalse(j.pihen().contains("Esemény"));
                assertEquals(Napszak.ESTE, j.napszak());
                assertFalse(j.vege());
                j.pihen();
                assertEquals(Napszak.VACSORA, j.napszak());
                j.vacsora(nap == 1 ? Set.copyOf(j.allapot().tagok()) : Set.of());
            }
            assertEquals(4, cimek.size());
            assertEquals(2, kedvezo);
            assertTrue(j.eredmeny().gyozelem());
            assertEquals(4, j.eredmeny().elok());
            assertThrows(IllegalStateException.class, j::pihen);
        }
    }

    @Test
    void tizedikEstiEhhalalMegeloziAGyozelmet() {
        JatekVezerlo j = new JatekVezerlo(szakmak, new Random(3));
        for (int nap = 1; nap <= 10; nap++) {
            j.beszerzes(new HelyiBeszerzes(), Eroforras.ELELEM);
            j.pihen();
            if (nap == 10) {
                JatekAllapot a = j.allapot();
                a.elelmetLevon(a.elelem());
                for (Csoporttag tag : a.tagok()) {
                    while (tag.eletero() > 20) a.laz(tag);
                }
            }
            j.pihen();
            j.vacsora(Set.of());
        }
        assertFalse(j.eredmeny().gyozelem());
        assertEquals(10, j.eredmeny().befejezettNapok());
        assertEquals(0, j.eredmeny().elok());
    }

    @Test
    void harmadikReggelEsMoralHatarai() {
        JatekAllapot a = new JatekAllapot(szakmak);
        a.elelmetLevon(a.elelem() - 1);
        assertEquals("Élelem: 1 → 0 adag.", Esemenyek.jelenet(3).alkalmaz(a));
        a.moraltModosit(47);
        Esemenyek.jelenet(5).alkalmaz(a);
        assertEquals(100, a.atlagMoral());
        a.moraltModosit(-97);
        Esemenyek.jelenet(7).alkalmaz(a);
        assertEquals(0, a.csapatLetszama());
        a = new JatekAllapot(szakmak);
        a.elelmetLevon(a.elelem());
        a.moraltModosit(-11);
        HelyiBeszerzes helyi = new HelyiBeszerzes();
        helyi.beszerez(a, Eroforras.ELELEM, new Random(1));
        a.moraltModosit(1);
        helyi.beszerez(a, Eroforras.ELELEM, new Random(1));
        assertEquals(5, a.elelem());
    }
}
