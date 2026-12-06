# UML : le monde (Dev B)

Diagrammes volontairement simples des packages `model/being`, `model/stat`, `model/race`,
`model/specialization` et `model/world`, en trois parties pour rester lisibles. Seuls les liens
principaux et quelques méthodes clés sont montrés.

**Couleurs :** 🟦 `being` · 🟩 `stat` · 🟧 `race` · 🟪 `specialization` · 🟫 `world`

## 1. Le joueur et ses stats

```mermaid
classDiagram
    direction TB
    class Being {
        <<abstract>>
        -String name
        +getStats() Stats
    }
    class Player {
        +chooseSpecialization(Specialization)
    }
    class Gender {
        <<enum>>
        MALE
        FEMALE
    }
    class Stats {
        +get(StatType) int
        +isUsable(StatType) boolean
    }
    class Stat {
        <<abstract>>
        +isUsable() boolean
    }
    class StatType {
        <<enum>>
    }
    class TrainableStat
    class LatentStat

    Being <|-- Player
    Being --> Gender
    Being --> Stats
    Stats "1" *-- "*" Stat
    Stats --> StatType
    Stat <|-- TrainableStat
    Stat <|-- LatentStat
    style Being fill:#dbeafe,stroke:#1d4ed8,color:#0f172a
    style Player fill:#dbeafe,stroke:#1d4ed8,color:#0f172a
    style Gender fill:#dbeafe,stroke:#1d4ed8,color:#0f172a
    style Stats fill:#dcfce7,stroke:#15803d,color:#0f172a
    style Stat fill:#dcfce7,stroke:#15803d,color:#0f172a
    style StatType fill:#dcfce7,stroke:#15803d,color:#0f172a
    style TrainableStat fill:#dcfce7,stroke:#15803d,color:#0f172a
    style LatentStat fill:#dcfce7,stroke:#15803d,color:#0f172a
```

`Being` garde aussi sa `Race` (partie 2). `TrainableStat` progresse à l'entraînement ; `LatentStat`
est un don (Mana, Holy…), inutilisable à 0.

## 2. Races et spécialisations

```mermaid
classDiagram
    direction TB
    class Race {
        <<abstract>>
        +rollStats(Random) Stats
    }
    class Human
    class Elf
    class Dwarf
    class NorthBarbarian
    class SouthBarbarian
    class HumanOrigin {
        <<enum>>
    }
    class Kingdom {
        <<enum>>
    }
    class Specialization {
        <<abstract>>
        +check(Stats) Availability
    }
    class Warrior
    class Dps
    class Healer
    class DpsVariant {
        <<enum>>
        PHYSICAL
        MAGE
    }
    class Availability {
        <<record>>
        status : OK / WEAK / BLOCKED
        reason : String
    }
    class Weapon {
        <<enum>>
        +specialization() Specialization
    }

    Race <|-- Human
    Race <|-- Elf
    Race <|-- Dwarf
    Race <|-- NorthBarbarian
    Race <|-- SouthBarbarian
    Human --> HumanOrigin
    Human --> Kingdom

    Specialization <|-- Warrior
    Specialization <|-- Dps
    Specialization <|-- Healer
    Dps --> DpsVariant
    Specialization ..> Availability : renvoie
    Weapon ..> Specialization : fabrique
    style Race fill:#ffedd5,stroke:#c2410c,color:#0f172a
    style Human fill:#ffedd5,stroke:#c2410c,color:#0f172a
    style Elf fill:#ffedd5,stroke:#c2410c,color:#0f172a
    style Dwarf fill:#ffedd5,stroke:#c2410c,color:#0f172a
    style NorthBarbarian fill:#ffedd5,stroke:#c2410c,color:#0f172a
    style SouthBarbarian fill:#ffedd5,stroke:#c2410c,color:#0f172a
    style HumanOrigin fill:#ffedd5,stroke:#c2410c,color:#0f172a
    style Kingdom fill:#ffedd5,stroke:#c2410c,color:#0f172a
    style Specialization fill:#ede9fe,stroke:#6d28d9,color:#0f172a
    style Warrior fill:#ede9fe,stroke:#6d28d9,color:#0f172a
    style Dps fill:#ede9fe,stroke:#6d28d9,color:#0f172a
    style Healer fill:#ede9fe,stroke:#6d28d9,color:#0f172a
    style DpsVariant fill:#ede9fe,stroke:#6d28d9,color:#0f172a
    style Availability fill:#ede9fe,stroke:#6d28d9,color:#0f172a
    style Weapon fill:#ede9fe,stroke:#6d28d9,color:#0f172a
```

## 3. La naissance et les salles

```mermaid
classDiagram
    direction TB
    class CharacterCreation {
        +create(String, Gender) Player
    }
    class BirthGenerator
    class NameGenerator
    class WorldRules {
        <<final>>
    }
    class Birth {
        <<record>>
        race
        gender
        stats
    }
    class Interactable {
        <<interface>>
        +isInReach(x, y) boolean
        +getPrompt() String
        +interact(Player) String
    }
    class WeaponRack
    class WalkArea {
        +canStandAt(x, y) boolean
    }

    BirthGenerator ..> Birth : tire au sort
    BirthGenerator ..> WorldRules : probabilités
    CharacterCreation --> Birth
    CharacterCreation --> NameGenerator
    Interactable <|.. WeaponRack
    style CharacterCreation fill:#e7e5e4,stroke:#57534e,color:#0f172a
    style BirthGenerator fill:#e7e5e4,stroke:#57534e,color:#0f172a
    style NameGenerator fill:#e7e5e4,stroke:#57534e,color:#0f172a
    style WorldRules fill:#e7e5e4,stroke:#57534e,color:#0f172a
    style Birth fill:#e7e5e4,stroke:#57534e,color:#0f172a
    style Interactable fill:#e7e5e4,stroke:#57534e,color:#0f172a
    style WeaponRack fill:#e7e5e4,stroke:#57534e,color:#0f172a
    style WalkArea fill:#e7e5e4,stroke:#57534e,color:#0f172a
```

`CharacterCreation.create` fabrique le `Player` à partir de la `Birth`. `WeaponRack` porte une `Weapon`
(partie 2). `WalkArea` dit où les pieds du joueur peuvent se poser dans une salle.

## Lire les flèches

| Flèche | Sens |
|---|---|
| `<\|--` | hérite de (« Player est un Being ») |
| `<\|..` | implémente une interface |
| `*--` | contient (`Stats` contient une `Stat` par type) |
| `-->` | garde une référence vers |
| `..>` | utilise ou fabrique |
