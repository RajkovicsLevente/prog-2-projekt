# Mecseki Láthatatlanok

Magyar nyelvű, konzolos történelmi túlélőjáték Java 17-hez. A játékos négy férfi készleteiről dönt az 1956. novemberi Mecsekben.

## Az első mérföldkő

A főmenüből elolvasható a szabályzat és elindítható az első reggel. A bevezető átugorható. A játékos Bálintnak, Imrének, Ferinek és Jóskának külön-külön szakmát választ. A közös alapkészlet 10 élelem, 2 gyógyszer és 2 felszerelés. Minden pék +3 élelmet, minden ápoló +1 gyógyszert, minden szerelő +1 felszerelést ad hozzá egyszer, induláskor. Ezután egy választott erőforrás helyi vagy pécsi beszerzése próbálható ki, majd a játék megmutatja az új készleteket és visszatér a főmenübe. Új menetben mindenki a kezdőállapotból indul.

## Megnyitás IntelliJ IDEA-ban

1. A **File → Open** paranccsal válaszd ki a projekt gyökerében lévő **pom.xml** fájlt, és nyisd meg projektként.
2. Állíts be JDK 17-et vagy újabbat a **Project SDK** mezőben. A Maven beállításaiban használható az IntelliJ-hez mellékelt Maven. Az első importhoz internetkapcsolat kell a buildbővítményekhez és a JUnithoz.
3. Nyisd meg a `src/main/java/hu/mecsek/Main.java` fájlt, majd indítsd el a `main` metódust a mellette lévő zöld háromszöggel.

## Fordítás, teszt és indítás parancssorból

JDK 17+ és Maven 3.9+ mellett a projekt gyökerében:

```shell
mvn test
mvn package
java -jar target/mecseki-lathatatlanok-0.1.0-SNAPSHOT.jar
```

**Próbamenet:** válaszd az **1. Új játék** pontot, a **2. Tovább a foglalkozásokhoz** lehetőséget, majd sorban a pék, ápoló, szerelő és pék szakmákat. Válassz élelmet és helyi beszerzést. Az élelem 16-ról 21-re nő, a veszély 10 marad. A főmenüben a **0** zárja be a programot.

## Felépítés

A `modell` csomag őrzi a névsort és a készleteket. A `jatek` csomagban a `JatekVezerlo` közös `BeszerzesiStrategia` típuson keresztül futtatja a választott beszerzést. A `HelyiBeszerzes` egy kiválasztott készletet növel, élelemnél a morált is figyelembe veszi. A `PecsiBeszerzout` a választott cél, a veszély és a rendelkezésre álló felszerelés alapján számol. A **Strategy** minta révén ez a két szabály a vezérlőtől és a konzol beolvasási kódjától függetlenül tesztelhető. A felület a `felulet` csomagban van.

A teljes napszakciklus, az események, a gyógyítás és a tartós ranglista későbbi mérföldkő. A feladatlista és a részletes játékszabályok a [projekttervben](PROJEKTTERV.md), a jelenlegi osztálydiagram és a felhasználói történetek a [tervezési dokumentumban](docs/tervezes.md) találhatók.
