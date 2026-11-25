package hu.mecsek.felulet;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import hu.mecsek.tarolas.RanglistaTarolo;
import hu.mecsek.modell.Eredmeny;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Scanner;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class KonzolMenuTest {
    @TempDir Path mappa;
    private static final String HAT_VAROSI_UT = "3\n2\n".repeat(3) + "1\n".repeat(4) + "3\n2\n".repeat(3);
    private String menet(String parancsok) {
        var szoveg = new ByteArrayOutputStream();
        try (var bemenet = new Scanner(parancsok);
             var kimenet = new PrintStream(szoveg, true, StandardCharsets.UTF_8)) {
            new KonzolMenu(bemenet, kimenet, new RanglistaTarolo(mappa.resolve("lista.tsv")), new java.util.Random(0) {
                @Override public int nextInt(int bound) { return bound - 1; }
            }).indit();
        }
        return szoveg.toString(StandardCharsets.UTF_8);
    }

    @Test
    void atugrasEsHibasValaszUtanIsLehetBeszerezni() {
        String szoveg = menet("x\n1\n2\nx\n1\n2\n3\n1\n2\n0\n2\n1\n0\n1\n0\n");
        assertTrue(szoveg.contains("Elolvasod a bevezetőt?"));
        assertFalse(szoveg.contains("Az asztalon négy bádogbögre áll"));
        assertTrue(szoveg.contains("1. nap – Reggel – Névsor"));
        assertTrue(szoveg.contains("Jóska – Pék (+3 élelem)"));
        assertTrue(szoveg.contains("Élelem: 16"));
        assertTrue(szoveg.contains("Élelem: 19"));
        assertFalse(Files.exists(mappa.resolve("lista.tsv")));
    }

    @Test
    void bevezetoUtanAzElsoReggelKovetkezik() {
        String szoveg = menet("1\n1\n\n2\n2\n2\n2\n3\n2\n0\n1\n0\n");
        int bevezeto = szoveg.indexOf("Az asztalon négy bádogbögre áll");
        assertTrue(bevezeto >= 0);
        assertTrue(szoveg.contains("Pécsről megérkezett: 3 gyógyszer"));
        assertTrue(szoveg.contains("Sérülés esélye fejenként: 20,0%"));
        assertTrue(szoveg.contains("Mindenki sérülés nélkül tért vissza."));
        assertTrue(szoveg.contains("Mai sérülésesély Pécsen: 20,0% fejenként"));
        assertTrue(szoveg.contains("Gyógyszer: 9"));
        assertTrue(szoveg.indexOf("1. nap – Reggel – Névsor") > bevezeto);
    }

    @Test
    void mindenkinekKulonValaszthatoAVacsoraja() {
        String szoveg = menet("1\n2\n1\n1\n1\n1\n5\n1\n1\n2\n1\n1\n1\n0\n1\n0\n");
        assertTrue(szoveg.contains("(Több élelem fogyasztása esetén pozitív bónuszt kap az egyén morálja.)"));
        for (String nev : List.of("Bálint", "Imre", "Feri", "Jóska")) {
            assertTrue(szoveg.contains(nev + " – életerő: 80/100, morál: 56/100."));
        }
        assertTrue(szoveg.contains("Bálint morálja: 56 → 72."));
        assertTrue(szoveg.contains("Imre morálja: 56 → 54."));
        assertTrue(szoveg.contains("2. nap – Reggel"));
    }

    @Test
    void teljesMenetekUtanUjrainditvaIsOlvashatoARanglista() throws Exception {
        String inditas = "1\n2\n1\n1\n1\n1\n";
        String akciok = "2\n1\n1\n1\n";
        String gyozelem = menet(inditas + akciok + "2\n".repeat(4)
                + (akciok + "1\n".repeat(4)).repeat(9) + "0\n");
        assertTrue(gyozelem.contains("A tizedik estét 4 ember érte meg"));
        String vereseg = menet(inditas + HAT_VAROSI_UT + "0\n");
        assertTrue(vereseg.contains("A csoportot elfogták"));
        assertTrue(vereseg.contains("Lezárt napok: 1 | Csapatban: 4"));
        assertEquals(3, Files.readAllLines(mappa.resolve("lista.tsv")).size());
        String ranglista = menet("2\n0\n");
        assertTrue(ranglista.indexOf("Győzelem") >= 0);
        assertTrue(ranglista.indexOf("Vereség") > ranglista.indexOf("Győzelem"));
    }

    @Test
    void aTizenegyedikMenetSajatEredmenyeIsLatszikDeCsakTizHelyezettVan() throws Exception {
        Path fajl = mappa.resolve("lista.tsv");
        var tarolo = new RanglistaTarolo(fajl);
        for (int i = 0; i < 10; i++) tarolo.ment(new Eredmeny(true, 10, 4, i, 1, 2));
        String kijelzo = menet("1\n2\n3\n3\n3\n3\n" + HAT_VAROSI_UT + "0\n");
        assertTrue(kijelzo.contains("Lezárt napok: 1 | Csapatban: 4"));
        assertEquals(10, kijelzo.lines().filter(s -> s.strip().matches("[0-9]+\\s+Győzelem.*")).count());
        assertFalse(kijelzo.lines().anyMatch(s -> s.strip().matches("11\\s+Vereség.*")));
        assertEquals(11, tarolo.olvas().sorok().size());
    }

    @Test
    void menthetetlenFajlnalIsMegjelenikAzEredmeny() throws Exception {
        Files.createDirectory(mappa.resolve("lista.tsv"));
        String kijelzo = menet("1\n2\n3\n3\n3\n3\n" + HAT_VAROSI_UT + "0\n");
        assertTrue(kijelzo.contains("Lezárt napok: 1 | Csapatban: 4"));
        assertTrue(kijelzo.contains("Az eredmény mentése sikertelen"));
    }
}
