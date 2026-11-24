# Az első reggel

## A megvalósított osztályok

```mermaid
classDiagram
    Main ..> KonzolMenu
    KonzolMenu ..> JatekVezerlo
    KonzolMenu ..> HelyiBeszerzes
    KonzolMenu ..> PecsiBeszerzout
    JatekVezerlo "1" *-- "1" JatekAllapot
    JatekAllapot "1" *-- "4" Csoporttag
    JatekVezerlo ..> BeszerzesiStrategia
    BeszerzesiStrategia <|-- HelyiBeszerzes
    BeszerzesiStrategia <|-- PecsiBeszerzout
    class JatekVezerlo {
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

A későbbi napszakváltás, eseménysorsolás és ranglista elfogadási feltételeit a [teljes projektterv](../PROJEKTTERV.md) 9. fejezete tartalmazza.
