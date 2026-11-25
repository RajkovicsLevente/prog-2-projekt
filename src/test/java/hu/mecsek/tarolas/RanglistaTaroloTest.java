package hu.mecsek.tarolas;

import hu.mecsek.modell.Eredmeny;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RanglistaTaroloTest {
    @TempDir Path mappa;

    @Test
    void hianyzoFajlUresMajdUjraolvasvaStabilRangsor() throws IOException {
        Path fajl = mappa.resolve("data/ranglista.tsv");
        var tarolo = new RanglistaTarolo(fajl);
        assertTrue(tarolo.olvas().sorok().isEmpty());
        assertFalse(Files.exists(fajl));
        var rovid = new Eredmeny(false, 1, 4, 6, 0, 0);
        var hosszu = new Eredmeny(false, 3, 2, 1, 1, 1);
        var gyoztes = new Eredmeny(true, 10, 4, 2, 3, 2);
        var holtverseny = new Eredmeny(true, 10, 4, 20, 3, 2);
        var harman = new Eredmeny(true, 10, 3, 3, 3, 1);
        tarolo.ment(rovid);
        tarolo.ment(hosszu);
        tarolo.ment(harman);
        tarolo.ment(gyoztes);
        Files.writeString(fajl, "hibás sor", java.nio.file.StandardOpenOption.APPEND);
        tarolo.ment(holtverseny);
        String elotte = Files.readString(fajl);
        var lista = new RanglistaTarolo(fajl).olvas();
        assertEquals(List.of(gyoztes, holtverseny, harman, hosszu, rovid), lista.sorok());
        assertEquals(1, lista.hibasSorok());
        assertEquals(elotte, Files.readString(fajl));
    }

    @Test
    void ervenytelenSorokKimaradnak() throws IOException {
        Path fajl = mappa.resolve("lista.tsv");
        Files.writeString(fajl, "GYOZELEM\t8\t2\t0\t0\t0\nVERESEG\t0\t4\t-1\t0\t0\n"
                + "ISMERETLEN\t0\t0\t0\t0\t0\nVERESEG\t0\t4\t0\t0\t0\n");
        var lista = new RanglistaTarolo(fajl).olvas();
        assertEquals(3, lista.hibasSorok());
        assertEquals(1, lista.sorok().size());
    }
}
