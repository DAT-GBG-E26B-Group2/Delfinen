
# Designklassediagram

Klassediagram over Delfinen med de vigtigste attributter, metoder og relationer mellem klasserne.

```mermaid
classDiagram
    direction TB

    class Main {
        +main(String[] args) void$
    }

    namespace ui {
        class UserInterface {
            -Scanner scanner
            -Controller controller
            +start() void
            -showMainMenu() void
            -showChairmanMenu() void
            -showTreasurerMenu() void
            -showCoachMenu() void
            -showTopFiveMenu() void
            -showDisciplineMenu(AgeGroup ageGroup) void
            -showSwimmingTeam(AgeGroup ageGroup, String teamName) void
            -createMember() void
            -showAllMembers() void
            -readDisciplines() Set~Discipline~
            -editMember() void
            -removeMember() void
            -showMembershipFeeMenu() void
            -registerPayment() void
            -showPaymentStatus() void
            -showMembersInArrears() void
            -showSwimmingTeams() void
            -registerTrainingTime() void
            -registerCompetitionResult() void
            -showMemberResults() void
            -showTopFiveSwimmers(AgeGroup ageGroup, Discipline discipline) void
        }
    }

    namespace domainmodel {
        class Controller {
            -SwimmingClub swimmingClub
            -FileHandler fileHandler
            +loadData() void
            +saveData() void
            +createMember(String name, LocalDate dateOfBirth, MembershipStatus membershipStatus, MemberType memberType, Set~Discipline~ disciplines) Member
            +getMembers() List~Member~
            +findMember(int memberId) Member
            +removeMember(int memberId) void
            +editMemberName(int memberId, String name) void
            +editDateOfBirth(int memberId, LocalDate dateOfBirth) void
            +changeMemberToPassive(int memberId) void
            +changeMemberToRecreational(int memberId) void
            +changeMemberToCompetitive(int memberId, Discipline discipline) void
            +addMemberDiscipline(int memberId, Discipline discipline) void
            +removeMemberDiscipline(int memberId, Discipline discipline) void
            +calculateFee(Member member) int
            +calculateFee(MembershipStatus status, LocalDate birthDate) int
            +getExpectedAnnualIncome() int
            +registerPayment(int memberId) boolean
            +hasPaid(int memberId) boolean
            +getMembersInArrears() List~Member~
            +getSwimmingTeam(AgeGroup ageGroup) List~Member~
            +registerTrainingTime(int memberId, Discipline discipline, LocalDate date, double time) boolean
            +registerCompetitionResult(int memberId, Discipline discipline, LocalDate date, double time, String eventName, int placement) void
            +getTrainingResultsForMember(int memberId) List~TrainingResult~
            +getCompetitionResultsForMember(int memberId) List~CompetitionResult~
            +getTopFiveSwimmers(AgeGroup ageGroup, Discipline discipline) List~TrainingResult~
        }

        class SwimmingClub {
            -List~Member~ members
            -List~Payment~ payments
            -List~TrainingResult~ trainingResults
            -List~CompetitionResult~ competitionResults
            -int nextMemberId
            +createMember(String name, LocalDate dateOfBirth, MembershipStatus membershipStatus, MemberType memberType, Set~Discipline~ disciplines) Member
            -validateSwimResult(int memberId, Discipline discipline, LocalDate date, double time) void
            +getMembers() List~Member~
            +findMember(int memberId) Member
            +removeMember(int memberId) void
            +calculateExpectedAnnualIncome(LocalDate date) int
            +registerPayment(int memberId, int year) boolean
            +hasPaid(int memberId, int year) boolean
            +getMembersInArrears(int year) List~Member~
            +getSwimmingTeam(AgeGroup ageGroup) List~Member~
            +registerTrainingTime(int memberId, Discipline discipline, LocalDate date, double time) boolean
            +registerCompetitionResult(int memberId, Discipline discipline, LocalDate date, double time, String eventName, int placement) void
            +getTrainingResultsForMember(int memberId) List~TrainingResult~
            +getCompetitionResultsForMember(int memberId) List~CompetitionResult~
            +getTopFiveSwimmers(AgeGroup ageGroup, Discipline discipline) List~TrainingResult~
        }

        class Member {
            -int memberId
            -String name
            -LocalDate dateOfBirth
            -MembershipStatus membershipStatus
            -MemberType memberType
            -Set~Discipline~ disciplines
            +getAge() int
            +getAgeGroup() AgeGroup
            +isActive() boolean
            +isCompetitive() boolean
            +changeToPassive() void
            +changeToRecreational() void
            +changeToCompetitive(Discipline discipline) void
            +addDisciplines(Discipline discipline) void
            +removeDisciplines(Discipline discipline) void
        }

        class MembershipFee {
            -int PASSIVE_FEE$
            -int ACTIVE_UNDER_18_FEE$
            -int ACTIVE_18_TO_59_FEE$
            -int ACTIVE_60_PLUS_FEE$
            +calculate(Member member, LocalDate date) int$
            +calculate(MembershipStatus status, LocalDate birthDate, LocalDate date) int$
        }

        class Payment {
            -int memberId
            -int year
            -boolean paid
            +isPaid() boolean
            +setPaid(boolean paid) void
        }

        class TrainingResult {
            -int memberId
            -Discipline discipline
            -LocalDate date
            -double time
        }

        class CompetitionResult {
            -int memberId
            -Discipline discipline
            -LocalDate date
            -double time
            -String eventName
            -int placement
        }
    }

    namespace enums {
class MembershipStatus {
<<enumeration>>
ACTIVE
PASSIVE
}

class MemberType {
<<enumeration>>
RECREATIONAL
COMPETITIVE
}

class AgeGroup {
<<enumeration>>
JUNIOR
SENIOR
}

class Discipline {
<<enumeration>>
BUTTERFLY
CRAWL
BACKSTROKE
BREASTSTROKE
}
    }

namespace datasource {
class FileHandler {
-String membersFile
-String paymentsFile
-String trainingResultsFile
-String competitionResultsFile
+saveMembers(SwimmingClub club) void
+loadMembers(SwimmingClub club) void
+savePayments(SwimmingClub club) void
+loadPayments(SwimmingClub club) void
+saveTrainingResults(SwimmingClub club) void
+loadTrainingResults(SwimmingClub club) void
+saveCompetitionResults(SwimmingClub club) void
+loadCompetitionResults(SwimmingClub club) void
        }
    }

Main ..> UserInterface
Main ..> Controller

UserInterface --> "1" Controller
Controller --> "1" SwimmingClub
Controller *-- "1" FileHandler

SwimmingClub "1" o-- "0..*" Member
SwimmingClub "1" o-- "0..*" Payment
SwimmingClub "1" o-- "0..*" TrainingResult
SwimmingClub "1" o-- "0..*" CompetitionResult

SwimmingClub ..> MembershipFee
Controller ..> MembershipFee

Member "1" -- "0..*" Payment
Member "1" -- "0..*" TrainingResult
Member "1" -- "0..*" CompetitionResult

Member --> "1" MembershipStatus
Member --> "0..1" MemberType
Member --> "0..4" Discipline
Member ..> AgeGroup

TrainingResult --> "1" Discipline
CompetitionResult --> "1" Discipline

MembershipFee ..> Member
MembershipFee ..> MembershipStatus

SwimmingClub ..> AgeGroup
SwimmingClub ..> Discipline

FileHandler ..> SwimmingClub
FileHandler ..> Member
FileHandler ..> Payment
FileHandler ..> TrainingResult
FileHandler ..> CompetitionResult
```

## Klassernes ansvar

| Klasse | Ansvar |
|---|---|
| Main | Starter programmet. |
| UserInterface | Viser menuer og håndterer brugerinput og output. |
| Controller | Forbinder brugergrænsefladen med forretningslogikken og filhåndteringen. |
| SwimmingClub | Administrerer medlemmer, betalinger og svømmeresultater. |
| Member | Indeholder medlemsoplysninger og håndterer medlemsformer og discipliner. |
| MembershipFee | Beregner kontingent ud fra alder og medlemsstatus. |
| Payment | Indeholder betalingsstatus for et medlem og et år. |
| TrainingResult | Indeholder et medlems bedste træningstid i en disciplin. |
| CompetitionResult | Indeholder et medlems stævneresultat. |
| FileHandler | Gemmer og indlæser data i CSV-filer. |
| MembershipStatus | Definerer aktivt og passivt medlemskab. |
| MemberType | Definerer motionist og konkurrencesvømmer. |
| AgeGroup | Definerer junior og senior. |
| Discipline | Definerer de fire svømmediscipliner. |

## Bemærkninger

- Getters, setters, konstruktører og mindre hjælpemetoder er udeladt for at gøre diagrammet mere overskueligt.
- Programmet anvender ikke klassearv.
- Betalinger og svømmeresultater er knyttet til medlemmer via `memberId` og ikke direkte objektreferencer.
- JUnit-testklasser er ikke medtaget.
- Pakken `enums` i diagrammet svarer til Java-pakken `domainmodel.enums`.
- Kun de vigtigste afhængigheder er vist.
- Passive medlemmer har ingen medlemstype eller discipliner.
- Konkurrencesvømmere har mellem én og fire discipliner.