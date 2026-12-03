package domainmodel;

import datasource.FileHandler;
import domainmodel.enums.Discipline;
import domainmodel.enums.MemberType;
import domainmodel.enums.MembershipStatus;

import java.io.FileNotFoundException;
import java.time.LocalDate;
import java.util.List;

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
                "data/payments.csv"
        );
    }

    // Loads member data from the file
    public void loadData() throws FileNotFoundException {
        fileHandler.loadMembers(swimmingClub);
        fileHandler.loadPayments(swimmingClub);
    }

    // Saves member data to the file
    public void saveData() throws FileNotFoundException {
        fileHandler.saveMembers(swimmingClub);
        fileHandler.savePayments(swimmingClub);
    }

    // Finds members via id
    public Member findMemberById(int memberId) {
        return swimmingClub.findMemberById(memberId);
    }

    // Removes members via id
    public void removeMember(int memberId) throws FileNotFoundException {
        swimmingClub.removeMember(memberId);
        saveData();
    }

    // Edits member's name
    public void editMemberName(int memberId, String name) throws FileNotFoundException {
        Member member = swimmingClub.findMemberById(memberId);
        if (member != null) {
            member.setName(name);
            saveData();
        }
    }

    // Edits member's date of birth
    public void editDateOfBirth(int memberId, LocalDate dateOfBirth) throws FileNotFoundException {
        Member member = swimmingClub.findMemberById(memberId);
        if (member != null) {
            member.setDateOfBirth(dateOfBirth);
            saveData();
        }
    }

    // Edits member's membership status
    public void editMembershipStatus(int memberId, MembershipStatus membershipStatus) throws FileNotFoundException {
        Member member = swimmingClub.findMemberById(memberId);
        if (member != null) {
            member.setMembershipStatus(membershipStatus);
            saveData();
        }
    }

    // Edits member's member type
    public void editMembertype(int memberId, MemberType memberType) throws FileNotFoundException {
        Member member = swimmingClub.findMemberById(memberId);
        if (member != null) {
            member.setMemberType(memberType);
            saveData();
        }
    }

    // Adds member discipline
    public void addMemberDiscipline(int memberId, Discipline discipline) throws FileNotFoundException {
        Member member = swimmingClub.findMemberById(memberId);
        if (member != null) {
            member.addDisciplines(discipline);
            saveData();
        }
    }

    // Removes member discipline
    public void removeMemberDiscipline(int memberId, Discipline discipline) throws FileNotFoundException {
        Member member = swimmingClub.findMemberById(memberId);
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
}