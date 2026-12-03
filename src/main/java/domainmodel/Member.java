package domainmodel;

import domainmodel.enums.Discipline;
import domainmodel.enums.MemberType;
import domainmodel.enums.MembershipStatus;
import domainmodel.enums.AgeGroup;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import java.time.Period;

public class Member {

    // Unique member ID that cannot be changed after creation
    private final int memberId;

    // Personal information
    private String name;
    private LocalDate dateOfBirth;

    // Membership information
    private MembershipStatus membershipStatus;
    private MemberType memberType;

    // Stores swimming disciplines without duplicates
    private final Set<Discipline> disciplines;

    // Constructor
    public Member(int memberId, String name, LocalDate dateOfBirth,
                  MembershipStatus membershipStatus, MemberType memberType) {
        this.memberId = memberId;
        this.name = name;
        this.dateOfBirth = dateOfBirth;
        this.membershipStatus = membershipStatus;
        this.memberType = memberType;

        // Initialize an empty set of swimming disciplines
        this.disciplines = new HashSet<>();
    }

    //Getters
    public int getMemberId() {
        return memberId;
    }

    public String getName() {
        return name;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public MembershipStatus getMembershipStatus() {
        return membershipStatus;
    }

    public MemberType getMemberType() {
        return memberType;
    }

    public Set<Discipline> getDisciplines() {
        return disciplines;
    }

    //Setters
    public void setName(String name) {
        this.name = name;
    }
    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }
    public void setMembershipStatus(MembershipStatus membershipStatus) {
        this.membershipStatus = membershipStatus;
    }
    public void setMemberType(MemberType memberType) {
        this.memberType = memberType;
    }
    public void addDisciplines(Discipline discipline) {
        this.disciplines.add(discipline);
    }
    public void removeDisciplines(Discipline discipline) {
        this.disciplines.remove(discipline);
    }


    // Calculates the member's current age
    public int getAge() {
        return Period.between(dateOfBirth, LocalDate.now()).getYears();
    }

    // Determines the member's age group
    public AgeGroup getAgeGroup() {
        if (getAge() < 18) {
            return AgeGroup.JUNIOR;
        }
        return AgeGroup.SENIOR;
    }

    // Checks if the member is active
    public boolean isActive() {
        return membershipStatus == MembershipStatus.ACTIVE;
    }

    // Checks if the member is an active competitive swimmer
    public boolean isCompetitive() {
        return isActive() && memberType == MemberType.COMPETITIVE;
    }
}
