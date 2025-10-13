# Commit Message Template
Um Commit-Messages ordentlich und sauber zu halten, bitte Commits immer nach folgenden Schema aufbauen:
```markdown
type(Phase-Component-Me): Subject
```

## Beispiel
```markdown
docs(Planung-Prep-TS): Commit-Message Template erstellt
```
Lasst mich das kurz erklären:
### Type
Type ist die Art der Änderung. Sie kann in folgende Kategorien fallen:
- `feat`: Neues Feature
- `fix`: Fehler behoben
- `docs`: Änderungen an der Dokumentation
- `test`: Tests angepasst oder hinzugefügt
- `chore`: Arbeiten, die nicht am Code durchgeführt werden

### Scope
In die Klammern kommen folgende Infos:
- Phase: die Projektphase, zu der der Commit zuzuordnen ist. Projektphasen schaut bitte in [Roadmap.md](./Roadmap.md) nach.
- Component: Teilschritt der Projektphase. Auch diese bitte in [Roadmap.md](./Roadmap.md) nachschauen.
- Me: Eure Initialen,

### Subject
Kurze Beschreibung der Änderung. Bitte nicht mit einem Punkt beenden.
Beispiel: `Tippfehler in ReadMe.md korrigiert`.
Darunter detailliert gern, welche Änderungen genau vorgenommen wurden. Dies kann zb beinhalten, dass ihr kurz schreibt, welche Methoden in welcher Klasse geändert wurden.

