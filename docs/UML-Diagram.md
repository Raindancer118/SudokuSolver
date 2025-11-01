```mermaid
classDiagram
    class Interacter {
      -Formatter formatter
      -Stats stats
      -RulesLawyer rulesLawyer  
      -Scanner scanner         
      -PrintStream out         
      -ArrayList~IRule~ rulesList 
      -boolean running
      +constructor(Formatter, Stats, RulesLawyer, ArrayList~IRule~, InputStream, PrintStream) 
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
      +getInput(Path)
      +getNumber()  String
      +getSudoku()  String
    }

    class IO {
      +writeFile(String, String)
      +readFile(String)  String
    }

    class Grid {
      -int FieldCount
      -Field[][] fields
      -boolean solved
      -String sudokuNr
      -GridStatus status
      +constructor (String)
      +getField(int, int) Field
      +getRow(String)  Array~Field~
      +getColumn(String)  Array~Field~
      +getNineBox(int)  Array~Field~
      +checkSolved() Boolean
      +calculateBox(int, int) int
      +setStatus(int)
    }

    class Field {
      -int row
      -int column
      -ArrayList~int~ candidates
      -int value
      +constructor (int, int, int)
      +getRow() int
      +getColumn() int
      +getValue()  int
      +showCandidates()  ArrayList~int~
      +removeCandidates(int)
    }

    class RulesLawyer {
      -ArrayList~IRule~ rules
      +solve(Grid, Stats)
      -checkIfSolved(Grid)  int
    }

    class IRule {
      <<interface>>
      +apply(Grid grid, Stats counter)  int
    }
    
    class BasicEliminationRule {
      +apply(Grid grid, Stats counter)  int
    }
    
    class TwinPairRule {
        +apply(Grid grid, Stats counter)  int
        +findTwinPairsInGroup(List<Field> group, Stats counter)  int
    }
    
    class PointingPairsRule {
        +apply(Grid, Stats)  int
    }
    
    class PointingTriplesRule {
        +apply(Grid, Stats)  int
    }
    class AbstractClaimingRule { 
    <<Abstract>>
        +apply(Grid, Stats)  int
        #findFieldsWithCandidate(Array~Field~, int) List~Field~ 
        #removeCandidateFromBox(Array~Field~, int, int, int) int 

    class ClaimingPairRule { 
      +apply(Grid grid, Stats counter)  int
    }

    class ClaimingTripleRule { 
      +apply(Grid grid, Stats counter)  int
    }
    
    class PointingRule {
    <<Abstract>>
        +apply(Grid, Stats)  int
        #sortFieldsByCandidate( Array~Field~ )  HashMap<Integer, List<Field>>
        #removeCandidate(Field[] fields, int candidate, List<Field> dontRemove) int
    }

    class Stats {
      -int rulesCount
      -int solvedPuzzles
      -int notSolvedPuzzles
      -int failedPuzzles
      -List~String~ solvedPuzzleStrings 
      +constructor() 
      +addRuleCount(int)
      +recordSolvedPuzzle()
      +recordNotSolvedPuzzle()
      +recordFailedPuzzle()
      +formatSummary()  String
      +saveSudoku(String) 
    }


    Interacter --> Formatter : nutzt
    Interacter --> Stats : nutzt
    Interacter --> RulesLawyer : nutzt
    Formatter --> IO : nutzt
    Formatter --> Grid : formatiert zu/von
    Formatter --> Stats : nutzt
    RulesLawyer --> Grid : löst
    RulesLawyer "1" o-- "1..*" IRule : wendet an
    IRule <|-- BasicEliminationRule : implementiert
    IRule <|-- TwinPairRule : implementiert
    IRule <|-- PointingRule : implementiert
    IRule <|-- AbstractClaimingRule : implementiert
    PointingRule <|-- PointingTriplesRule : erbt
    PointingRule <|-- PointingPairsRule : erbt
    AbstractClaimingRule <|-- ClaimingTripleRule : erbt
    AbstractClaimingRule <|-- ClaimingPairRule : erbt
    Grid "1" *-- "81" Field : besteht aus
    BasicEliminationRule ..> Grid : nutzt
    BasicEliminationRule ..> Field : nutzt
    PointingRule ..> Grid : nutzt
    PointingRule ..> Field : nutzt
    
    TwinPairRule ..> Grid : nutzt
    TwinPairRule ..> Field : nutzt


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

    style Interacter fill:#2c3e50, stroke:#000
    style Formatter fill:#2c3e50, stroke:#000
    style IO fill:#2c3e50, stroke:#000
    style Grid fill:#2c3e50, stroke:#000
    style Field fill:#2c3e50, stroke:#000
    style RulesLawyer fill:#2c3e50, stroke:#000
    style EineSpezifischeRegel fill:#2c3e50, stroke:#000
    style Stats fill:#2c3e50, stroke:#000
    style IRule fill:#1e8449, stroke:#000
    style BasicEliminationRule fill:#2c3e50, stroke:#000
    style TwinPairRule fill:#2c3e50, stroke:#000
    style PointingRule fill:#6c3483, stroke:#000
    style PointingTriplesRule fill:#2c3e50, stroke:#000
    style PointingPairsRule fill:#2c3e50, stroke:#000    
    style AbstractClaimingRule fill:#6c3483, stroke:#000
    style ClaimingTripleRule fill:#2c3e50, stroke:#000 
    style ClaimingPairRule fill:#2c3e50, stroke:#000 
    ```