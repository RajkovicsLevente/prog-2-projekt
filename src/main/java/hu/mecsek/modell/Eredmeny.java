package hu.mecsek.modell;

import java.util.Comparator;

public record Eredmeny(boolean gyozelem, int befejezettNapok, int elok, int elelem, int gyogyszer, int felszereles) {
    public static final Comparator<Eredmeny> RANGSOR = Comparator.comparing(Eredmeny::gyozelem)
            .thenComparingInt(Eredmeny::befejezettNapok).thenComparingInt(Eredmeny::elok).reversed();

    public Eredmeny {
        if (befejezettNapok < 0 || befejezettNapok > 10 || elok < 0 || elok > 4
                || elelem < 0 || gyogyszer < 0 || felszereles < 0
                || (gyozelem && (befejezettNapok != 10 || elok == 0))) {
            throw new IllegalArgumentException("Érvénytelen végeredmény.");
        }
    }
}
