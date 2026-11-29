package domainmodel;

import datasource.FileHandler;
import domainmodel.enums.Discipline;
import domainmodel.enums.MemberType;
import domainmodel.enums.MembershipStatus;

import java.io.FileNotFoundException;
import java.time.LocalDate;

public class Controller {

    private SwimmingClub swimmingClub;
    private FileHandler fileHandler;

    public Controller() {
        swimmingClub = new SwimmingClub();
        fileHandler = new FileHandler(
                "data/members.csv"
        );
    }

    // Loads member data from the file
    public void loadData() throws FileNotFoundException {
        fileHandler.loadMembers(swimmingClub);
    }

    // Saves member data to the file
    public void saveData() throws FileNotFoundException {
        fileHandler.saveMembers(swimmingClub);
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
        if(member != null) {
            member.setName(name);
            saveData();
        }
    }
    // Edits member's date of birth
    public void editDateOfBirth(int memberId, LocalDate dateOfBirth) throws FileNotFoundException {
        Member member = swimmingClub.findMemberById(memberId);
        if(member != null) {
            member.setDateOfBirth(dateOfBirth);
            saveData();
        }
    }
    // Edits member's membership status
    public void editMembershipStatus(int memberId, MembershipStatus membershipStatus) throws FileNotFoundException{
        Member member = swimmingClub.findMemberById(memberId);
        if(member != null) {
            member.setMembershipStatus(membershipStatus);
            saveData();
        }
    }
    // Edits member's member type
    public void editMembertype(int memberId, MemberType memberType) throws FileNotFoundException{
        Member member = swimmingClub.findMemberById(memberId);
        if(member != null) {
            member.setMemberType(memberType);
            saveData();
        }
    }
    // Adds member discipline
    public void addMemberDiscipline(int memberId, Discipline discipline)throws FileNotFoundException{
        Member member = swimmingClub.findMemberById(memberId);
        if(member != null) {
            member.addDisciplines(discipline);
            saveData();
        }
    }
    // Removes member discipline
    public void removeMemberDiscipline(int memberId, Discipline discipline)throws FileNotFoundException{
        Member member = swimmingClub.findMemberById(memberId);
        if(member != null) {
            member.removeDisciplines(discipline);
            saveData();
        }
    }
}
