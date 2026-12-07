# A Strategy minta a beszerzésben

A **Strategy (stratégia)** a viselkedési tervezési minták közé tartozik. Ugyanazt a feladatot többféle algoritmussal oldhatjuk meg. Mindegyiket külön osztályba tesszük, és futás közben választjuk ki, melyiket használjuk.

A játékban a közös feladat egy erőforrás beszerzése. A játékos minden útnál eldöntheti, hogy helyben keres készleteket vagy Pécsre indul. A választás határozza meg a hozamot és a kockázatot.

## Hogyan kapcsolódnak az osztályok?

```mermaid
classDiagram
    direction TB
    class KonzolMenu {
        <<Client>>
    }
    class JatekVezerlo {
        <<Context>>
        +beszerzes(BeszerzesiStrategia strategia, Eroforras cel) String
    }
    class BeszerzesiStrategia {
        <<abstract>>
        +utleiras(JatekAllapot allapot) String
        +ajanlat(JatekAllapot allapot, Eroforras cel) String
        +beszerez(JatekAllapot allapot, Eroforras cel, RandomGenerator veletlen) String
    }
    class HelyiBeszerzes {
        <<ConcreteStrategy>>
    }
    class PecsiBeszerzout {
        <<ConcreteStrategy>>
    }
    KonzolMenu ..> JatekVezerlo : átadja a választott stratégiát
    JatekVezerlo ..> BeszerzesiStrategia : meghívja a beszerez metódust
    BeszerzesiStrategia <|-- HelyiBeszerzes
    BeszerzesiStrategia <|-- PecsiBeszerzout
```

Az üres háromszög az ősosztály felé mutat. A szaggatott nyíl azt jelzi, hogy az egyik osztály használja a másikat.

| Szerep | Osztály | Feladat |
| --- | --- | --- |
| Kliens (Client) | [KonzolMenu](../src/main/java/hu/mecsek/felulet/KonzolMenu.java#L254) | Létrehozza a választott stratégiát, megjeleníti az ajánlatot, majd átadja a stratégiát a vezérlőnek. |
| Környezet (Context) | [JatekVezerlo](../src/main/java/hu/mecsek/jatek/JatekVezerlo.java#L67) | A stratégiára bízza a beszerzést, majd kezeli az akció utáni teendőket. |
| Közös stratégia (Strategy) | [BeszerzesiStrategia](../src/main/java/hu/mecsek/jatek/BeszerzesiStrategia.java) | Absztrakt osztályban írja elő az út leírását, az ajánlatot és a végrehajtást. |
| Konkrét stratégia | [HelyiBeszerzes](../src/main/java/hu/mecsek/jatek/HelyiBeszerzes.java) | Biztonságosan növeli a készletet. Az élelem mennyisége a csapat átlagos moráljától függ. |
| Konkrét stratégia | [PecsiBeszerzout](../src/main/java/hu/mecsek/jatek/PecsiBeszerzout.java) | Kezeli a veszélyt és a sérüléseket. Siker esetén a felszereléstől függő mennyiséget ad a készlethez. |

## Mi történik, ha élelmet kérünk?

Tegyük fel, hogy a csapat átlagos morálja 50, és van felszerelése. Az ábra ugyanabból a kezdőállapotból mutatja a két lehetséges választást.

```mermaid
flowchart TD
    A["A játékos élelmet szeretne"] --> B{"Melyik utat választja?"}
    B -->|Helyi út| C["HelyiBeszerzes"]
    B -->|Pécsi út| D["PecsiBeszerzout"]
    C --> E["Az átlagos morál legalább 40"]
    E --> F["+3 élelem"]
    D --> G{"Elkerülik az elfogást és marad túlélő?"}
    G -->|Igen| H["+8 élelem, 1 felszerelés elfogy"]
    G -->|Nem| I["A csapat nem hoz haza élelmet"]
```

## Mitől Strategy a megoldás?

A vezérlő minden híváskor paraméterként kapja meg a stratégiát. Mindkét útnál ugyanazt a kódot futtatja.

```java
public String beszerzes(BeszerzesiStrategia strategia, Eroforras cel) {
    aktivMenetKell();
    return akcioUtan(strategia.beszerez(allapot, cel, veletlen));
}
```

A `strategia` paraméter típusa `BeszerzesiStrategia`. A Java az átadott objektum tényleges típusa alapján választja ki, melyik `beszerez` metódus fusson. Ez a **polimorfizmus**. A Strategy minta ezt használja ki, hogy a beszerzés szabályait akár két egymást követő akció között is cserélhessük.

Egy harmadik út, például egy falusi cserebere bevezetéséhez új leszármazottban valósíthatjuk meg a három metódust, majd választhatóvá tehetjük az utat a menüben. A vezérlő fenti metódusa már ezt az új stratégiát is tudja fogadni.
