package domainmodel;

import domainmodel.enums.AgeGroup;
import domainmodel.enums.Discipline;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Comparator;

//Manages the swimming club's members, payments and swimming results.
public class SwimmingClub {

    // Stores all registered members
    private final List<Member> members;

    // Stores membership payments
    private final List<Payment> payments;

    // Stores the best training results
    private final List<TrainingResult> trainingResults;

    // Stores all competition results
    private final List<CompetitionResult> competitionResults;

    // Keeps track of the next available member ID
    private int nextMemberId;

    // Constructor
    public SwimmingClub() {
        this.members = new ArrayList<>();
        this.payments = new ArrayList<>();
        this.trainingResults = new ArrayList<>();
        this.competitionResults = new ArrayList<>();
        this.nextMemberId = 1;
    }
    public Member findMember(int memberId) {
        for (Member member : members) {
            if (member.getMemberId() == memberId) {
                return member;
            }
        }
        return null;
    }

    public int calculateExpectedAnnualIncome(LocalDate date) {
        int total = 0;
        for (Member member : members) {
            total += MembershipFee.calculate(member, date);
        }
        return total;
    }

    private Payment findPayment(int memberId, int year) {
        for (Payment payment : payments) {
            if (payment.getMemberId() == memberId && payment.getYear() == year) {
                return payment;
            }
        }
        return null;
    }

    public boolean hasPaid(int memberId, int year) {
        Payment payment = findPayment(memberId, year);
        return payment != null && payment.isPaid();
    }

    public boolean registerPayment(int memberId, int year) {
        if (findMember(memberId) == null) {
            throw new IllegalArgumentException("Der er intet medlem med nummer " + memberId + ".");
        }
        Payment payment = findPayment(memberId, year);
        if (payment == null) {
            payments.add(new Payment(memberId, year, true));
            return true;
        }
        if (payment.isPaid()) {
            return false;
        }
        payment.setPaid(true);
        return true;
    }

    public List<Member> getMembersInArrears(int year) {
        List<Member> result = new ArrayList<>();
        for (Member member : members) {
            if (!hasPaid(member.getMemberId(), year)) {
                result.add(member);
            }
        }
        return result;
    }

    public List<Member> getSwimmingTeam(AgeGroup ageGroup) {
        List<Member> swimmingTeam = new ArrayList<>();

        for (Member member : members) {
            if (member.isCompetitive() && member.getAgeGroup() == ageGroup) swimmingTeam.add(member);
        }

        return swimmingTeam;
    }

    // Returns the five fastest swimmers for an age group and discipline
    public List<TrainingResult> getTopFiveSwimmers(
            AgeGroup ageGroup, Discipline discipline) {

        List<TrainingResult> results = new ArrayList<>();

        for (TrainingResult result : trainingResults) {
            Member member = findMember(result.getMemberId());

            if (member != null
                    && member.isCompetitive()
                    && member.getAgeGroup() == ageGroup
                    && member.getDisciplines().contains(discipline)
                    && result.getDiscipline() == discipline) {

                results.add(result);
            }
        }

        results.sort(Comparator.comparingDouble(TrainingResult::getTime));

        if (results.size() > 5) {
            return new ArrayList<>(results.subList(0, 5));
        }

        return results;
    }

    // Getters
    public List<Member> getMembers() {
        return members;
    }

    public List<Payment> getPayments() {
        return payments;
    }

    public List<TrainingResult> getTrainingResults() {
        return trainingResults;
    }

    public List<CompetitionResult> getCompetitionResults() {
        return competitionResults;
    }

    public int getNextMemberId() {
        return nextMemberId;
    }

    // Setter
    public void setNextMemberId(int nextMemberId) {
        this.nextMemberId = nextMemberId;
    }
}
