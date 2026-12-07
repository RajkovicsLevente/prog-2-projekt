# Mecseki Láthatatlanok

Magyar nyelvű, konzolos történelmi túlélőjáték Java 17-hez. A játékos négy férfi készleteiről dönt az 1956. novemberi Mecsekben.

## Egy menet

A tizedik vacsora után legalább egy embernek a táborban kell maradnia. Ha a veszély eléri a 100-at, a csapatot elfogják. Ferenc, József, Sándor és Ottó kezdetben fejenként 80 életerővel és 50 morállal rendelkezik. Mindegyiküknek te választasz foglalkozást. A közös kezdőkészlet 10 adag élelem, 2 adag gyógyszer és 2 egység felszerelés. Minden pék további 3 adag élelmet, minden ápoló 1 adag gyógyszert, minden szerelő 1 egység felszerelést hoz.

Reggel, délután és este egy-egy akciót választhatsz.

| Akció | Hatás |
|---|---|
| Pihenés | Minden táborban maradt társ 3 morálpontot nyer, legfeljebb 100-ig. |
| Helyi beszerzés | Biztonságos úton 3 adag élelmet, 1 adag gyógyszert vagy 1 egység felszerelést hozhattok. Ha az átlagos morál 40 alá esik, csak 2 adag élelem jut. |
| Pécsi beszerzőút | Felszerelés nélkül 6 adag élelmet, 2 adag gyógyszert vagy 2 egység felszerelést hozhattok haza. Ha van felszerelésetek, sikeres úton 1 egység elfogy, cserébe 8 adag élelmet, 3 adag gyógyszert vagy 3 egység felszerelést tudtok hazahozni. |
| Gyógyítás | Egy adag gyógyszer egy társ életerejét legfeljebb 25 ponttal növeli, maximum 100-ig. A listában a legsérültebb társ áll elöl. |
| Rádióhallgatás | A helyreigazítás 10 ponttal (15%), a postás és az orvos híre 13 ponttal (egyenként 35%), az átmeneti amnesztia 30 ponttal (15%) csökkenti a veszélyt. Az amnesztia idején a pécsi kórházban minden táborban maradt társ 100 életerőre gyógyul, gyógyszer felhasználása nélkül. A veszély legalacsonyabb értéke 0. A játék 10 pontos veszéllyel indul. A második naptól reggelente 3 ponttal csökken a veszély, amíg el nem éri a nullát. |

**A pécsi út.** A menü a készletek előtt egyszer mutatja az aktuális fejenkénti sérülési esélyt. Minden résztvevő külön megsérülhet, egy sérülés 20 életerőpontba kerül. Az esély kezdetben 20%, a második naptól reggelente 4,5 százalékponttal nő. Minden halál vagy végleges távozás 10 százalékponttal csökkenti a következő útra érvényes esélyt. Ha senki sem tér vissza, a tábor nem kap utánpótlást.

Élelemért vagy gyógyszerért indulva a veszély 18 ponttal nőne, legfeljebb 100-ig. Az utak 45%-ában hasznos hírt hallotok, amely legfeljebb 10 pontot levon ebből a növekedésből. Felszerelésért indulva 70% eséllyel 18, 30% eséllyel 38 ponttal nő a veszély. Az akciómenüben már a pécsi út kiválasztása előtt látható a három lehetséges hozam. Az út részleteinél a játék minden kimenetelhez kiírja a tényleges növekedést és a várható veszélyszintet.

**A táborban.** Minden reggel egy füzetbejegyzéssel indul. A négy társ aktuális állapota reggel, délután, este és vacsora előtt is látható. A 2., 4., 6. és 8. napon a reggeli döntés után egy-egy esemény történik, a teljes menet során két kedvező és két kedvezőtlen. Vacsorára fejenként egy adag étel kell. Minden hiányzó adag miatt minden jelen lévő társ 5 életerőpontot veszít. Ha marad étel az alapadagokon felül, egy-egy társnak adhatsz pótadagot, ami 18 morálpontot ér. Aki egymás után több estét tölt sérülten, az első este 2, a másodikon 4, a harmadikon 6 morálpontot veszít, és így tovább. Teljes gyógyuláskor a sorozat véget ér. Nulla életerőnél a társ meghal. Nulla morálnál elhagyja a tábort, és 25 ponttal növeli a veszélyt.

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

**Próbamenet.** Válaszd az **1. Új játék** pontot, a **2. Tovább a foglalkozásokhoz** lehetőséget, majd sorban a pék, ápoló, szerelő és pék szakmákat. Az első reggelen válaszd a **2. Helyi beszerzés** akciót, majd az **[1] 3 adag élelem** lehetőséget. Az élelem 16-ról 19-re nő, a veszély 10 marad. Délután egy kezeléssel már teljesen felépülhet az egyik társ. Este a vacsoránál hasonlítsd össze a sérült és az egészséges tag morálváltozását. Az akciómenüben a **0** gombbal, majd megerősítéssel hagyhatod félbe a menetet.

## Felépítés

A `modell` csomag őrzi a névsort és a készleteket. A `jatek` csomagban a `JatekVezerlo` közös `BeszerzesiStrategia` típuson keresztül futtatja a választott beszerzést. A `HelyiBeszerzes` egy kiválasztott készletet növel, élelemnél a morált is figyelembe veszi. A `PecsiBeszerzout` a választott cél, a veszély és a rendelkezésre álló felszerelés alapján számol. A **Strategy** minta révén ez a két szabály a vezérlőtől és a konzol beolvasási kódjától függetlenül tesztelhető. A felület a `felulet` csomagban van.

[A Strategy minta osztálydiagramja és működése egy játékpéldán](docs/design-pattern.md)

[A játék algoritmusai lépésről lépésre, folyamatábrákkal és egy végigjátszható bemutatóval](docs/algoritmusok.md)

## Ranglista

A lezárt győzelmek és vereségek a munkakönyvtárhoz képest a `data/ranglista.tsv` fájlba kerülnek. Az IntelliJ-ben és a terminálban is a projekt gyökeréből indítsd a játékot, hogy ugyanazt a listát lásd. A ranglista a győzelmekkel kezdődik, majd a teljesített napok és a csapatban maradt tagok száma dönt. Azonos helyezésnél a korábbi bejegyzés kerül előrébb. A fájl minden eredményt őriz, a menü az első tízet mutatja. A félbehagyott menet kimarad. A játék jelzi a hibás adatsorokat és az írási hibákat.

## Tervezés

A modell saját kivétellel jelzi a gyógyszerhiányt. A csoporttagokat generikus listában tárolja, az események ismétlődését a menetenkénti eseménykészlet megakadályozza. A feladatlista és a részletes játékszabályok a [projekttervben](PROJEKTTERV.md), a jelenlegi osztálydiagram és a felhasználói történetek a [tervezési dokumentumban](docs/tervezes.md) találhatók.
