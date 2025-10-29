```mermaid
%%{init: {  "themeVariables": {"width": 2200px}}%%
gantt
    title Projekt-Zeitplan: Sudoku Solver
    dateFormat  YYYY-MM-DD HH:mm
    axisFormat %d.%m.%Y

    section Initialisierungsphase
        Projekt-Kickoff :done, milestone,Projekt-Kickoff, 2025-10-14 18:00, 0d
        Klassendesign:def, after Projekt-Kickoff, 1d
        UML-Entwurf :design, after def, 36h

    section Entwicklungs- & Testphase
        Test-Case Entwicklung :tests, after design, 2d
        Implementierung der Kernlogik :impl, after tests, 3d
        Adding Rules:rules, after impl, 2d
        Integration & Bugfixing :bugs, after rules, 3d
        Feature Complete :milestone, fc, after bugs, 0d

    section Abschlussphase
        Finalisierung der Code-Doku :doc, after bugs, 4d
        Erstellung der Anleitungen :guides, after fc, 1d
        Code Review & Refactoring :review, after guides, 1d
        Finale Abgabe :crit, milestone, 2025-11-02 10:00, 0d
```

# Tasklist:
### Planung
- [X] Aufgaben definieren
- [X] **Klassen/Methoden definieren** (*Def*)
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

### Entwicklungs- & Testphase (EnTe)
##### tests
- [ ] FieldTest -> Tobi
- [ ] GridTest -> Tobi
- [ ] IOTest -> Tom S.
- [ ] FormatterTest -> Tom S.
- [ ] RulesLawyerTest -> Tom S.
- [ ] InteracterTest -> Tom H.
- [ ] StatsTest -> Tom H.
- [ ] Interface iRuleTest -> Niklas
- [ ] RuleTest -> Niklas

### Abschlussphase (apha)
- [ ] Finalisierung der Code-Doku (**doc**)
- [ ] UML Diagramm aktualisieren (**uml**)
- [ ] Erstellung der Anleitungen (**guides**)
- [ ] Code Review & Refactoring (**review**)
- [ ] Finale Abgabe