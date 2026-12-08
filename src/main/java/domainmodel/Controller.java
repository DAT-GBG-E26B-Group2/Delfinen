package domainmodel;

import datasource.FileHandler;
import domainmodel.enums.Discipline;
import domainmodel.enums.MembershipStatus;
import domainmodel.enums.AgeGroup;

import java.io.FileNotFoundException;
import java.time.LocalDate;
import java.util.List;
import domainmodel.enums.MemberType;
import java.util.Set;

public class Controller {

    private final SwimmingClub swimmingClub;
    private final FileHandler fileHandler;

    public Controller() {
        this(new SwimmingClub());
    }

    public Controller(SwimmingClub swimmingClub) {
        this.swimmingClub = swimmingClub;
        this.fileHandler = new FileHandler(
                "data/members.csv",
                "data/payments.csv",
                "data/training-results.csv",
                "data/competition-results.csv"
        );
    }

    // Loads member data from the file
    public void loadData() throws FileNotFoundException {
        fileHandler.loadMembers(swimmingClub);
        fileHandler.loadPayments(swimmingClub);
        fileHandler.loadTrainingResults(swimmingClub);
        fileHandler.loadCompetitionResults(swimmingClub);
    }
    // Creates and saves a new member
    public Member createMember(String name,
                               LocalDate dateOfBirth,
                               MembershipStatus membershipStatus,
                               MemberType memberType,
                               Set<Discipline> disciplines)
            throws FileNotFoundException {

        Member member = swimmingClub.createMember(
                name,
                dateOfBirth,
                membershipStatus,
                memberType,
                disciplines
        );

        saveData();

        return member;
    }

    // Saves member data to the file
    public void saveData() throws FileNotFoundException {
        fileHandler.saveMembers(swimmingClub);
        fileHandler.savePayments(swimmingClub);
        fileHandler.saveTrainingResults(swimmingClub);
        fileHandler.saveCompetitionResults(swimmingClub);
    }
    // Returns all members of the swimming club
    public List<Member> getMembers() {
        return swimmingClub.getMembers();
    }


    // Removes members via id
    public void removeMember(int memberId) throws FileNotFoundException {
        swimmingClub.removeMember(memberId);
        saveData();
    }

    // Edits member's name
    public void editMemberName(int memberId, String name) throws FileNotFoundException {
        Member member = swimmingClub.findMember(memberId);
        if (member != null) {
            member.setName(name);
            saveData();
        }
    }

    // Edits member's date of birth
    public void editDateOfBirth(int memberId, LocalDate dateOfBirth) throws FileNotFoundException {
        Member member = swimmingClub.findMember(memberId);
        if (member != null) {
            member.setDateOfBirth(dateOfBirth);
            saveData();
        }
    }

    // Changes member to passive
    public void changeMemberToPassive(int memberId) throws FileNotFoundException {
        Member member = swimmingClub.findMember(memberId);

        if (member != null) {
            member.changeToPassive();
            saveData();
        }
    }

    // Changes member to recreational
    public void changeMemberToRecreational(int memberId) throws FileNotFoundException {
        Member member = swimmingClub.findMember(memberId);

        if (member != null) {
            member.changeToRecreational();
            saveData();
        }
    }

    // Changes member to competitive
    public void changeMemberToCompetitive(int memberId, Discipline discipline)
            throws FileNotFoundException {
        Member member = swimmingClub.findMember(memberId);

        if (member != null) {
            member.changeToCompetitive(discipline);
            saveData();
        }
    }

    // Adds member discipline
    public void addMemberDiscipline(int memberId, Discipline discipline) throws FileNotFoundException {
        Member member = swimmingClub.findMember(memberId);
        if (member != null) {
            member.addDisciplines(discipline);
            saveData();
        }
    }

    // Removes member discipline
    public void removeMemberDiscipline(int memberId, Discipline discipline) throws FileNotFoundException {
        Member member = swimmingClub.findMember(memberId);
        if (member != null) {
            member.removeDisciplines(discipline);
            saveData();
        }
    }

    public Member findMember(int memberId) {
        return swimmingClub.findMember(memberId);
    }

    public boolean registerPayment(int memberId) {
        return swimmingClub.registerPayment(memberId, LocalDate.now().getYear());
    }

    public boolean hasPaid(int memberId) {
        return swimmingClub.hasPaid(memberId, LocalDate.now().getYear());
    }

    public List<Member> getMembersInArrears() {
        return swimmingClub.getMembersInArrears(LocalDate.now().getYear());
    }

    public int getExpectedAnnualIncome() {
        return swimmingClub.calculateExpectedAnnualIncome(LocalDate.now());
    }

    public int calculateFee(Member member) {
        return MembershipFee.calculate(member, LocalDate.now());
    }

    public int calculateFee(MembershipStatus status, LocalDate birthDate) {
        return MembershipFee.calculate(status, birthDate, LocalDate.now());
    }
    public List<Member> getSwimmingTeam(AgeGroup ageGroup) {
        return swimmingClub.getSwimmingTeam(ageGroup);
    }

    public boolean registerTrainingTime(int memberId, Discipline discipline, LocalDate date, double time) {
        return swimmingClub.registerTrainingTime(memberId, discipline, date, time);
    }

    public void registerCompetitionResult(int memberId, Discipline discipline, LocalDate date,
                                          double time, String eventName, int placement) {
        swimmingClub.registerCompetitionResult(memberId, discipline, date, time, eventName, placement);
    }

    public List<TrainingResult> getTrainingResultsForMember(int memberId) {
        return swimmingClub.getTrainingResultsForMember(memberId);
    }

    public List<CompetitionResult> getCompetitionResultsForMember(int memberId) {
        return swimmingClub.getCompetitionResultsForMember(memberId);
    }

    // Returns the five fastest swimmers for an age group and discipline
    public List<TrainingResult> getTopFiveSwimmers(
            AgeGroup ageGroup, Discipline discipline) {

        return swimmingClub.getTopFiveSwimmers(ageGroup, discipline);
    }
}
