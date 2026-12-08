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

    // Constructor without disciplines
    public Member(int memberId, String name, LocalDate dateOfBirth,
                  MembershipStatus membershipStatus, MemberType memberType) {

        this(memberId, name, dateOfBirth,
                membershipStatus, memberType, Set.of());
    }

    // Constructor with disciplines
    public Member(int memberId, String name, LocalDate dateOfBirth,
                  MembershipStatus membershipStatus, MemberType memberType,
                  Set<Discipline> disciplines) {
        // Validation
        if (membershipStatus == null) {
            throw new IllegalArgumentException(
                    "Medlemsstatus må ikke være null.");
        }
        if (disciplines == null){
            throw new IllegalArgumentException("Discipliner må ikke være null");
        }
        for (Discipline discipline : disciplines) {
            if (discipline == null) {
                throw new IllegalArgumentException(
                        "En disciplin må ikke være null.");
            }
        }
        if (membershipStatus == MembershipStatus.PASSIVE && !disciplines.isEmpty()){
            throw new IllegalArgumentException("Passive medlemmer må ikke have discipliner");
        }
        if (membershipStatus == MembershipStatus.PASSIVE && memberType != null){
            throw new IllegalArgumentException("Passive medlemmer må ikke have en medlemstype");
        }
        if(membershipStatus == MembershipStatus.ACTIVE && memberType == null){
            throw new IllegalArgumentException("Aktive medlemmer skal have et medlemstype");
        }
        if(memberType == MemberType.RECREATIONAL && !disciplines.isEmpty()){
            throw new IllegalArgumentException("Motionister må ikke have discipliner");
        }
        if (memberType == MemberType.COMPETITIVE && disciplines.isEmpty()){
            throw new IllegalArgumentException("Konkurrence svømmere skal have mindst en disciplin");
        }

        this.memberId = memberId;
        this.name = name;
        this.dateOfBirth = dateOfBirth;
        this.membershipStatus = membershipStatus;
        this.memberType = memberType;
        this.disciplines = new HashSet<>(disciplines);
    }
    public void changeToPassive() {
        this.membershipStatus = MembershipStatus.PASSIVE;
        this.memberType = null;
        disciplines.clear();
    }

    public void changeToRecreational() {
        this.membershipStatus = MembershipStatus.ACTIVE;
        this.memberType = MemberType.RECREATIONAL;
        disciplines.clear();
    }

    public void changeToCompetitive(Discipline discipline) {
        if (discipline == null) {
            throw new IllegalArgumentException(
                    "En konkurrencesvømmer skal have en disciplin.");
        }

        this.membershipStatus = MembershipStatus.ACTIVE;
        this.memberType = MemberType.COMPETITIVE;
        disciplines.add(discipline);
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
        return Set.copyOf(disciplines);
    }

    //Setters
    public void setName(String name) {
        this.name = name;
    }
    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }
    public void addDisciplines(Discipline discipline) {
        if (!isCompetitive()) {
            throw new IllegalArgumentException(
                    "Kun aktive konkurrencesvømmere kan tilføje discipliner.");
        }
        if(discipline == null){
            throw new IllegalArgumentException("Disciplinen kan ikke være null.");
        }
        if (!this.disciplines.add(discipline)) {
            throw new IllegalArgumentException(
                    "Medlemmet har allerede denne disciplin.");
        }
    }
    public void removeDisciplines(Discipline discipline) {
        if (!isCompetitive()) {
            throw new IllegalArgumentException(
                    "Kun aktive konkurrencesvømmere kan fjerne discipliner.");
        }

        if (!disciplines.contains(discipline)) {
            throw new IllegalArgumentException(
                    "Medlemmet har ikke denne disciplin.");
        }

        if (disciplines.size() == 1) {
            throw new IllegalArgumentException(
                    "En konkurrencesvømmer skal have mindst én disciplin.");
        }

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
