# Mecseki Láthatatlanok

Magyar nyelvű, konzolos történelmi túlélőjáték Java 17-hez. A játékos négy férfi készleteiről dönt az 1956. novemberi Mecsekben.

## Egy menet

A cél, hogy a tizedik estére legalább egy ember a csapatban maradjon, és a veszély 100 alatt maradjon. Induláskor négy foglalkozást választasz. Az alap 10 élelem, 2 gyógyszer és 2 felszerelés. A pék +3 élelmet, az ápoló +1 gyógyszert, a szerelő +1 felszerelést hoz. A bónuszok összeadódnak.

Mindenki 80 életerővel és 50 morállal indul. Reggel, délután és este egy-egy akcióra van idő. Pihenéssel minden jelen lévő társ 3 morált nyer. A helyi élelembeszerzés 3 adagot hoz, 40 alatti csapatátlagnál 2-t. Beszerzésnél kiválaszthatod az erőforrást, és előre látod a hozamot és az út költségét. Egy adag gyógyszer egy élő társ életerejét legfeljebb 25-tel javítja. A beteglistán a legsürgősebb eset áll legfelül.

Minden reggel egy füzetbejegyzéssel indul. A 2., 4., 6. és 8. nap reggeli akciója után összesen két kedvező és két kedvezőtlen esemény történik. Vacsorához minden jelen lévő társ egy alapadagot igényel. A szabad készletből név szerint adhatsz még egy adagot (+18 egyéni morál). Hiányzó alapadagonként minden jelen lévő tag 5 életerőt veszít. Az első sérülten töltött este 2, a második 4, a harmadik 6 morálpontba kerül, és így tovább. A teljes gyógyulás újraindítja a számlálót. Nulla életerőnél a tag meghal, nulla morálnál végleg elhagyja a csapatot és feladja a társait (+25 veszély).

Minden reggel 3 ponttal csökken a veszély. Az ötödik akció a rádiós információszerzés, amely egy napszakba kerül, és azonos eséllyel 4, 8, 12 vagy 16 pontot von le. Pécsen a felszerelés beszerzése 70% eséllyel +18, 30% eséllyel +36 veszéllyel jár. Élelemért vagy gyógyszerért indulva az alap +18, de 45% eséllyel pletykát hallotok. Ekkor legfeljebb 10 pontot enged az út tényleges veszélynövekedéséből. Az elfogásról az így kapott végső érték dönt.

Pécsen minden jelen lévő társnál külön sorsoljuk a sérülést. Egy sérülés 20 életerőbe kerül. Az első napon fejenként 20% az esély. A második naptól minden reggel egyszer 4,5 százalékponttal nő, függetlenül az utak számától. Minden halál vagy végleges távozás azonnal 10 százalékponttal csökkenti az aktuális esélyt, a táborban is. Ha az első nap reggeli útján meghal egy társ, a többieknél arra az útra még a 20% érvényes. Egy újabb úton aznap már 10%, másnap reggel pedig 14,5% a sérülés esélye.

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

**Próbamenet.** Válaszd az **1. Új játék** pontot, a **2. Tovább a foglalkozásokhoz** lehetőséget, majd sorban a pék, ápoló, szerelő és pék szakmákat. Az első reggelen válaszd a **2. Helyi beszerzés** akciót, majd az **1. élelem** célt. Az élelem 16-ról 19-re nő, a veszély 7 marad. Délután egy kezeléssel már teljesen felépülhet az egyik társ. Este a vacsoránál hasonlítsd össze a sérült és az egészséges tag morálváltozását. Menet közben a **0** és a megerősítés félbehagyja a játékot.

## Felépítés

A `modell` csomag őrzi a névsort és a készleteket. A `jatek` csomagban a `JatekVezerlo` közös `BeszerzesiStrategia` típuson keresztül futtatja a választott beszerzést. A `HelyiBeszerzes` egy kiválasztott készletet növel, élelemnél a morált is figyelembe veszi. A `PecsiBeszerzout` a választott cél, a veszély és a rendelkezésre álló felszerelés alapján számol. A **Strategy** minta révén ez a két szabály a vezérlőtől és a konzol beolvasási kódjától függetlenül tesztelhető. A felület a `felulet` csomagban van.

## Ranglista

A lezárt győzelmek és vereségek a munkakönyvtárhoz képest a `data/ranglista.tsv` fájlba kerülnek. Az IntelliJ-ben és a terminálban is a projekt gyökeréből indítsd a játékot, hogy ugyanazt a listát lásd. A ranglista a győzelmekkel kezdődik, majd a teljesített napok és a csapatban maradt tagok száma dönt. Azonos helyezésnél a korábbi bejegyzés kerül előrébb. A fájl minden eredményt őriz, a menü az első tízet mutatja. A félbehagyott menet kimarad. A játék jelzi a hibás adatsorokat és az írási hibákat.

## Tervezés

A modell saját kivétellel jelzi a gyógyszerhiányt. A csoporttagokat generikus listában tárolja, az események ismétlődését a menetenkénti eseménykészlet megakadályozza. A feladatlista és a részletes játékszabályok a [projekttervben](PROJEKTTERV.md), a jelenlegi osztálydiagram és a felhasználói történetek a [tervezési dokumentumban](docs/tervezes.md) találhatók.
