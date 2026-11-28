# A tíznapos játékmenet

## A megvalósított osztályok

```mermaid
classDiagram
    Main ..> KonzolMenu
    KonzolMenu ..> JatekVezerlo
    KonzolMenu ..> HelyiBeszerzes
    KonzolMenu ..> PecsiBeszerzout
    JatekVezerlo "1" *-- "1" JatekAllapot
    JatekAllapot "1" *-- "4" Csoporttag
    JatekVezerlo "1" *-- "1" Esemenyek
    JatekVezerlo --> Napszak
    Esemenyek --> NapiJelenet
    Esemenyek --> VeletlenEsemeny
    JatekVezerlo ..> Eredmeny
    KonzolMenu --> RanglistaTarolo
    RanglistaTarolo ..> Eredmeny
    JatekAllapot ..> NincsGyogyszerException
    JatekVezerlo ..> BeszerzesiStrategia
    BeszerzesiStrategia <|-- HelyiBeszerzes
    BeszerzesiStrategia <|-- PecsiBeszerzout
    class JatekVezerlo {
        -Napszak napszak
        -int befejezettNapok
        +radiozik() String
        +vacsora(Set~Csoporttag~ duplaAdag) String
        +pihen() String
        +kezel(Csoporttag tag) String
        +eredmeny() Eredmeny
        -JatekAllapot allapot
        +beszerzes(BeszerzesiStrategia strategia, Eroforras cel) String
    }
    class JatekAllapot {
        -List~Csoporttag~ tagok
        -int elelem
        -int gyogyszer
        -int felszereles
        -int veszely
        -int pecsiSerulesEzrelek
        +kezelhetoTagok() List~Csoporttag~
        +estiElszamolas(Set~Csoporttag~ duplaAdag) String
        +csapatLetszama() long
    }
    Csoporttag --> Foglalkozas
    Foglalkozas --> Eroforras
    class Csoporttag {
        -Foglalkozas foglalkozas
        -String nev
        -int serultNapok
        -int moral
        -int eletero
        +eletbenVan() boolean
    }
    class BeszerzesiStrategia {
        <<abstract>>
        +utleiras(JatekAllapot allapot) String*
        +ajanlat(JatekAllapot allapot, Eroforras cel) String*
        +beszerez(JatekAllapot allapot, Eroforras cel, RandomGenerator veletlen) String*
    }
```

## Felhasználói történetek

| Játékosként szeretném… | Elfogadási feltétel |
|---|---|
| első alkalommal elolvasni, később átugrani a bevezetőt | Mindkét választás után ugyanazt az első napi jelenetet és négytagú csoportot kapom. |
| tudni, hogy kit és mit viszek a következő döntésbe | A program kiírja a neveket, az életerőt, az egyéni morált és a közös készleteket, valamint az esti ételigényt. |
| külön foglalkozást választani mind a négy tagnak | Az azonos szakmák bónusza is összeadódik; az induló névsorban visszalátom a választásaimat. |
| élelmet, gyógyszert vagy felszerelést kérni és hozzá utat választani | A választás előtt látom a várható következményeket, utána a tényleges hozamot és készleteket. |
| mérlegelni, kibírja-e a csapat a következő pécsi utat | Indulás előtt látom az adott út fejenkénti sérülési esélyét egyszer, a készletek listája előtt. Az első napon 20%, minden következő reggel 4,5 százalékponttal nő. Egy társ elvesztése 10 százalékponttal csökkenti az aktuális értéket. Visszatéréskor név szerint látom a sérülteket és az új életerejüket. |
| elgépelt menüszám után folytatni a játékot | A program ugyanarra a kérdésre kér új választ és megőrzi az állapotot. |
| kezelni egy beteg társat | Egy gyógyszer egy élő tagon segít. Gyógyszerhiány és visszalépés esetén ugyanaz a napszak marad. |
| megtervezni a napi étkezést | Esténként a program elszámolja az ételt és a hiány következményét. A kiesett tagokat megjelöli. |
| végigkövetni a történetet | Tíz napban tíz reggeli jelenet, harminc döntés és négy különböző véletlen esemény történik. |
| újraindítás után is látni az eredményemet | A főmenüből elérhető a mentett eredmények rendezett listája. |

A játékvezető csak sikeres akció után lépteti az időt. Az azonnali elfogás megszakítja az aktuális napszakot. A tizedik esti étkezés után a csapatban maradtak létszáma és a végső veszélyszint dönti el a végkimenetelt. A konzol egyszer menti a lezárt menetet, a ranglista megnyitása csak olvassa a fájlt. A részletes szabályok a [projekttervben](../PROJEKTTERV.md) találhatók.
