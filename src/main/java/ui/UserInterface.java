package ui;

import domainmodel.Controller;
import domainmodel.Member;
import domainmodel.enums.Discipline;
import domainmodel.enums.MemberType;
import domainmodel.enums.MembershipStatus;

import java.io.FileNotFoundException;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;
import java.util.Scanner;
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
            System.out.println("3. Rediger medlem");
            System.out.println("4. Udmeld medlem");
            System.out.println();
            System.out.println("0. Tilbage");
            showFooter();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1", "2" -> showNotImplemented();
                case "3" -> editMember();
                case "4" -> removeMember();
                case "0" -> running = false;
                default -> showInvalidChoice();
            }
        }
    }
    // Displays editMember
    private void editMember() {
        showHeader("REDIGER MEDLEM");
        System.out.print("Indtast medlems-ID (Enter for at annullere): ");
        String input = scanner.nextLine();

        if (input.isBlank()) {
            return;
        }

        int memberId;
        try {
            memberId = Integer.parseInt(input.trim());
        } catch (NumberFormatException e) {
            System.out.println(RED + "Ugyldigt medlems-ID." + RESET);
            return;
        }
        Member member = controller.findMemberById(memberId);
        if (member == null) {
            System.out.println(RED + "Medlemmet blev ikke fundet." + RESET);
            return;
        }
        boolean running = true;

        while (running) {
            System.out.println("Redigere medlem: " + member.getName());
            System.out.println("1: Rediger navn");
            System.out.println("2: Rediger fødselsdato");
            System.out.println("3: Rediger medlemsstatus");
            System.out.println("4: Rediger medlemstype");
            System.out.println("5: Tilføj disciplin");
            System.out.println("6: Fjern disciplin");
            System.out.println("0: Tilbage");
            showFooter();
            String option = scanner.nextLine();

            switch (option) {
                case "1" -> editName(memberId);
                case "2" -> editBirthDate(memberId);
                case "3" -> editMemberShipStatus(memberId);
                case "4" -> editMemberShipType(memberId);
                case "5" -> addDiscipline(memberId);
                case "6" -> removeDiscipline(memberId);
                case "0" -> running = false;
                default -> showInvalidChoice();
            }
        }
    }
    // Displays editName
    private void editName(int memberId) {
        System.out.print("Indtast nyt navn(Efterlad blank for at retunere): ");
        String newName = scanner.nextLine();
        if(newName.isBlank()){
            return;
        }
        try {
            controller.editMemberName(memberId, newName);
            System.out.println(GREEN + "Navnet er blevet ændret!" + RESET);
        } catch (FileNotFoundException e) {
            System.out.println(RED + "Kunne ikke gemme ændringen." + RESET);
        }
    }
    // Displays editBirthDate
    private void editBirthDate(int memberId) {
        System.out.print("Indtast ny fødselsdato(yyyy-MM-dd; Efterlad blank for at retunere): ");
        String input = scanner.nextLine();
        if(input.isBlank()){
            return;
        }
        try {
            LocalDate newBirthDate = LocalDate.parse(input);
            if (newBirthDate.isAfter(LocalDate.now())) {
                System.out.println(RED + "Fødselsdatoen må ikke ligge i fremtiden." + RESET);
                return;
            }
            controller.editDateOfBirth(memberId, newBirthDate);
            System.out.println(GREEN + "Fødselsdatoen er blevet ændret!" + RESET);
        }
        catch (FileNotFoundException e) {
            System.out.println(RED + "Kunne ikke gemme ændringen." + RESET);
        }
        catch (DateTimeParseException e) {
            System.out.println(RED + "Ugyldig dato" + RESET);
        }
    }
    // Displays editMemberShipStatus
    private void editMemberShipStatus(int memberId) {
        System.out.print("Indtast ny medlemsstatus; Active/Passive - (Efterlad blank for at retunere): ");
        String input = scanner.nextLine();
        if(input.isBlank()){
            return;
        }
        try {
            MembershipStatus newStatus = MembershipStatus.valueOf(input.trim().toUpperCase());
            controller.editMembershipStatus(memberId, newStatus);
            System.out.println(GREEN + "Medlemsstatus er blevet ændret!" + RESET);
        } catch (FileNotFoundException e) {
            System.out.println(RED + "Kunne ikke gemme ændringen." + RESET);
        }
        catch (IllegalArgumentException e) {
            System.out.println(RED + "Ugyldig svar mulighed" + RESET);
        }
    }
    // Displays editMemberShipType
    private void editMemberShipType(int memberId) {
        System.out.print("Indtast ny medlemstype; Recreational/Competitive - (Efterlad blank for at retunere): ");
        String input = scanner.nextLine();
        if(input.isBlank()){
            return;
        }
        try {
            MemberType newStatus = MemberType.valueOf(input.trim().toUpperCase());
            controller.editMembertype(memberId, newStatus);
            System.out.println(GREEN + "Medlemstype er blevet ændret!" + RESET);
        } catch (FileNotFoundException e) {
            System.out.println(RED + "Kunne ikke gemme ændringen." + RESET);
        }
        catch (IllegalArgumentException e) {
            System.out.println(RED + "Ugyldig svar mulighed" + RESET);
        }
    }
    // Displays addDiscipline
    private void addDiscipline(int memberId) {
        System.out.print("Indtast ønskede disciplin: BUTTERFLY; CRAWL; BACKSTROKE; BREASTSTROKE - (Efterlad blank for at retunere): ");
        String input = scanner.nextLine();
        if(input.isBlank()){
            return;
        }
        try {
            Discipline newStatus = Discipline.valueOf(input.trim().toUpperCase());
            controller.addMemberDiscipline(memberId, newStatus);
            System.out.println(GREEN + "Disciplin er blevet tilføjet!" + RESET);
        } catch (FileNotFoundException e) {
            System.out.println(RED + "Kunne ikke gemme ændringen." + RESET);
        }
        catch (IllegalArgumentException e) {
            System.out.println(RED + "Ugyldig svar mulighed" + RESET);
        }
    }
    // Displays removeDiscipline
    private void removeDiscipline(int memberId) {
        System.out.print("Indtast ønskede disciplin: BUTTERFLY; CRAWL; BACKSTROKE; BREASTSTROKE - (Efterlad blank for at retunere): ");
        String input = scanner.nextLine();
        if(input.isBlank()){
            return;
        }
        try {
            Discipline newStatus = Discipline.valueOf(input.trim().toUpperCase());
            controller.removeMemberDiscipline(memberId, newStatus);
            System.out.println(GREEN + "Disciplin er blevet slettet!" + RESET);
        } catch (FileNotFoundException e) {
            System.out.println(RED + "Kunne ikke gemme ændringen." + RESET);
        }
        catch (IllegalArgumentException e) {
            System.out.println(RED + "Ugyldig svar mulighed" + RESET);
        }
    }
    private void removeMember () {
        showHeader("SLET MEDLEM");
        System.out.print("Indtast medlems-ID (Enter for at annullere): ");
        String input = scanner.nextLine();

        if (input.isBlank()) {
            return;
        }

        int memberId;
        try {
            memberId = Integer.parseInt(input.trim());
        } catch (NumberFormatException e) {
            System.out.println(RED + "Ugyldigt medlems-ID." + RESET);
            return;
        }
        Member member = controller.findMemberById(memberId);
        if (member == null) {
            System.out.println(RED + "Medlemmet blev ikke fundet." + RESET);
            return;
        }
        System.out.println("ER DU SIKKER PÅ AT DU VIL SLETE MEDLEM " + member.getName() + " Y/N: ");
        String confirm = scanner.nextLine();
        if (!confirm.trim().equalsIgnoreCase("y")) {
            return;
        }
        try {
            controller.removeMember(memberId);
            System.out.println(GREEN + "Medlemmet er blevet slettet!" + RESET);
        }
        catch (FileNotFoundException e){
            System.out.println(RED + "Kunne ikke gemme ændringen" + RESET);
        }
    }
    // Displays the treasurer menu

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
                case "1", "2", "3", "4", "5" -> showNotImplemented();
                case "0" -> running = false;
                default -> showInvalidChoice();
            }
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