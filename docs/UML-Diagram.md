```mermaid
classDiagram
    class Interacter {
      -Formatter formatter
      -Stats stats
      -boolean running
      +startInteractiveLoop()
      +handleCommand(String)
      +processSolveCommand(String, String)
      +printStats()
    }

    class Formatter {
      -Grid grid
      -String input
      +writeOutput(Stats)
      -getInput(String) : String
    }

    class IO {
      +writeFile(String, String)
      +readFile(String) : String
    }

    class Grid {
      -int FieldCount
      -Field[][] fields
      -boolean solved
      -String sudokuNr
      -GridStatus status
      +getRow(String) : ArrayList~Field~
      +getColumn(String) : ArrayList~Field~
      +getNineBox(int) : ArrayList~Field~
      +addField(Field)
    }

    class Field {
      -String row
      -String column
      -ArrayList~int~ candidates
      -int value
      +getValue() : int
      +showCandidates() : ArrayList~int~
      +removeCandidates(int)
    }

    class RulesLawyer {
      -ArrayList~IRule~ rules
      +solve(Grid)
      -checkIfSolved(Grid) : int
    }

    class IRule {
      <<interface>>
      +apply(Grid) int
    }
    
    class EineSpezifischeRegel {
      +apply(Grid) int
    }

    class Stats {
      -int rulesCount
      -int solvedPuzzles
      -int notSolvedPuzzles
      -int failedPuzzles
      +addRuleCount(int)
      +recordSolvedPuzzle()
      +recordNotSolvedPuzzle()
      +recordFailedPuzzle()
      +formatSummary() : String
    }

    class GridStatus {
        <<enumeration>>
        GELÖST
        NICHT_GELÖST
        FEHLERHAFT
    }

    Interacter --> Formatter : nutzt
    Interacter --> Stats : nutzt
    Formatter --> IO : nutzt
    Formatter --> Grid : formatiert zu/von
    Formatter --> Stats : nutzt
    RulesLawyer --> Grid : löst
    RulesLawyer "1" o-- "1..*" IRule : wendet an
    IRule <|-- EineSpezifischeRegel : implementiert
    Grid "1" *-- "81" Field : besteht aus
    Grid --> GridStatus : hat einen

style Interacter fill:#2c3e50, stroke:#000
style Formatter fill:#2c3e50, stroke:#000
style IO fill:#2c3e50, stroke:#000
style Grid fill:#2c3e50, stroke:#000
style Field fill:#2c3e50, stroke:#000
style RulesLawyer fill:#2c3e50, stroke:#000
style EineSpezifischeRegel fill:#2c3e50, stroke:#000
style Stats fill:#2c3e50, stroke:#000
style IRule fill:#1e8449, stroke:#000
style GridStatus fill:#6c3483, stroke:#000
```