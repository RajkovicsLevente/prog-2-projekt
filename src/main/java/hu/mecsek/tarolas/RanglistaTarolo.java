package hu.mecsek.tarolas;

import hu.mecsek.modell.Eredmeny;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.ByteBuffer;
import java.nio.channels.Channels;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static java.nio.file.StandardOpenOption.*;

public final class RanglistaTarolo {
    private static final String FEJLEC = "eredmeny\tbefejezett_napok\teletben_maradt\telelem\tgyogyszer\tfelszereles";
    private final Path fajl;

    public RanglistaTarolo(Path fajl) {
        this.fajl = fajl.toAbsolutePath();
    }

    public record Ranglista(List<Eredmeny> sorok, int hibasSorok) {}

    public Ranglista olvas() throws IOException {
        List<Eredmeny> sorok = new ArrayList<>();
        int hibas = 0;
        try (FileChannel csatorna = FileChannel.open(fajl, READ);
             BufferedReader olvaso = new BufferedReader(
                     new InputStreamReader(Channels.newInputStream(csatorna), StandardCharsets.UTF_8));
             FileLock zar = csatorna.lock(0, Long.MAX_VALUE, true)) {
            String sor = olvaso.readLine();
            if (FEJLEC.equals(sor)) sor = olvaso.readLine();
            while (sor != null) {
                try {
                    sorok.add(ertelmez(sor));
                } catch (IllegalArgumentException hiba) {
                    hibas++;
                }
                sor = olvaso.readLine();
            }
        } catch (NoSuchFileException hianyzik) {
            return new Ranglista(List.of(), 0);
        }
        sorok.sort(Eredmeny.RANGSOR);
        return new Ranglista(List.copyOf(sorok), hibas);
    }

    private static Eredmeny ertelmez(String sor) {
        String[] mezok = sor.split("\t", -1);
        if (mezok.length != 6) throw new IllegalArgumentException("Hibás oszlopszám.");
        boolean gyozelem = switch (mezok[0]) {
            case "GYOZELEM" -> true;
            case "VERESEG" -> false;
            default -> throw new IllegalArgumentException("Ismeretlen kimenetel.");
        };
        return new Eredmeny(gyozelem, Integer.parseInt(mezok[1]), Integer.parseInt(mezok[2]),
                Integer.parseInt(mezok[3]), Integer.parseInt(mezok[4]), Integer.parseInt(mezok[5]));
    }

    public void ment(Eredmeny e) throws IOException {
        Files.createDirectories(fajl.getParent());
        String sor = "%s\t%d\t%d\t%d\t%d\t%d\n".formatted(e.gyozelem() ? "GYOZELEM" : "VERESEG",
                e.befejezettNapok(), e.elok(), e.elelem(), e.gyogyszer(), e.felszereles());
        try (FileChannel csatorna = FileChannel.open(fajl, CREATE, READ, WRITE);
             FileLock zar = csatorna.lock()) {
            long veg = csatorna.size();
            if (veg == 0) {
                sor = FEJLEC + "\n" + sor;
            } else {
                ByteBuffer utolso = ByteBuffer.allocate(1);
                csatorna.read(utolso, veg - 1);
                if (utolso.get(0) != '\n') sor = "\n" + sor;
            }
            csatorna.position(veg);
            ByteBuffer adat = StandardCharsets.UTF_8.encode(sor);
            try {
                while (adat.hasRemaining()) csatorna.write(adat);
                csatorna.force(true);
            } catch (IOException hiba) {
                csatorna.truncate(veg);
                throw hiba;
            }
        }
    }
}
