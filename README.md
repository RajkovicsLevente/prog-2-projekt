# Mecseki Láthatatlanok

Magyar nyelvű, konzolos történelmi túlélőjáték Java 17-hez. A játékos négy férfi készleteiről dönt az 1956. novemberi Mecsekben.

## Egy menet

A cél, hogy a tizedik estét legalább egy ember megérje, és a veszély 100 alatt maradjon. Induláskor négy foglalkozást választasz. Az alap 10 élelem, 2 gyógyszer és 2 felszerelés. A pék +3 élelmet, az ápoló +1 gyógyszert, a szerelő +1 felszerelést hoz. A bónuszok összeadódnak.

Reggel, délután és este egy-egy akcióra van idő. Pihenéssel 8 morált nyersz. Beszerzésnél kiválaszthatod az erőforrást, és előre látod a hozamot és az út költségét. Egy adag gyógyszer egy élő társ életerejét legfeljebb 25-tel javítja. A beteglistán a legsürgősebb eset áll legfelül.

Minden reggel egy füzetbejegyzéssel indul. A 2., 4., 6. és 8. nap reggeli akciója után összesen két kedvező és két kedvezőtlen esemény történik. Este minden élő tagnak egy adag étel kell. Hiányzó adagonként minden élő tag 5 életerőt veszít, és a morál minden este 3-mal csökken. A 0 életerő végleges kiesés.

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

**Próbamenet:** válaszd az **1. Új játék** pontot, a **2. Tovább a foglalkozásokhoz** lehetőséget, majd sorban a pék, ápoló, szerelő és pék szakmákat. Az első reggelen válaszd a **2. Helyi beszerzés** akciót, majd az **1. élelem** célt. Az élelem 16-ról 21-re nő, a veszély 10 marad. Egy egyszerű győzelmi próba során minden reggel ezt a beszerzést választod, délután és este pedig pihensz. Az ötödik pécsi út elfogással jár. Menet közben a **0** és a megerősítés félbehagyja a játékot.

## Felépítés

A `modell` csomag őrzi a névsort és a készleteket. A `jatek` csomagban a `JatekVezerlo` közös `BeszerzesiStrategia` típuson keresztül futtatja a választott beszerzést. A `HelyiBeszerzes` egy kiválasztott készletet növel, élelemnél a morált is figyelembe veszi. A `PecsiBeszerzout` a választott cél, a veszély és a rendelkezésre álló felszerelés alapján számol. A **Strategy** minta révén ez a két szabály a vezérlőtől és a konzol beolvasási kódjától függetlenül tesztelhető. A felület a `felulet` csomagban van.

## Ranglista

A lezárt győzelmek és vereségek a munkakönyvtárhoz képest a `data/ranglista.tsv` fájlba kerülnek. Az IntelliJ-ben és a terminálban is a projekt gyökeréből indítsd a játékot, hogy ugyanazt a listát lásd. A ranglista a győzelmekkel kezdődik, majd a teljesített napok és az élő tagok száma dönt. Azonos helyezésnél a korábbi bejegyzés kerül előrébb. A fájl minden eredményt őriz, a menü az első tízet mutatja. A félbehagyott menet kimarad. A játék jelzi a hibás adatsorokat és az írási hibákat.

## Tervezés

A modell saját kivétellel jelzi a gyógyszerhiányt. A csoporttagokat generikus listában tárolja, az események ismétlődését a menetenkénti eseménykészlet megakadályozza. A feladatlista és a részletes játékszabályok a [projekttervben](PROJEKTTERV.md), a jelenlegi osztálydiagram és a felhasználói történetek a [tervezési dokumentumban](docs/tervezes.md) találhatók.
