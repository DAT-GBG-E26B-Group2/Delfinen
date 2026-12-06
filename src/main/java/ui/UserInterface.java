package ui;

import domainmodel.Controller;
import domainmodel.CompetitionResult;
import domainmodel.TrainingResult;
import domainmodel.Member;
import domainmodel.enums.MembershipStatus;
import domainmodel.enums.AgeGroup;
import domainmodel.enums.Discipline;
import domainmodel.enums.MemberType;

import java.io.FileNotFoundException;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;
import java.util.Scanner;
import java.util.Set;
import java.util.HashSet;

public class UserInterface {

    private static final String RESET = "\u001B[0m";
    private static final String GREEN = "\u001B[32m";
    private static final String BLUE = "\u001B[34m";
    private static final String RED = "\u001B[31m";
    private static final String YELLOW = "\u001B[33m";

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd-MM-uuuu")
                    .withResolverStyle(ResolverStyle.STRICT);

    private final Scanner scanner;
    private final Controller controller;

    public UserInterface() {
        this(new Controller());
    }

    public UserInterface(Controller controller) {
        this.controller = controller;
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        if (!loadData()) {
            return;
        }

        boolean running = true;

        while (running) {
            showMainMenu();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> showChairmanMenu();
                case "2" -> showTreasurerMenu();
                case "3" -> showCoachMenu();
                case "0" -> {
                    if (saveData()) {
                        running = false;
                        System.out.println(BLUE + "Programmet er afsluttet." + RESET);
                    }
                }
                default -> showInvalidChoice();
            }
        }
    }

    private void showMainMenu() {
        showHeader("DELFINEN");
        System.out.println("1. Formand");
        System.out.println("2. Kasserer");
        System.out.println("3. Træner");
        System.out.println();
        System.out.println("0. Afslut");
        showFooter();
    }

    private void showChairmanMenu() {
        boolean running = true;

        while (running) {
            showHeader("FORMAND");
            System.out.println("1. Opret medlem");
            System.out.println("2. Vis alle medlemmer");
            System.out.println();
            System.out.println("0. Tilbage");
            showFooter();

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> createMember();
                case "2" -> showNotImplemented();
                case "0" -> running = false;
                default -> showInvalidChoice();
            }
        }
    }

    private void createMember() {

        showHeader("OPRET MEDLEM");

        System.out.print("Navn: ");
        String name = scanner.nextLine().trim();

        if (name.isBlank() || name.contains(";")) {
            System.out.println(RED + "Ugyldigt navn." + RESET);
            return;
        }

        System.out.print("Fødselsdato (dd-mm-åååå): ");

        LocalDate dateOfBirth;

        try {
            dateOfBirth = LocalDate.parse(
                    scanner.nextLine().trim(), DATE_FORMAT
            );
        } catch (DateTimeParseException e) {
            System.out.println(RED + "Ugyldig fødselsdato." + RESET);
            return;
        }

        if (dateOfBirth.isAfter(LocalDate.now())) {
            System.out.println(RED
                    + "Fødselsdato må ikke være i fremtiden."
                    + RESET);
            return;
        }

        System.out.println("1. Aktiv");
        System.out.println("2. Passiv");

        int statusChoice = readInt("Medlemsstatus: ");

        MembershipStatus membershipStatus;
        MemberType memberType = null;
        Set<Discipline> disciplines = Set.of();

        switch (statusChoice) {
            case 1 -> membershipStatus = MembershipStatus.ACTIVE;
            case 2 -> membershipStatus = MembershipStatus.PASSIVE;
            default -> {
                showInvalidChoice();
                return;
            }
        }

        if (membershipStatus == MembershipStatus.ACTIVE) {

            System.out.println("1. Motionist");
            System.out.println("2. Konkurrencesvømmer");

            int typeChoice = readInt("Medlemstype: ");

            switch (typeChoice) {
                case 1 -> memberType = MemberType.RECREATIONAL;
                case 2 -> memberType = MemberType.COMPETITIVE;
                default -> {
                    showInvalidChoice();
                    return;
                }
            }

            if (memberType == MemberType.COMPETITIVE) {
                disciplines = readDisciplines();
            }
        }

        try {
            Member member = controller.createMember(
                    name,
                    dateOfBirth,
                    membershipStatus,
                    memberType,
                    disciplines
            );

            System.out.println(GREEN
                    + "Medlem oprettet: " + member.getName()
                    + RESET);

            System.out.println("Medlemsnummer: "
                    + member.getMemberId());

        } catch (IllegalArgumentException e) {
            System.out.println(RED + e.getMessage() + RESET);

        } catch (FileNotFoundException e) {
            System.out.println(RED
                    + "Medlemmet kunne ikke gemmes."
                    + RESET);
        }
    }

    private void showTreasurerMenu() {
        boolean running = true;

        while (running) {
            showHeader("KASSERER");
            System.out.println("1. Beregn kontingent");
            System.out.println("2. Vis forventet indtægt");
            System.out.println("3. Registrer betaling");
            System.out.println("4. Vis medlemmer i restance");
            System.out.println("5. Se betalingsstatus");
            System.out.println();
            System.out.println("0. Tilbage");
            showFooter();

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> showMembershipFeeMenu();
                case "2" -> System.out.println("Forventet årlig kontingentindtægt: "
                        + controller.getExpectedAnnualIncome() + " kr.");
                case "3" -> registerPayment();
                case "4" -> showMembersInArrears();
                case "5" -> showPaymentStatus();
                case "0" -> running = false;
                default -> showInvalidChoice();
            }
        }
    }

    private void registerPayment() {
        int id = readInt("Medlemsnummer: ");
        try {
            if (controller.registerPayment(id)) {
                System.out.println("Betaling registreret for i år.");
            } else {
                System.out.println("Medlemmet har allerede betalt for i år.");
            }
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    private void showPaymentStatus() {
        int id = readInt("Medlemsnummer: ");
        Member member = controller.findMember(id);
        if (member == null) {
            System.out.println("Der er intet medlem med nummer " + id + ".");
            return;
        }
        String status = controller.hasPaid(id) ? "Betalt" : "Ubetalt";
        System.out.println(member.getName() + " – kontingent i år: " + status);
    }

    private void showMembersInArrears() {
        List<Member> members = controller.getMembersInArrears();
        if (members.isEmpty()) {
            System.out.println("Ingen medlemmer mangler at betale for i år.");
            return;
        }
        System.out.println("Medlemmer der mangler at betale for i år:");
        for (Member member : members) {
            System.out.println(member.getMemberId() + " – " + member.getName());
        }
    }

    private void showMembershipFeeMenu() {
        boolean running = true;

        while (running) {
            showHeader("KONTINGENT");
            System.out.println("1. Se kontingent for et medlemsnummer");
            System.out.println("2. Beregn kontingent ud fra status og fødselsdato");
            System.out.println();
            System.out.println("0. Tilbage");
            showFooter();

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> showMemberFee();
                case "2" -> calculateFee();
                case "0" -> running = false;
                default -> showInvalidChoice();
            }
        }
    }

    private void showMemberFee() {
        int id = readInt("Medlemsnummer: ");
        Member member = controller.findMember(id);

        if (member == null) {
            System.out.println("Der er intet medlem med nummer " + id + ".");
            return;
        }

        int fee = controller.calculateFee(member);
        System.out.println("Kontingent for " + member.getName()
                + ": " + fee + " kr. om året.");
    }

    private void calculateFee() {
        int choice = readInt("1. Aktiv  2. Passiv: ");

        while (choice != 1 && choice != 2) {
            choice = readInt("Vælg 1 for aktiv eller 2 for passiv: ");
        }

        MembershipStatus status = choice == 1
                ? MembershipStatus.ACTIVE
                : MembershipStatus.PASSIVE;

        while (true) {
            System.out.print("Fødselsdato (dd-mm-åååå): ");

            try {
                LocalDate birthDate = LocalDate.parse(scanner.nextLine().trim(), DATE_FORMAT);
                int fee = controller.calculateFee(status, birthDate);
                System.out.println("Kontingent: " + fee + " kr. om året.");
                return;
            } catch (DateTimeParseException e) {
                System.out.println("Ugyldig dato. Skriv fx 24-11-2008.");
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);

            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Skriv et helt tal.");
            }
        }
    }

    private void showCoachMenu() {
        boolean running = true;

        while (running) {
            showHeader("TRÆNER");
            System.out.println("1. Vis svømmehold");
            System.out.println("2. Registrer træningstid");
            System.out.println("3. Registrer stævneresultat");
            System.out.println("4. Vis medlemsresultater");
            System.out.println("5. Vis de fem hurtigste svømmere");
            System.out.println();
            System.out.println("0. Tilbage");
            showFooter();

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> showSwimmingTeams();
                case "2" -> registerTrainingTime();
                case "3" -> registerCompetitionResult();
                case "4" -> showMemberResults();
                case "5" -> showNotImplemented();
                case "0" -> running = false;
                default -> showInvalidChoice();
            }
        }
    }

    private void registerTrainingTime() {
        int memberId = readInt("Medlemsnummer: ");
        Discipline discipline = readDiscipline();
        if (discipline == null) {
            showInvalidChoice();
            return;
        }

        try {
            System.out.print("Træningsdato (dd-mm-åååå): ");
            LocalDate date = LocalDate.parse(scanner.nextLine().trim(), DATE_FORMAT);
            System.out.print("Tid i sekunder (fx 65.32): ");
            double time = Double.parseDouble(scanner.nextLine().trim().replace(',', '.'));
            if (controller.registerTrainingTime(memberId, discipline, date, time)) {
                System.out.println("Ny bedste tid: " + formatTime(time));
            } else {
                System.out.println("Tiden er den samme eller langsommere. Den gamle rekord beholdes.");
            }
        } catch (DateTimeParseException e) {
            System.out.println("Ugyldig dato. Skriv fx 03-12-2026.");
        } catch (NumberFormatException e) {
            System.out.println("Ugyldig tid. Skriv tiden i sekunder, fx 65.32.");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    private Discipline readDiscipline() {
        System.out.println("1. Butterfly  2. Crawl  3. Rygcrawl  4. Brystsvømning");
        return switch (readInt("Disciplin: ")) {
            case 1 -> Discipline.BUTTERFLY;
            case 2 -> Discipline.CRAWL;
            case 3 -> Discipline.BACKSTROKE;
            case 4 -> Discipline.BREASTSTROKE;
            default -> null;
        };
    }
    private Set<Discipline> readDisciplines() {
        Set<Discipline> disciplines = new HashSet<>();

        while (true) {
            System.out.println("\nValgte discipliner: " + disciplines);
            System.out.println("1. Butterfly");
            System.out.println("2. Crawl");
            System.out.println("3. Rygcrawl");
            System.out.println("4. Brystsvømning");
            System.out.println("0. Afslut valg");

            int choice = readInt("Indtast valg: ");

            if (choice == 0) {
                if (disciplines.isEmpty()) {
                    System.out.println(RED + "Du skal vælge mindst én disciplin." + RESET);
                    continue;
                }

                return disciplines;
            }

            Discipline discipline = switch (choice) {
                case 1 -> Discipline.BUTTERFLY;
                case 2 -> Discipline.CRAWL;
                case 3 -> Discipline.BACKSTROKE;
                case 4 -> Discipline.BREASTSTROKE;
                default -> null;
            };

            if (discipline == null) {
                showInvalidChoice();
                continue;
            }

            if (disciplines.add(discipline)) {
                System.out.println(GREEN + "Disciplin tilføjet." + RESET);
            } else {
                System.out.println(YELLOW + "Disciplinen er allerede valgt." + RESET);
            }
        }
    }

    private void registerCompetitionResult() {
        int memberId = readInt("Medlemsnummer: ");
        System.out.print("Stævnets navn: ");
        String eventName = scanner.nextLine().trim();
        Discipline discipline = readDiscipline();
        if (discipline == null) {
            showInvalidChoice();
            return;
        }

        try {
            System.out.print("Stævnedato (dd-mm-åååå): ");
            LocalDate date = LocalDate.parse(scanner.nextLine().trim(), DATE_FORMAT);
            System.out.print("Tid i sekunder (fx 62.50): ");
            double time = Double.parseDouble(scanner.nextLine().trim().replace(',', '.'));
            int placement = readInt("Placering: ");
            controller.registerCompetitionResult(memberId, discipline, date, time, eventName, placement);
            System.out.println("Stævneresultat registreret.");
        } catch (DateTimeParseException e) {
            System.out.println("Ugyldig dato. Skriv fx 28-11-2026.");
        } catch (NumberFormatException e) {
            System.out.println("Ugyldig tid. Skriv tiden i sekunder, fx 62.50.");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    private void showMemberResults() {
        int memberId = readInt("Medlemsnummer: ");
        Member member = controller.findMember(memberId);
        if (member == null) {
            System.out.println("Der er intet medlem med nummer " + memberId + ".");
            return;
        }

        showHeader("RESULTATER – " + member.getName());
        List<TrainingResult> training = controller.getTrainingResultsForMember(memberId);
        List<CompetitionResult> competitions = controller.getCompetitionResultsForMember(memberId);
        if (training.isEmpty() && competitions.isEmpty()) {
            System.out.println("Der er ingen resultater for medlemmet endnu.");
            return;
        }

        System.out.println("Bedste træningstider:");
        if (training.isEmpty()) {
            System.out.println("Ingen træningstider.");
        }
        for (TrainingResult result : training) {
            System.out.println(result.getDiscipline() + " – " + formatTime(result.getTime())
                    + " – " + result.getDate().format(DATE_FORMAT));
        }

        System.out.println("Stævneresultater:");
        if (competitions.isEmpty()) {
            System.out.println("Ingen stævneresultater.");
        }
        for (CompetitionResult result : competitions) {
            System.out.println(result.getEventName() + " – " + result.getDate().format(DATE_FORMAT)
                    + " – " + result.getDiscipline() + " – " + formatTime(result.getTime())
                    + " – placering " + result.getPlacement());
        }
    }

    private void showSwimmingTeams() {
        showHeader("SVØMMEHOLD");

        showSwimmingTeam(AgeGroup.JUNIOR, "Juniorhold");
        System.out.println();
        showSwimmingTeam(AgeGroup.SENIOR, "Seniorhold");

        showFooter();
    }

    private void showSwimmingTeam(AgeGroup ageGroup, String teamName) {
        List<Member> swimmingTeam = controller.getSwimmingTeam(ageGroup);

        System.out.println(teamName + " ("+ swimmingTeam.size() + " medlemmer)");

        if (swimmingTeam.isEmpty()) {
            System.out.println("Ingen konkurrencesvømmere på holdet.");
            return;
        }

        for (Member member: swimmingTeam) {
            System.out.println("Medlemsnummer: " +member.getMemberId());
            System.out.println("Navn: " +member.getName());
            System.out.println("Alder: " +member.getAge());
            System.out.println("Discipliner: " +member.getDisciplines());
            System.out.println();
        }
    }

    private void showHeader(String title) {
        System.out.println();
        System.out.println(GREEN + "========== " + title + " ==========" + RESET);
        System.out.println();
    }

    private void showFooter() {
        System.out.println();
        System.out.println(GREEN + "================================" + RESET);
        System.out.print("Vælg en mulighed: ");
    }

    private boolean loadData() {
        try {
            controller.loadData();
            System.out.println(BLUE + "Data er indlæst." + RESET);
            return true;
        } catch (FileNotFoundException e) {
            System.out.println(RED + "Kunne ikke indlæse data." + RESET);
        } catch (IllegalArgumentException | DateTimeException e) {
            System.out.println(RED + "Datafilen indeholder ugyldige oplysninger." + RESET);
        }

        return false;
    }

    private boolean saveData() {
        try {
            controller.saveData();
            System.out.println(BLUE + "Data er gemt." + RESET);
            return true;
        } catch (FileNotFoundException e) {
            System.out.println(RED + "Kunne ikke gemme data." + RESET);
            return false;
        }
    }

    private void showInvalidChoice() {
        System.out.println(RED + "Ugyldigt valg. Prøv igen." + RESET);
    }

    private void showNotImplemented() {
        System.out.println(YELLOW + "Funktionen er ikke implementeret endnu." + RESET);
    }

    // Formats seconds as minutes, seconds and hundredths
    private String formatTime(double time) {
        long totalHundredths = Math.round(time * 100);

        long minutes = totalHundredths / 6000;
        long seconds = (totalHundredths / 100) % 60;
        long hundredths = totalHundredths % 100;

        return String.format("%02d:%02d.%02d",
                minutes, seconds, hundredths);
    }
}