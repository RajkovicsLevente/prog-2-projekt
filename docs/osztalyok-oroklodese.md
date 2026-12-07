# Szülő- és gyermekosztályok a játékban

Az üres háromszög a szülőosztály felé mutat. Az ábra a játék forrásában kifejezetten `extends` kulcsszóval megadott kapcsolatokat mutatja.

```mermaid
classDiagram
    direction TB
    class BeszerzesiStrategia {
        <<abstract>>
        +utleiras(allapot) String*
        +ajanlat(allapot, cel) String*
        +beszerez(allapot, cel, veletlen) String*
    }
    BeszerzesiStrategia <|-- HelyiBeszerzes
    BeszerzesiStrategia <|-- PecsiBeszerzout
    IllegalStateException <|-- NincsGyogyszerException
```

A `BeszerzesiStrategia` három absztrakt metódust ír elő. Az `utleiras` bemutatja az utat, az `ajanlat` megadja a választott erőforrásból hazahozható mennyiséget, a `beszerez` pedig végrehajtja az utat. Mindkét gyermekosztály megvalósítja mindhárom metódust.

## Melyik gyermekosztály fut egy beszerzéskor?

```mermaid
flowchart TD
    M{"Melyik utat választod a menüben?"}
    M -->|"2 · Helyi beszerzés"| H["A kiválasztott objektum<br/>HelyiBeszerzes"]
    M -->|"3 · Pécsi beszerzőút"| P["A kiválasztott objektum<br/>PecsiBeszerzout"]
    H --> C["A KonzolMenu megmutatja az út leírását és az ajánlatokat.<br/>Kiválasztod az erőforrást."]
    P --> C
    C --> V["A JatekVezerlo a kiválasztott objektumon<br/>meghívja a strategia.beszerez(...) metódust."]
    V -->|"HelyiBeszerzes esetén"| L["A csapat biztonságosan hazahozza<br/>a választott készletet."]
    V -->|"PecsiBeszerzout esetén"| B["A játék kiszámolja a veszélyt. Ha elkerülitek az elfogást,<br/>ellenőrzi a sérüléseket. Ha van túlélő, elszámolja a készletet."]
```

Ez a **polimorfizmus**. A vezérlő paraméterének típusa `BeszerzesiStrategia`, de futás közben az átadott objektum típusa dönti el, melyik `beszerez` metódus fut. Így a két út szabályait a saját osztályukban lehet módosítani.

## Mi történik, ha elfogy a gyógyszer?

A `NincsGyogyszerException` a Java beépített `IllegalStateException` osztályából származik. Ha egy társ kezeléséhez nincs gyógyszer, a `JatekAllapot.kezel` ezt a saját kivételt dobja. A `KonzolMenu` elkapja, kiírja az üzenetét, és a játékos ugyanabban a napszakban új akciót választhat.
