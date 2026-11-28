package hu.mecsek;

import hu.mecsek.felulet.KonzolMenu;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        try (Scanner bemenet = new Scanner(System.in)) {
            new KonzolMenu(bemenet, System.out).indit();
        }
    }
}



