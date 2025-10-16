```mermaid
gantt
    title Roadmap
    dateFormat  DD-MM-YYYY HH
    section Planung
    Aufgabenklärung:a1,13-10-2025 19,0d
    Kickoff:a2,14-10-2025 18,0d
    Klassendefinition:a3,14-10-2025 18,1d
    UML:a4,15-10-2025 18,1d
    section TestFirst
    Tests schreiben:b1,after a4,2d
        
```

# Tasklist:
### Planung
- [ ] Aufgaben definieren
- [ ] **Klassen/Methoden definieren** (*Def*)
  - [X] Field -> Tobi
  - [X] Grid -> Tobi
  - [X] Enum type -> Tobi
  - [X] I/O -> Tom S.
  - [X] Formatter -> Tom S.
  - [X] RulesLawyer -> Tom S.
  - [X] Interacter -> Tom H.
  - [X] Stats -> Tom H.
    - [X] String ergebnisse als Exemplarvariable
    - [X] getResults oder so, damit die Ergebnisse ausgegeben werden können
  - [X] Interface iRule -> Niklas
  - [X] Rule -> Niklas

### TestFirst
##### Write
- [ ] FieldTest -> Tobi
- [ ] GridTest -> Tobi
- [ ] IOTest -> Tom S.
- [ ] FormatterTest -> Tom S.
- [ ] RulesLawyerTest -> Tom S.
- [ ] InteracterTest -> Tom H.
- [ ] StatsTest -> Tom H.
- [ ] Interface iRuleTest -> Niklas
- [ ] RuleTest -> Niklas