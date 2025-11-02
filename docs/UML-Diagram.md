```mermaid
classDiagram
    %% Klassen
    class App {
      +main(String[] args)
    }
    class Interacter {
      -Formatter formatter
      -Stats stats
      -RulesLawyer rulesLawyer
      -java.util.Scanner scanner
      -java.io.PrintStream out
      -java.util.ArrayList~IRule~ rulesList
      -boolean running
      +Interacter(Formatter, Stats, RulesLawyer, java.util.ArrayList~IRule~, java.io.InputStream, java.io.PrintStream)
      +startInteractiveLoop()
      +handleCommand(String)
      +processSolveCommand(String, String)
      +printStats()
    }

    class Formatter {
      -String number
      -String sudoku
      -IO io
      -Grid grid
      -Stats stats
      +writeOutput(Stats)
      +getInput(java.nio.file.Path)
      +getNumber()  String
      +getSudoku()  String
    }

    class IO {
      +writeFile(String, java.nio.file.Path)
      +readFile(java.nio.file.Path)  java.util.ArrayList~String~
    }

    class Grid {
      -int fieldCount
      -Field[][] fields
      -String sudokuNr
      -int status
      +Grid(String)
      +getField(int, int) Field
      +getRow(int)  Field[]
      +getColumn(int)  Field[]
      +getNineBox(int)  Field[]
      +checkSolved() int
      +calculateBox(int, int) int
      +setStatus(int)
    }

    class Field {
      -int row
      -int column
      -java.util.ArrayList~Integer~ candidates
      -int value
      +getField(int, int, int)
      +getRow() int
      +getColumn() int
      +getValue()  int
      +showCandidates()  java.util.ArrayList~Integer~
      +removeCandidates(int)
    }

    class Stats {
      -int rulesCount
      -int solvedPuzzles
      -int notSolvedPuzzles
      -int failedPuzzles
      -java.util.List~String~ solvedPuzzleStrings
      +Stats()
      +addRuleCount(int)
      +recordSolvedPuzzle()
      +recordNotSolvedPuzzle()
      +recordFailedPuzzle()
      +formatSummary()  String
      +saveSudoku(String)
      +recordStatus(String)
    }

    class RulesLawyer {
      -java.util.ArrayList~IRule~ rules
      -Grid grid
      -Stats stats
      +RulesLawyer(java.util.ArrayList~IRule~, Grid, Stats)
      +solve()
      +checkSolved() int
    }

    class IRule {
      <<interface>>
      +apply(Grid grid, Stats counter)  int
    }

    class BasicEliminationRule {
      +apply(Grid, Stats)  int
    }

    class XWingRule {
      +apply(Grid, Stats)  int
    }

    class AbstractClaimingRule {
      <<abstract>>
      +apply(Grid, Stats)  int
      #findFieldsWithCandidate(java.util.List~Field~, int) java.util.List~Field~
      #removeCandidateFromBox(Field[], int, int, int) int
    }

    class ClaimingPairRule {
      +apply(Grid, Stats)  int
    }

    class ClaimingTripleRule {
      +apply(Grid, Stats)  int
    }

    class PointingRule {
      <<abstract>>
      +apply(Grid, Stats)  int
      #sortFieldsByCandidate(java.util.List~Field~) java.util.Map~Integer, java.util.List~Field~~
      #removeCandidate(Field[], int, java.util.List~Field~) int
    }

    class PointingPairRule {
      +apply(Grid, Stats)  int
    }

    class PointingTripleRule {
      +apply(Grid, Stats)  int
    }

    %% Note
    note for IRule "Erweiterbarkeit durch das Strategy Pattern
        Die Klassen BasicEliminationRule,  TwinPairRule und PointingRule sind beispielhafte Implementierungen der IRule-Schnittstelle.
        Diese Architektur folgt dem Strategy Pattern, welches die Kernanforderung an die Erweiterbarkeit des Systems sicherstellt.
        Das Hinzufügen einer neuen Lösungsregel, beispielsweise einer HiddenSingleRule, erfolgt nach demselben einfachen Muster:
        1. Eine neue Klasse (HiddenSingleRule) wird erstellt.
        2. Diese Klasse implementiert das IRule-Interface.
        3. Die apply(Grid grid, Stats counter)-Methode wird mit der spezifischen Logik der neuen Regel implementiert.
        Durch diesen Aufbau kann eine neue Regel hinzugefügt werden, ohne dass bestehender Code in anderen Klassen 
        (wie dem RuleLawyer oder dem Grid) geändert werden muss. Die neue Regel wird lediglich bei der Initialisierung des Programms 
        zur Liste der aktiven Regeln hinzugefügt. Dies gewährleistet die geforderte hohe Wart- und Erweiterbarkeit der Software."

    %% Beziehungen
    App --> Interacter : startet
    Interacter --> Formatter : nutzt
    Interacter --> Stats : nutzt
    Interacter --> RulesLawyer : nutzt
    Formatter --> IO : nutzt
    Formatter --> Grid : formatiert zu/von
    Formatter --> Stats : nutzt
    RulesLawyer --> Grid : löst
    RulesLawyer "1" o-- "0..*" IRule : wendet an

    %% Implementierungsbeziehungen: Interface IRule
    IRule <|-- BasicEliminationRule: implementiert
    IRule <|-- XWingRule: implementiert

    %% Abstrakte Klassen, die IRule implementieren
    IRule <|-- AbstractClaimingRule: implementiert
    IRule <|-- PointingRule: implementiert

    %% Vererbungsbeziehungen von abstrakten Regeln
    AbstractClaimingRule <|-- ClaimingPairRule: erweitert
    AbstractClaimingRule <|-- ClaimingTripleRule: erweitert
    PointingRule <|-- PointingPairRule: erweitert
    PointingRule <|-- PointingTripleRule: erweitert

    Grid "1" *-- "81" Field : besteht aus

    style App fill:#34495e,stroke:#000
    style Interacter fill:#2c3e50,stroke:#000
    style Formatter fill:#2c3e50,stroke:#000
    style IO fill:#2c3e50,stroke:#000
    style Grid fill:#2c3e50,stroke:#000
    style Field fill:#2c3e50,stroke:#000
    style RulesLawyer fill:#2c3e50,stroke:#000
    style IRule fill:#1e8449,stroke:#000
    style AbstractClaimingRule fill:#6c3483,stroke:#000
    style PointingRule fill:#6c3483,stroke:#000
    style Stats fill:#2c3e50,stroke:#000
