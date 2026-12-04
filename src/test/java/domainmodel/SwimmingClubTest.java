package domainmodel;

import domainmodel.enums.MemberType;
import domainmodel.enums.MembershipStatus;
import domainmodel.enums.AgeGroup;
import domainmodel.enums.Discipline;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import java.util.Set;
class SwimmingClubTest {
    private final SwimmingClub club = new SwimmingClub();
    private final LocalDate date = LocalDate.of(2026, 11, 29);

    @Test
    void addsFeesForAllFourRates() {
        club.getMembers().add(new Member(1, "Anna", date.minusYears(40),
                MembershipStatus.PASSIVE, null));
        club.getMembers().add(new Member(2, "Emil", date.minusYears(17),
                MembershipStatus.ACTIVE, MemberType.RECREATIONAL));
        club.getMembers().add(new Member(3, "Sara", date.minusYears(30),
                MembershipStatus.ACTIVE, MemberType.RECREATIONAL));
        club.getMembers().add(new Member(4, "Bo", date.minusYears(60),
                MembershipStatus.ACTIVE, MemberType.RECREATIONAL));

        assertEquals(4300, club.calculateExpectedAnnualIncome(date));
    }

    @Test
    void emptyClubHasZeroExpectedIncome() {
        assertEquals(0, club.calculateExpectedAnnualIncome(date));
    }

    @Test
    void includesBothPaidAndUnpaidMembers() {
        club.getMembers().add(new Member(1, "Anna", date.minusYears(40),
                MembershipStatus.PASSIVE, null));
        club.getMembers().add(new Member(2, "Emil", date.minusYears(17),
                MembershipStatus.ACTIVE, MemberType.RECREATIONAL));
        club.getPayments().add(new Payment(1, date.getYear(), true));
        club.getPayments().add(new Payment(2, date.getYear(), false));

        assertEquals(1500, club.calculateExpectedAnnualIncome(date));
    }

    private Member addActiveMember(int id) {
        Member member = new Member(id, "Medlem " + id, date.minusYears(30),
                MembershipStatus.ACTIVE, MemberType.RECREATIONAL);
        club.getMembers().add(member);
        return member;
    }

    @Test
    void registersPaymentOnlyOnce() {
        addActiveMember(1);
        int year = date.getYear();
        assertFalse(club.hasPaid(1, year));
        assertTrue(club.registerPayment(1, year));
        assertTrue(club.hasPaid(1, year));
        assertFalse(club.registerPayment(1, year));
        assertEquals(1, club.getPayments().size());
    }

    @Test
    void updatesExistingUnpaidEntry() {
        addActiveMember(1);
        int year = date.getYear();
        club.getPayments().add(new Payment(1, year, false));
        assertTrue(club.registerPayment(1, year));
        assertTrue(club.hasPaid(1, year));
        assertEquals(1, club.getPayments().size());
    }

    @Test
    void unknownMemberCannotPay() {
        assertThrows(IllegalArgumentException.class,
                () -> club.registerPayment(99, date.getYear()));
        assertTrue(club.getPayments().isEmpty());
    }

    @Test
    void arrearsUseOnlyPaymentsForTheRequestedYear() {
        addActiveMember(1);
        Member lastYearOnly = addActiveMember(2);
        Member unpaid = addActiveMember(3);
        int year = date.getYear();
        club.registerPayment(1, year);
        club.registerPayment(2, year - 1);
        club.getPayments().add(new Payment(3, year, false));
        assertEquals(List.of(lastYearOnly, unpaid), club.getMembersInArrears(year));
        club.registerPayment(2, year);
        club.registerPayment(3, year);
        assertTrue(club.getMembersInArrears(year).isEmpty());
    }


    @Test
    void removesCorrectMember() {
        // Arrange
        addActiveMember(1);
        addActiveMember(2);

        // Act
        club.removeMember(1);

        // Assert
        assertNull(club.findMember(1));
        assertNotNull(club.findMember(2));
        assertEquals(1, club.getMembers().size());
    }
    @Test
    void removesAssociatedPayments() {
        // Arrange
        addActiveMember(1);
        addActiveMember(2);

        int year = date.getYear();

        // Registrer betalinger
        club.registerPayment(1, 2025);
        club.registerPayment(1, 2026);
        club.registerPayment(2, 2026);
        // Act
        club.removeMember(1);
        // Assert
        assertEquals(1, club.getPayments().size());
        assertEquals(2, club.getPayments().get(0).getMemberId());
    }
    @Test
    void removalDoesNotChangeNextMemberId() {
        // Arrange
        addActiveMember(1);
        addActiveMember(2);
        club.setNextMemberId(3);

        // Act
        club.removeMember(1);

        // Assert
        assertEquals(3, club.getNextMemberId());
    }

    //Check that we have Junior and Senior teams
    @Test
    void swimmingTeamsAreSeparatedByAgeGroup() {
        Member junior = new Member(
                1, "Anna Jensen",
                LocalDate.now().minusYears(17),
                MembershipStatus.ACTIVE,
                MemberType.COMPETITIVE,
                Set.of(Discipline.CRAWL)
        );

        Member senior = new Member(
                2, "Peter Hansen",
                LocalDate.now().minusYears(18),
                MembershipStatus.ACTIVE,
                MemberType.COMPETITIVE,
                Set.of(Discipline.BUTTERFLY)
        );

        club.getMembers().add(junior);
        club.getMembers().add(senior);

        assertEquals(
                List.of(junior),
                club.getSwimmingTeam(AgeGroup.JUNIOR)
        );

        assertEquals(
                List.of(senior),
                club.getSwimmingTeam(AgeGroup.SENIOR)
        );
    }

    @Test
    void emptyClubHasEmptySwimmingTeams() {
        assertTrue(club.getSwimmingTeam(AgeGroup.JUNIOR).isEmpty());
        assertTrue(club.getSwimmingTeam(AgeGroup.SENIOR).isEmpty());
    }

    private void addCompetitiveSwimmer(int id) {
        Member member = new Member(
                id,
                "Svømmer " + id,
                date.minusYears(17),
                MembershipStatus.ACTIVE,
                MemberType.COMPETITIVE,
                Set.of(Discipline.CRAWL, Discipline.BUTTERFLY)
        );

        club.getMembers().add(member);
    }

    @Test
    void firstTimeAndFasterTimeStoreTheirOwnDates() {
        addCompetitiveSwimmer(1);
        assertTrue(club.registerTrainingTime(1, Discipline.CRAWL, date, 65.32));
        assertEquals(date, club.getTrainingResults().getFirst().getDate());
        assertEquals(65.32, club.getTrainingResults().getFirst().getTime());
        LocalDate nextDay = date.plusDays(1);
        assertTrue(club.registerTrainingTime(1, Discipline.CRAWL, nextDay, 63.20));
        assertEquals(1, club.getTrainingResults().size());
        assertEquals(nextDay, club.getTrainingResults().getFirst().getDate());
        assertEquals(63.20, club.getTrainingResults().getFirst().getTime());
    }

    @Test
    void slowerAndEqualTimesKeepOriginalRecordAndDate() {
        addCompetitiveSwimmer(1);
        club.registerTrainingTime(1, Discipline.CRAWL, date, 63.20);
        TrainingResult original = club.getTrainingResults().getFirst();
        assertFalse(club.registerTrainingTime(1, Discipline.CRAWL, date.plusDays(1), 67.10));
        assertFalse(club.registerTrainingTime(1, Discipline.CRAWL, date.plusDays(2), 63.20));
        assertEquals(List.of(original), club.getTrainingResults());
    }

    @Test
    void eachSwimmerAndDisciplineHasAnIndependentRecord() {
        addCompetitiveSwimmer(1);
        addCompetitiveSwimmer(2);
        club.registerTrainingTime(1, Discipline.CRAWL, date, 60);
        club.registerTrainingTime(2, Discipline.CRAWL, date, 70);
        club.registerTrainingTime(1, Discipline.BUTTERFLY, date, 80);
        assertEquals(3, club.getTrainingResults().size());
    }

    @Test
    void invalidTrainingDataIsRejectedBeforeRegistration() {
        addCompetitiveSwimmer(1);
        for (double invalid : new double[]{0, -1, Double.NaN, Double.POSITIVE_INFINITY}) {
            assertThrows(IllegalArgumentException.class,
                    () -> club.registerTrainingTime(1, Discipline.CRAWL, date, invalid));
        }
        assertThrows(IllegalArgumentException.class,
                () -> club.registerTrainingTime(1, Discipline.CRAWL, null, 65));
        assertThrows(IllegalArgumentException.class,
                () -> club.registerTrainingTime(1, Discipline.BACKSTROKE, date, 65));
        assertThrows(IllegalArgumentException.class,
                () -> club.registerTrainingTime(99, Discipline.CRAWL, date, 65));
        club.getMembers().add(new Member(2, "Bo", date.minusYears(20),
                MembershipStatus.ACTIVE, MemberType.RECREATIONAL));
        club.getMembers().add(new Member(3, "Liv", date.minusYears(20),
                MembershipStatus.PASSIVE, null));

        for (Member member : club.getMembers().subList(1, 3)) {
            assertThrows(IllegalArgumentException.class,
                    () -> club.registerTrainingTime(member.getMemberId(),
                            Discipline.CRAWL, date, 65));
        }
        assertTrue(club.getTrainingResults().isEmpty());
    }
    @Test
    void removesAssociatedTrainingResults() {
        // Arrange
        addCompetitiveSwimmer(1);
        addCompetitiveSwimmer(2);

        club.registerTrainingTime(1, Discipline.CRAWL, date, 65.0);
        club.registerTrainingTime(1, Discipline.BUTTERFLY, date, 70.0);
        club.registerTrainingTime(2, Discipline.CRAWL, date, 60.0);

        // Act
        club.removeMember(1);

        // Assert
        assertEquals(1, club.getTrainingResults().size());
        assertEquals(2, club.getTrainingResults().getFirst().getMemberId());
    }
    @Test
    void removesAssociatedCompetitionResults() {
        // Arrange
        addCompetitiveSwimmer(1);
        addCompetitiveSwimmer(2);

        club.getCompetitionResults().add(
                new CompetitionResult(1, Discipline.CRAWL,
                        date, 65.0, "DM", 2)
        );

        club.getCompetitionResults().add(
                new CompetitionResult(1, Discipline.BUTTERFLY,
                        date, 70.0, "DM", 3)
        );

        club.getCompetitionResults().add(
                new CompetitionResult(2, Discipline.CRAWL,
                        date, 60.0, "DM", 1)
        );

        // Act
        club.removeMember(1);

        // Assert
        assertEquals(1, club.getCompetitionResults().size());
        assertEquals(2, club.getCompetitionResults().getFirst().getMemberId());
    }
}
