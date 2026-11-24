package hu.mecsek.felulet;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

class KonzolMenuTest {
    private String menet(String parancsok) {
        var szoveg = new ByteArrayOutputStream();
        try (var bemenet = new Scanner(parancsok);
             var kimenet = new PrintStream(szoveg, true, StandardCharsets.UTF_8)) {
            new KonzolMenu(bemenet, kimenet).indit();
        }
        return szoveg.toString(StandardCharsets.UTF_8);
    }

    @Test
    void atugrasEsHibasValaszUtanIsLehetBeszerezni() {
        String szoveg = menet("x\n1\n2\nx\n1\n2\n3\n1\n3\n1\n1\n2\n0\n");
        assertTrue(szoveg.contains("Elolvasod a bevezetőt?"));
        assertFalse(szoveg.contains("Az asztalon négy bádogbögre áll"));
        assertTrue(szoveg.contains("1. nap – Reggel – Névsor"));
        assertTrue(szoveg.contains("Jóska – Pék (+3 élelem)"));
        assertTrue(szoveg.contains("Élelem: 16"));
        assertTrue(szoveg.contains("Élelem: 21"));
    }

    @Test
    void bevezetoUtanAzElsoReggelKovetkezik() {
        String szoveg = menet("1\n1\n\n2\n2\n2\n2\n2\n3\n0\n");
        int bevezeto = szoveg.indexOf("Az asztalon négy bádogbögre áll");
        assertTrue(bevezeto >= 0);
        assertTrue(szoveg.contains("Pécsről megérkezett: 3 gyógyszer"));
        assertTrue(szoveg.contains("Gyógyszer: 9"));
        assertTrue(szoveg.indexOf("1. nap – Reggel – Névsor") > bevezeto);
    }
}
