
# Delfinen – Svømmeklub

Et Java-projekt udviklet som en del af første semester på datamatikeruddannelsen.

## Projektbeskrivelse

Delfinen er et konsolbaseret administrationssystem til en svømmeklub.

Systemet skal understøtte tre brugerroller:

- **Formand:** Oprettelse og administration af medlemmer.
- **Kasserer:** Beregning af kontingent, registrering af betalinger og oversigt over restancer.
- **Træner:** Administration af konkurrencesvømmere, træningstider og stævneresultater.

Projektet udvikles med fokus på objektorienteret programmering, samarbejde, Scrum og Git.

## Projektgruppe

| Fornavn | GitHub-brugernavn |
|---|---|
| Dainis | DainisM |
| Mathis | Mazze0 |
| Cennet | Rosaxyz |


## Teknologier

- Java
- Maven
- JUnit 5
- IntelliJ IDEA
- Git og GitHub
- GitHub Projects

## Funktionalitet

Projektet skal opfylde 14 obligatoriske krav (F1–F14), herunder:

- Medlemsregistrering og unikke medlemsnumre
- Medlemsoversigt
- Kontingentberegning og betalinger
- Restanceliste
- Junior- og seniorhold
- Svømmediscipliner
- Træningstider og personlige rekorder
- Stævneresultater
- Top 5-lister
- Lagring af data i tekstfiler

## Obligatoriske krav

| Krav | User Stories |Beskrivelse | Status |
|---|---|---|---|
| F1 | US-01 | Oprettelse af medlemmer | ✅ Implementeret |
| F2 | US-03 |Valg af svømmediscipliner | ✅ Implementeret |
| F3 | US-1, US-4 |Unikke medlemsnumre | ✅ Implementeret |
| F4 | US-2 |Medlemsoversigt | ✅ Implementeret |
| F5 | US-5 |Beregning af kontingent | ✅ Implementeret |
| F6 | US-6 |Forventet årlig kontingentindtægt | ✅ Implementeret |
| F7 | US-7 |Registrering af kontingentbetaling | ✅ Implementeret |
| F8 | US-8 |Oversigt over restancer | ✅ Implementeret |
| F9 | US-10|Junior- og seniorhold | ✅ Implementeret |
| F10 | US-11 |Registrering af bedste træningstider | ✅ Implementeret |
| F11 | US-12 |Registrering af stævneresultater | ✅ Implementeret |
| F12 | US-13 |Oversigt over en svømmers resultater | ✅ Implementeret |
| F13 | US-15 |Top 5 pr. disciplin og aldersgruppe | ✅ Implementeret |
| F14 | US-04. US-09, US-14|Lagring og indlæsning af data | ✅ Implementeret |

## Udvidelser

| User story | Beskrivelse | Status |
|---|---|---|
| US16 | Redigering af medlem | ✅ Implementeret |
| US17 | Sletning af medlem | ✅ Implementeret |
| US18 | Nyt kontingentår | Ikke implementeret  |

## Installation og kørsel

1. Clone repository fra GitHub.
2. Åbn projektet i IntelliJ IDEA.
3. Sørg for, at den korrekte JDK er installeret.
4. Lad IntelliJ indlæse Maven-projektet.
5. Kør programmets `Main`-klasse.

Kørselsvejledningen opdateres, efterhånden som projektet udvikles.

## Projektstruktur

- `src/main/java/` – Java-kildekode
- `src/test/java/` – JUnit-tests
- `docs/` – Projektdokumentation
- `pom.xml` – Maven-konfiguration

## Arbejdsmetode

Vi anvender Scrum med to sprints:

- **Sprint 1:** 18.–30. november 2026
- **Sprint 2:** 1.–8. december 2026

Vi arbejder med user stories, et fælles Scrum-board og én Git-branch pr. user story.

## Dokumentation

Dokumentationen samles i mappen `docs/` og omfatter blandt andet:

- Team Canvas
- Domænemodel
- User stories og acceptkriterier
- Designklassediagram
- Øvrig projektdokumentation
