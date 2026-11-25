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
        -int moral
        -int veszely
        +kezelhetoTagok() List~Csoporttag~
        +estiElszamolas() String
        +eloTagokSzama() long
    }
    Csoporttag --> Foglalkozas
    Foglalkozas --> Eroforras
    class Csoporttag {
        -Foglalkozas foglalkozas
        -String nev
        -int eletero
        +eletbenVan() boolean
    }
    class BeszerzesiStrategia {
        <<abstract>>
        +ajanlat(JatekAllapot allapot, Eroforras cel) String*
        +beszerez(JatekAllapot allapot, Eroforras cel) String*
    }
```

## Felhasználói történetek

| Játékosként szeretném… | Elfogadási feltétel |
|---|---|
| első alkalommal elolvasni, később átugrani a bevezetőt | Mindkét választás után ugyanazt az első napi jelenetet és négytagú csoportot kapom. |
| tudni, hogy kit és mit viszek a következő döntésbe | A program kiírja a neveket, az életerőt, az öt közös értéket és az esti ételigényt. |
| külön foglalkozást választani mind a négy tagnak | Az azonos szakmák bónusza is összeadódik; az induló névsorban visszalátom a választásaimat. |
| élelmet, gyógyszert vagy felszerelést kérni és hozzá utat választani | A választás előtt látom a várható következményeket, utána a tényleges hozamot és készleteket. |
| elgépelt menüszám után folytatni a játékot | A program ugyanarra a kérdésre kér új választ és megőrzi az állapotot. |
| kezelni egy beteg társat | Egy gyógyszer egy élő tagon segít. Gyógyszerhiány és visszalépés esetén ugyanaz a napszak marad. |
| megtervezni a napi étkezést | Esténként a program elszámolja az ételt és a hiány következményét. A kiesett tagokat megjelöli. |
| végigkövetni a történetet | Tíz napban tíz reggeli jelenet, harminc döntés és négy különböző véletlen esemény történik. |
| újraindítás után is látni az eredményemet | A főmenüből elérhető a mentett eredmények rendezett listája. |

A játékvezető csak sikeres akció után lépteti az időt. Az azonnali elfogás megszakítja az aktuális napszakot. A tizedik esti étkezés után az életben maradtak létszáma dönti el a végkimenetelt. A konzol egyszer menti a lezárt menetet, a ranglista megnyitása csak olvassa a fájlt. A részletes szabályok a [projekttervben](../PROJEKTTERV.md) találhatók.
