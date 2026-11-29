# Mecseki Láthatatlanok

**Megvalósítási terv az IntelliJ IDEA-ban készülő Prog 2 beadandóhoz.** Ez a fájl tartalmazza az első kiadás játékszabályait, a kiírandó magyar szövegeket, az osztályok feladatait és az átvételi feltételeket. A kezdőértékek és a számszerű hatások első, játszható beállítások. A november 27-i próba során módosíthatók.

## 1. Játékötlet és keretek

Egyjátékos, magyar nyelvű, konzolos túlélőjáték. A játékos négy férfi közös készleteiről és ellátásáról dönt az 1956. novemberi Mecsekben. Tíz napon át minden reggel, délután és este egyetlen akciót választhat. A cél legalább egy emberrel megérni a tizedik nap végét úgy, hogy a veszélyszint végig 100 alatt maradjon. A játékos döntéseinek hosszabb távú következményét a végső névsor és a megmaradt készletek mutatják meg. Egy menet célideje legfeljebb 15 perc, időkorlát nélkül.

A történet történelmi fikció. A közönség már hallott a Mecseki Láthatatlanokról, ezért a nyitány rögtön a négy férfi helyzetét mutatja meg. A szereplők, a találkozások és a füzet bejegyzései kitaláltak. A játék léptéke egy tábor mindennapi élete. A pécsi út eredményét a program rövid szöveggel és játékértékekkel közli.

**A névsor:** Ferencnél van a kockás füzet, a társai József, Sándor és Ottó. Mind a négy tag korábbi foglalkozását a játékos választja meg. Minden pék +3 élelmet, minden ápoló +1 gyógyszert, minden szerelő +1 felszerelést ad egyszer a közös alapkészlethez. A szakmák ismételhetők. A négy férfi azonos szabályok szerint játszik. Személyessé a nevük és a füzetben olvasható emlékeik teszik őket. A pék, az erdész vagy a levelet hozó asszony szöveges mellékszereplők. Minden mechanikát a csoport, a készletek és az eltelt idő ír le.

## 2. Indítás és befejezés

A főmenü sorrendje: **1. Új játék · 2. Ranglista · 3. Játékszabályok · 0. Kilépés**. Az Új játék után legelőször az alábbi kérdés jelenik meg, az expozícióból még egyetlen sor sem látszik.

> Elolvasod a bevezetőt?
>
> 1. Elolvasom  
> 2. Tovább a foglalkozásokhoz

Az **Elolvasom** választás szövege:

> 1956 novembere, Mecsek. Az asztalon négy bádogbögre áll, mellettük egy kockás füzet. Ferenc négy egyforma szeletet vág a kenyérből. „Ma még könnyű számolni” – mondja. Holnap is enni kell.

A bevezetőt követő Enter vagy az átugrás után a négy tag foglalkozásválasztása következik. Ezután jelenik meg az első kötelező jelenet és a bónuszokkal növelt kezdőkészlet.

**A Játékszabályok menüpont összefoglalása**

> Tartsd életben a csoportot tíz napig. Reggel, délután és este egy-egy döntésed van. Minden este egy adag étel kell fejenként. Mindkét úton te választod ki, mit hozzon haza a csapat. A pécsi út nagyobb mennyiséget hoz, de növeli a veszélyt. Gyógyszerrel egy embert kezelhetsz. Pihenéssel javíthatsz a morálon. Ha senki nem marad a csapatban vagy a veszély eléri a 100-at, a játék véget ér.

**Befejezések** (a szögletes zárójelek közötti adatot a program helyettesíti):

- Győzelem: „A tizedik estét [N] ember érte meg. Beírod a számot. Alatta ott vannak a nevek. Kiadtok egy nyugodt sóhajt és megindultok a város felé.” A következő sorban jelenjen meg az életben maradt tagok neve.
- Vereség 100-as veszélynél: „A füzet az asztalon marad. A csoportot elfogták.” A csapatban maradt emberek tényleges száma kerül az eredménybe.
- Vereség, ha mindenki meghalt vagy távozott: „Senki sem maradt a csapatban. A füzet következő lapja üresen marad.”

A zárómondat után következik az eredmény mentése és a ranglista. Idő előtti, önkéntes kilépéshez külön megerősítés kell. Félbehagyott menethez nem készül eredménysor.

## 3. Tíz reggel – a rögzített történet

Minden elért napon pontosan egyszer, reggel, az első választás előtt kell kiírni a megfelelő sort. **Csak a 3., 5. és 7. reggeli jelenet módosít játékértéket.** A többi sor kizárólag elbeszélés. A bejegyzések akkor is megjelennek a történetben, ha szerzőjük időközben meghalt vagy elhagyta a tábort.

| Nap | Cím | A játékosnak megjelenő szöveg | Hatás |
|---|---|---|---|
| 1. | Névsor | Ferenc a füzet első lapjára írja: József, Sándor, Ottó. A saját nevét majdnem elfelejti. A négy név alá odakerül az első dátum. | Nincs. |
| 2. | A villamosjegy | Egy régi napilap második lapjához pécsi villamosjegy tapad. A hátoldalán József kézírása: „Akkor még hazavitt a villamos.” | Nincs. |
| 3. | Az alsó polc | Éjjel beázott a kamra. Az alsó polcon a kétszersült csomagolópapírja a deszkához tapadt. Félreteszitek, ami száraz maradt. | Élelem −2 adag, legalább 0 marad. |
| 4. | A pék receptje | Az öreg pék beköszön. A füzetben meglátja a „vasárnapi leves” feliratot, ceruzát kér, és a recept alá firkantja: „A galuskát kisebbre! Majd hagyjátok megdagadni.” | Nincs. |
| 5. | A kék pulóver | Egy pécsi asszony összehajtott cédulát tesz az asztalra. „Elkészült a kék pulóvered. Anyád.” Az asszony megígérteti veled, hogy 6 nap múlva elmész haza érte. | Morál +8. |
| 6. | Négy szó | A füzet mellett egy kitépett lapot találsz. Nem leszünk soha szabadok. | Nincs. |
| 7. | Az üres hely | Egy fegyvercsempész mára ígért találkozót. A megbeszélt idő elmúlt. A pad üres, reméled, csak megfutamodott. | Morál −8. |
| 8. | Az erdész rajza | Az erdész megáll az ajtóban, és belelapoz a füzetbe. Egy perc múlva ott a névsor mellett egy apró szarvas. „A lába túl hosszú lett” – mondja, de már nem radírozza ki. | Nincs. |
| 9. | Odahaza | Az utolsó előtti lap tetején egy kérdés: „Mit csinálsz először odahaza?” Alatta Sándor régi bejegyzése: „Leveszem a cipőmet, és papucsban bemegyek a fűtött konyhába.” | Nincs. |
| 10. | Az utolsó oldal | A füzet az első lapnál nyílik ki. A névsor alatt egy sor még üres. Este ide kerül, hányan maradtatok. | Nincs. A győzelemről az esti elszámolás dönt. |

## 4. A játék állapota

| Érték | Alapérték a foglalkozások előtt | Szabály |
|---|---:|---|
| Élelem | 10 adag | Egész szám, minimum 0. Esténként minden táborban maradt embernek egy adag kell. |
| Gyógyszer | 2 adag | Egész szám, minimum 0. Egy kezelés egy adagot fogyaszt. |
| Felszerelés | 2 egység | Egész szám, minimum 0. Ha induláskor van felszerelés, egy sikeres pécsi út egy egységet használ el. Ez +2 élelmet vagy +1 gyógyszert, illetve felszerelést tesz hozzá a választott cél hozamához. |
| Egyéni morál | 50 fejenként | 0–100. Nulla morálnál a tag végleg távozik, és egyszer +25 veszélyt okoz. Legalább 40-es csapatátlagnál a helyi út 3 adag élelmet hoz, alatta 2-t. |
| Veszély | 10 | 0–100. Az első reggelen 10 pont. A második naptól reggelente 3 ponttal csökken a veszély, amíg el nem éri a nullát. Az út, a pletyka, a rádió és a távozás szabályait lásd lejjebb. |
| Pécsi sérülés esélye | 20% fejenként az első napon | A 2–10. nap elején egyszer 4,5 százalékponttal nő, az utak számától függetlenül. Minden halál vagy végleges távozás azonnal 10 százalékponttal csökkenti az esélyt, a táborban is. A határok 0 és 100%. Elfogáskor a menet azonnal véget ér. Egyébként minden aktív tag külön dob az út indulásakor érvényes eséllyel. Egy sérülés 20 életerőbe kerül. Ha senki sem tér haza, a csapat nem kapja meg a készletet. |
| Csoport | 4 fő | A létszám a pozitív életerejű és pozitív morálú tagok száma. Tagot nem törlünk a névsorból. |
| Egyéni életerő | 80 fejenként | 0–100. A 0 végleges kiesés. Kezelni az 1–99 közötti életerejű tagokat lehet. |

A változásokat a modell saját metódusai végzik. Minden kijelzett változás a határok alkalmazása utáni tényleges értékből készül. Egy adag megmaradt élelemnél például a harmadik nap üzenete „Élelem: 1 → 0 adag”.

## 5. Egy nap lejátszása

1. Reggel a program kiírja a nap címét és jelenetét, alkalmazza az esetleges hatást, majd megmutatja a készleteket, a tagok állapotát és az esti ételigényt.
2. A játékos választ egy reggeli akciót. Az eredményről rövid visszajelzést kap. Azonnali vereségnél a játék lezárul.
3. A kijelölt napokon most következik egy véletlen esemény. Az esemény és a hatása még a délutáni döntés előtt látszik. Az azonnali vereséget itt is ellenőrizni kell.
4. A játékos délután, majd este is választ egy akciót. Minden napszak elején, a vacsorát is beleértve, látszik a teljes névsor a társak aktuális állapotával, a készlet, az esti ételigény és a veszély. Az akció után ismét azonnal ellenőrizni kell a vereséget.
5. Este a szükséges alapadagok száma a táborban maradt emberek számával egyezik meg. Ha kevés az étel, a csoport egyenlően osztozik. A hiányzó adagok mindegyike **5 életerőpont veszteséget jelent minden táborban maradt tagnak**. Például négy ember és két adag étel esetén a készlet 0 lesz, és fejenként 10 életerő fogy. Az esti akció után név szerint megkérdezzük a csapatban maradt tagok adagját. Dupla adagra csak az alapadagokon felüli szabad étel költhető (+18 egyéni morál). A sérülten befejezett egymást követő napok száma esténként 2-vel szorozva adja az egyéni levonást. Teljes gyógyuláskor a számláló azonnal nullázódik. A vacsora bónuszát és levonását egyszerre kell elszámolni. A nulla morálú tag a névsorban marad, de már nem eszik, nem gyógyítható és nem számít bele a ranglista létszámába.
6. Az esti elszámolás végével a befejezett napok száma eggyel nő. Ha mindenki kiesett, vereség következik. Ha ez a tizedik lezárt nap, van aktív tag és a veszély 100 alatti, győzelem következik. Egyébként kezdődik az új nap. A tizedik esti akció után, de az elszámolás előtt bekövetkező elfogás így 9 befejezett napot ér.

### Az öt akció

| Választás | Hatás | Példa a visszajelzésre |
|---|---|---|
| 1. Pihenés | Minden jelen lévő tag +3 morált nyer, legfeljebb 100-ig. | „Ferenc morálja: 35 → 38.” |
| 2. Helyi beszerzés | A választható cél 3 élelem (40 alatti átlagmorálnál 2), 1 gyógyszer vagy 1 felszerelés. | „Ezzel tértetek vissza a táborba: 3 adag élelem.” |
| 3. Pécsi beszerzőút | Egy kiválasztott erőforrás érkezik. Felszerelés nélkül 6 élelem, 2 gyógyszer vagy 2 felszerelés a hozam. Meglévő felszerelésből 1-et felhasználva 8 élelem, 3 gyógyszer vagy 3 felszerelés érkezik. A felszerelést célzó út nettó nyeresége mindkét esetben 2. Felszerelésért indulva 70% eséllyel 18 ponttal, 30% eséllyel 38 ponttal nő a veszély. Élelemnél és gyógyszernél az alap +18, de 45% eséllyel egy pletyka legfeljebb 10 pontot levon az út tényleges (100-nál korlátozott) növekményéből. Az út végső veszélye nem lehet alacsonyabb az indulási értéknél. A pécsi út menüje egyszer mutatja az egyéni sérülési esélyt, az út költségét és a különböző célokhoz tartozó veszélyszinteket. A hazahozható mennyiségek már az akciómenüben, a pécsi út mellett megjelennek. Az út részleteinél minden kimenetelhez látható a veszély tényleges változása és végértéke. Ha a veszély eléri a 100-at, az út elfogással végződik, hozam és felszerelésfogyás nélkül. | „Egy felszerelést elhasználtatok. Hoztatok 3 gyógyszert. A veszély 18 ponttal nő (28 → 46/100).” |
| 4. Beteg vagy sérült társ ellátása | A program életerő szerint növekvően, egyezésnél az eredeti névsor szerint listázza a kezelhető tagokat. A játékos választ. Egy gyógyszerért +25 életerő, legfeljebb 100. | „Sándor: 60 → 85 életerő. Gyógyszer: 2 → 1 adag.” |
| 5. Rádióhallgatás | Egy napszak alatt egy hírt hallotok. A helyreigazítás 10 ponttal (15%), a postás vagy az orvos híre 13 ponttal (külön-külön 35%), az átmeneti amnesztia 30 ponttal (15%) csökkenti a veszélyt. Az amnesztia idején a pécsi kórházban a csapatban maradtak életereje 100-ra áll vissza, gyógyszer felhasználása nélkül. A veszély minimuma 0. | „Megszólal az eltűnt postás a rádióban. Elmondja, hogy épségben hazaért. Lefújták a keresést az erdőben.” |

Hibás menüszám, visszalépés a tagválasztásból, alkalmas beteg hiánya vagy gyógyszerhiány esetén **ugyanaz a napszak** marad. A program nem alkalmaz újra jelenetet vagy eseményt. Nulla gyógyszernél a modell saját `NincsGyogyszerException` kivételt dob, mielőtt bármit megváltoztatna. A konzol közli a hibát és új választást kér.

## 6. Véletlen események

A 2., 4., 6. és 8. napon, a reggeli akció után egy esemény történik. Új játéknál keverjünk össze két kedvező és két kedvezőtlen jelölést. Az esemény napján a soron következő jelöléshez illő, még fel nem használt és **az akkori állapoton ténylegesen változtató** események közül sorsoljunk egyet. Így a napi szöveg rövid, a meglepetésre pedig még két döntéssel lehet reagálni. A történettábla ettől függetlenül, mindig ugyanabban a sorrendben fut.

| Jelleg | Cím | A játékosnak megjelenő szöveg | Hatás és feltétel |
|---|---|---|---|
| Kedvező | Ráncos almák | Egy asszony egy szatyor almát hagy az asztalon. „A foltosakat egyétek először.” | Élelem +2. |
| Kedvező | A kabátbélés | Kabátfoltozás közben egy bontatlan gyógyszeres tasak kerül elő a zsebéből. | Gyógyszer +1. |
| Kedvező | A lámpa | Valaki addig igazgatja a lámpa érintkezőjét, amíg az kigyullad. Most először a füzet apró betűit is el lehet olvasni. | Felszerelés +1. |
| Kedvező | A hiányzó strófa | A dal eddig a második sornál mindig elakadt. Ma végre eszébe jut valakinek a folytatás. | Morál +5. Csak 100 alatti morálnál. |
| Kedvezőtlen | Láz | [Név] délben félretolja a bögréjét. Magára húzza a pokrócot. Mikor megtapintjátok a homlokát, szinte éget. | Egy egyenletesen sorsolt élő tag életereje −10. A szövegbe az érintett neve kerül. |
| Kedvezőtlen | A zsák szája | Kicsúszik a zsák madzagja. Mire megfogjátok, három marék liszt már a sárban van. | Élelem −1. Csak meglévő készletnél. |
| Kedvezőtlen | Repedt fazék | A fazék alján hajszálrepedés fut végig. Mire megtöltitek vízzel, már tócsa gyűlik alatta. | Felszerelés −1. Csak meglévő készletnél. |
| Kedvezőtlen | Rossz álom | A reggeli után a megkezdett mondatok újra meg újra félbeszakadnak. Az üldözési mánia még ott ül az asztalnál. | Morál −5. Csak pozitív morálnál. |

Az első változat beállításaival minden eseménynapon van sorsolható jelölt. A két kedvezőtlen sorsoláshoz a Láz és a Rossz álom is rendelkezésre állhat: a még aktív tagok morálja pozitív. A sorsoláshoz a vezérlő kívülről kapjon egy `Random` példányt, hogy a tesztekben rögzített maggal megismételhető legyen egy menet.

## 7. Ranglista és adatmegőrzés

Minden lezárt győzelem és vereség egy sor a helyi **`data/ranglista.tsv`** UTF-8 fájlban. A fájl első sora az alábbi fejléc, az elválasztó tabulátor. Az itt látható második sor egy lehetséges bejegyzés.

```tsv
eredmeny	befejezett_napok	eletben_maradt	elelem	gyogyszer	felszereles
GYOZELEM	10	3	5	1	2
```

- A program első indulásakor hiányzó fájl üres ranglistát jelent. A mappát és a fejlécet az első eredmény rögzítésekor kell létrehozni. Az útvonal a projekt gyökeréből indítva azonos az IntelliJ-ben és a parancssorban.
- A főmenü Ranglista pontja fájlból olvas. A lista minden eredményt megőriz, a képernyőn az első tíz hely látszik. A most befejezett menet saját eredménye külön mindig látható.
- Rendezés: győzelmek előre, azon belül és a vereségeknél is több befejezett nap előre, majd több életben maradt tag előre. Teljes egyezéskor a fájlbeli sorrend marad. Az élelmet, a gyógyszert és a felszerelést külön oszlopban mutatjuk.
- A hibás adatsort olvasáskor a program átugorja és rövid figyelmeztetést ad. Az eredeti fájl olvasáskor érintetlen marad. Ha a mentés sikertelen, az eredményt a képernyőn meg kell mutatni és a hibát jelezni kell. A kész eredményt csak egyszer, a játék lezárásakor kell menteni.
- A ranglista kész játékok eredményeit tárolja. Folyamatban lévő játékállás mentése kívül esik az első kiadás terjedelmén.

## 8. Java-felépítés és a Strategy minta

**Környezetjavaslat:** JDK 17, IntelliJ IDEA, Maven, JUnit 5. A játék futásához a Java standard könyvtára elegendő. Maven szabványos elrendezés: `src/main/java`, `src/test/java`. Magyar felületi szöveg, ékezet nélküli magyar saját azonosítók, típusonként külön fájl. A projekt megnyitható a gyökérben lévő `pom.xml` alapján. A beadandó README-je rögzítse a ténylegesen kipróbált fordítási, tesztelési és indítási parancsokat.

| Csomag | Típusok | Felelősség |
|---|---|---|
| `hu.mecsek` | `Main` | Összeállítja az alkalmazást és elindítja a főmenüt. |
| `hu.mecsek.modell` | `JatekAllapot`, `Csoporttag`, `Eredmeny` | Készletek, határok, névsor, kezelés, esti fogyasztás és lezárt eredmény. Privát mezők, érvényes kezdőállapot, ellenőrzött módosító műveletek. |
| `hu.mecsek.modell` | `NincsGyogyszerException` | A gyógyszer nélküli kezelés szabálysértése, a konzoltól függetlenül. |
| `hu.mecsek.jatek` | `JatekVezerlo`, `Napszak` | Sorrend, akciók, napváltás, győzelem és vereség. A vezérlő nem olvas billentyűzetről és nem ír a ranglistafájlba. |
| `hu.mecsek.jatek` | `BeszerzesiStrategia`, `HelyiBeszerzes`, `PecsiBeszerzout` | Absztrakt ős és két konkrét beszerzési szabály. |
| `hu.mecsek.jatek` | `NapiJelenet`, `VeletlenEsemeny`, `Esemenyek` | A jelenet egyszerű adatrekord, a véletlen esemény felsorolás. Az `Esemenyek` tartalmazza a tíz bejegyzést és kezeli a menetenkénti sorsolást. |
| `hu.mecsek.tarolas` | `RanglistaTarolo` | UTF-8 TSV olvasása és írása, fájlhibák továbbadása. A fájl elérési útját konstruktorban kapja, így ideiglenes fájllal is tesztelhető. |
| `hu.mecsek.felulet` | `KonzolMenu` | Főmenü, bevezető, megjelenítés, bevitel ellenőrzése és eredményközlés. |

**A minta szerepe.** A vezérlőnek ugyanaz a feladata mindkét beszerzéskor: végeztesse el a játékos által választott utánpótlást. A `BeszerzesiStrategia` absztrakt művelete például `beszerez(JatekAllapot allapot, Eroforras cel, RandomGenerator veletlen)`. Ezt mindkét konkrét típus felülírja. A vezérlő a kiválasztott példányt az ős típusán keresztül hívja meg. A helyi hozam a moráltól, a pécsi a kiválasztott erőforrástól, a felszereléstől és a veszélytől függ. A pihenés és a gyógyítás egyszerű modellművelet. Ezt a konkrét indoklást vigyük át a végső README-be.

### Az UML magja

Az ábra az induló szerkezetet adja. A beadott UML a tényleges forráskód szerint frissítendő, tagszintű láthatóságokkal és a végleges metódusokkal.

```mermaid
classDiagram
    class JatekAllapot {
        -int elelem
        -List~Csoporttag~ tagok
        +kezel(Csoporttag tag)
        +estiElszamolas(Set~Csoporttag~ duplaAdag)
    }
    class Csoporttag {
        -String nev
        -int moral
        -int serultNapok
        -int eletero
        +eletbenVan() boolean
    }
    class BeszerzesiStrategia {
        <<abstract>>
        +beszerez(JatekAllapot allapot, Eroforras cel, RandomGenerator veletlen)*
    }
    JatekAllapot "1" *-- "4" Csoporttag
    BeszerzesiStrategia <|-- HelyiBeszerzes
    BeszerzesiStrategia <|-- PecsiBeszerzout
    JatekVezerlo --> JatekAllapot
    JatekVezerlo ..> BeszerzesiStrategia
    JatekVezerlo --> Esemenyek
    Esemenyek "1" *-- "10" NapiJelenet
    KonzolMenu --> JatekVezerlo
    KonzolMenu --> RanglistaTarolo
    RanglistaTarolo ..> Eredmeny
```

## 9. Felhasználói történetek és ellenőrzés

| Játékosként szeretném… | Akkor készült el, ha… |
|---|---|
| másodszorra átugrani a bevezetőt | a bevezető kérdése jelenik meg először, átugrás után kiválaszthatom a négy foglalkozást, majd megjelenik az első napi jelenet. |
| tudni, hogy van-e elég étel estére | látom az aktuális adagszámot és az élő tagok szerinti igényt. Négy fő és két adag esetén este mindenki pontosan 10 életerőt veszít. |
| egy erőforráshoz helyi vagy pécsi beszerzést választani | a vezérlő mindkét konkrét stratégiát ugyanazon absztrakción át futtatja. A helyi útnál 39 és 40 morállal eltérő hozamot kapok. |
| a legrosszabb állapotú társat ellátni | ő az első a választható tagok listáján. A hibás választás és a gyógyszerhiány megőrzi a napszakot és a készleteket. |
| egy történetet végigkövetni, menetenként eltérő nehézségekkel | tíz teljes napban tíz reggeli jelenet, négy különböző véletlen esemény és pontosan harminc érvényes akció történik. |
| látni, mennyit ért el a csoportom | győzelem és vereség is rögzül. Újraindítás után a főmenüből elérhető marad az eredmény és mindhárom készlet végső értéke. |

**Első JUnit-esetek:** az egyéni foglalkozások összeadódó bónuszai és mindhárom cél mindkét beszerzési szabállyal; a 100-at elérő út elfogást okoz jóváírás nélkül; éhezés és kiesés; sikertelen gyógyítás állapotváltozás nélkül; határértékek (0, 100); csak a három kijelölt reggeli jelenetnek van hatása; véletlen események időzítése és ismétlésmentessége; tizedik esti vereség elsőbbsége a győzelemmel szemben; ideiglenes mappában ranglista létrehozása, visszaolvasása és rendezése. A beadás előtt egy teljes rövid menet idejét is mérjük meg.

**Korábbi egyensúlymérés.** Az alábbi eredmények a rádióhírek átdolgozása előtti változatra vonatkoznak. Döntéssoronként 1000 menet futott a játékvezérlővel, a Java `Random` 0–999 kezdőértékeivel. A névsorban sorban pék, ápoló, szerelő és pék szerepelt. A győzelemhez legalább egy társ kell a tizedik estére, 100 alatti veszélyszinttel.

| Kipróbált döntéssor | Győzelem | Négy fővel megnyert menet |
|---|---:|---:|
| Reggel helyi élelem, délután és este pihenés, mindenkinek alapadag. | 246/1000 | 246/1000 |
| Reggel pécsi élelem. Este 65 fölötti veszélynél rádió. A többi napszakban a legsérültebb társ kezelése, ha legfeljebb 60 az életereje és van gyógyszer, egyébként pihenés. Szabad készletből 35 vagy kevesebb morálnál pótadag, a legalacsonyabb morálú társ kap először. | 946/1000 | 341/1000 |
| Páratlan reggeleken helyi, párosakon pécsi élelem. A további akciók sorrendben a következők: 55-től rádió, sérült esetén kezelés vagy helyi gyógyszerbeszerzés, egyébként pihenés. Pótadag az előző sor szerint. | 1000/1000 | 1000/1000 |

## 10. Négynapos fejlesztési és beadási terv

| Időpont | Munka | Napi mérföldkő |
|---|---|---|
| November 24. | Fejlesztés előtt GitHub- vagy GitLab-tároló megosztása az oktatóval. Issue-k a modellhez, játékmenethez, eseményekhez és ranglistához. Maven-projektváz, csomagok, induló osztálykapcsolatok, első UML és user storyk. | IntelliJ-ből elindul a főmenü. Ezen a napon elegendő a váz. |
| November 25. | Csoport, három napszak, öt akció, két Strategy, esti elszámolás, gyógyítási kivétel. | Lejátszható egy teljes nap, az alapvető szabályokat tesztek fedik. |
| November 26. | A tíz jelenet, négy kisorsolt esemény, befejezések, TSV-ranglista, hibakezelés és JUnit-tesztek. | Teljes menet után újraindítva is látszik az eredmény. |
| November 27. | Próba-végigjátszás, szükséges finomhangolás, README, UML és tesztek ellenőrzése friss klónból. Végleges tag és kiadási jegyzet. | Beadható tároló-URL és címkézett kiadás. A hivatalos határidő november 29. |

**A tárolóban legyen** `main` alapág, elkülönített fejlesztési ágak, érdemi commitok és pull/merge requestek; a README-ben projektcél, készítő, előfeltételek, kipróbált parancsok, mintamenet, követelmények és mintaindoklás. A `docs/` mappába kerüljenek a felhasználói történetek és a megtekinthető, lehetőleg szerkeszthető forrással is leadott UML. A tervezési döntéseket és korlátokat röviden dokumentálni kell. Legyen licenc az oktató útmutatása szerint, ennek hiányában a hallgató választásával. A `.gitignore` zárja ki az IDE-fájlokat, a buildkimenetet, a helyi ranglistát és a titkokat. A leadás része a végső tag (például `v1.0.0`) és a funkciókat, ismert korlátokat összegző release note.

**A terv alapja:** a feladatkiírás (`Prog2Homework_project_assignment.pdf`), a mintákról szóló tananyag (`tervezesi_mintak.pptx`) és a közösen egyeztetett játékmenet.
