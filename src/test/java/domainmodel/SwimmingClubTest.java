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
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import java.util.List;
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

    //Check that we have Junior and Senior teams
    @Test
    void swimmingTeamsAreSeparatedByAgeGroup() {
        Member junior = new Member(
                1, "Anna Jensen",
                LocalDate.now().minusYears(17),
                MembershipStatus.ACTIVE,
                MemberType.COMPETITIVE
        );

        Member senior = new Member(
                2, "Peter Hansen",
                LocalDate.now().minusYears(18),
                MembershipStatus.ACTIVE,
                MemberType.COMPETITIVE
        );

        junior.getDisciplines().add(Discipline.CRAWL);
        senior.getDisciplines().add(Discipline.BUTTERFLY);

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

    //Check that recreational members are excluded
    @Test
    void recreationalMembersAreExcludedFromSwimmingTeams() {
        Member member = new Member(
                1, "Anna Jensen",
                LocalDate.now().minusYears(17),
                MembershipStatus.ACTIVE,
                MemberType.RECREATIONAL
        );

        club.getMembers().add(member);

        assertTrue(club.getSwimmingTeam(AgeGroup.JUNIOR).isEmpty());
        assertTrue(club.getSwimmingTeam(AgeGroup.SENIOR).isEmpty());
    }

    @Test
    void passiveMembersAreExcludedFromSwimmingTeams() {
        Member member = new Member(
                1, "Peter Hansen",
                LocalDate.now().minusYears(25),
                MembershipStatus.PASSIVE,
                null
        );

        club.getMembers().add(member);

        assertTrue(club.getSwimmingTeam(AgeGroup.JUNIOR).isEmpty());
        assertTrue(club.getSwimmingTeam(AgeGroup.SENIOR).isEmpty());
    }

    @Test
    void emptyClubHasEmptySwimmingTeams() {
        assertTrue(club.getSwimmingTeam(AgeGroup.JUNIOR).isEmpty());
        assertTrue(club.getSwimmingTeam(AgeGroup.SENIOR).isEmpty());
    }

    private void addCompetitiveSwimmer(int id) {
        Member member = new Member(id, "Svømmer " + id, date.minusYears(17),
                MembershipStatus.ACTIVE, MemberType.COMPETITIVE);
        member.getDisciplines().addAll(List.of(Discipline.CRAWL, Discipline.BUTTERFLY));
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
                MembershipStatus.PASSIVE, MemberType.COMPETITIVE));
        for (Member member : club.getMembers().subList(1, 3)) {
            member.getDisciplines().add(Discipline.CRAWL);
            assertThrows(IllegalArgumentException.class,
                    () -> club.registerTrainingTime(member.getMemberId(), Discipline.CRAWL, date, 65));
        }
        assertTrue(club.getTrainingResults().isEmpty());
    }

    @Test
    void competitionRegistrationKeepsEveryResultAndItsDetails() {
        addCompetitiveSwimmer(1);
        club.registerCompetitionResult(1, Discipline.CRAWL, date, 62.50, "Klubmesterskab", 3);
        club.registerCompetitionResult(1, Discipline.CRAWL, date.plusDays(2), 64, "Vintercup", 4);
        assertEquals(2, club.getCompetitionResults().size());
        CompetitionResult first = club.getCompetitionResults().getFirst();
        assertEquals(1, first.getMemberId());
        assertEquals(Discipline.CRAWL, first.getDiscipline());
        assertEquals(date, first.getDate());
        assertEquals(62.50, first.getTime());
        assertEquals("Klubmesterskab", first.getEventName());
        assertEquals(3, first.getPlacement());
    }

    @Test
    void invalidCompetitionResultsAreRejectedBeforeSaving() {
        addCompetitiveSwimmer(1);
        for (String invalidName : new String[]{null, " ", "DM;finale", "DM\nfinale"}) {
            assertThrows(IllegalArgumentException.class,
                    () -> club.registerCompetitionResult(1, Discipline.CRAWL, date, 62, invalidName, 1));
        }
        assertThrows(IllegalArgumentException.class,
                () -> club.registerCompetitionResult(1, Discipline.CRAWL, date, 62, "DM", 0));
        assertThrows(IllegalArgumentException.class,
                () -> club.registerCompetitionResult(1, Discipline.CRAWL, null, 62, "DM", 1));
        assertThrows(IllegalArgumentException.class,
                () -> club.registerCompetitionResult(1, Discipline.CRAWL, date, Double.NaN, "DM", 1));
        assertThrows(IllegalArgumentException.class,
                () -> club.registerCompetitionResult(1, Discipline.BACKSTROKE, date, 62, "DM", 1));
        assertTrue(club.getCompetitionResults().isEmpty());
    }

    @Test
    void swimmerOverviewShowsOnlyTheirCurrentBestInEachDiscipline() {
        addCompetitiveSwimmer(1);
        addCompetitiveSwimmer(2);
        club.registerTrainingTime(1, Discipline.CRAWL, date, 64);
        club.registerTrainingTime(2, Discipline.CRAWL, date, 70);
        club.registerTrainingTime(1, Discipline.CRAWL, date.plusDays(1), 62);
        club.registerTrainingTime(1, Discipline.BUTTERFLY, date, 75);

        List<TrainingResult> results = club.getTrainingResultsForMember(1);
        assertEquals(2, results.size());
        assertTrue(results.stream().anyMatch(r -> r.getDiscipline() == Discipline.CRAWL
                && r.getTime() == 62 && r.getDate().equals(date.plusDays(1))));
        assertTrue(results.stream().anyMatch(r -> r.getDiscipline() == Discipline.BUTTERFLY
                && r.getTime() == 75 && r.getDate().equals(date)));
    }

    @Test
    void swimmerOverviewIncludesAllThreeOfTheirCompetitionResults() {
        addCompetitiveSwimmer(1);
        addCompetitiveSwimmer(2);
        club.registerCompetitionResult(1, Discipline.CRAWL, date, 62, "DM", 3);
        club.registerCompetitionResult(2, Discipline.CRAWL, date, 60, "DM", 1);
        club.registerCompetitionResult(1, Discipline.CRAWL, date, 61, "Finale", 2);
        club.registerCompetitionResult(1, Discipline.BUTTERFLY, date, 73, "Cup", 4);
        List<CompetitionResult> results = club.getCompetitionResultsForMember(1);
        assertEquals(List.of("DM", "Finale", "Cup"),
                results.stream().map(CompetitionResult::getEventName).toList());
        assertTrue(results.stream().allMatch(r -> r.getMemberId() == 1));
    }

    @Test
    void swimmerWithoutResultsHasTwoEmptyLists() {
        addCompetitiveSwimmer(1);
        assertTrue(club.getTrainingResultsForMember(1).isEmpty());
        assertTrue(club.getCompetitionResultsForMember(1).isEmpty());
    }
    @Test
    void createsRecreationalMember() {
        Member member = club.createMember(
                "Anders Jensen",
                LocalDate.of(2005, 6, 15),
                MembershipStatus.ACTIVE,
                MemberType.RECREATIONAL,
                Set.of()
        );

        assertEquals(1, member.getMemberId());
        assertEquals("Anders Jensen", member.getName());
        assertEquals(LocalDate.of(2005, 6, 15), member.getDateOfBirth());
        assertEquals(MembershipStatus.ACTIVE, member.getMembershipStatus());
        assertEquals(MemberType.RECREATIONAL, member.getMemberType());
        assertTrue(member.getDisciplines().isEmpty());
        assertEquals(1, club.getMembers().size());
        assertEquals(2, club.getNextMemberId());
    }
    @Test
    void createsPassiveMember() {
        Member member = club.createMember(
                "Peter Hansen",
                LocalDate.of(1980, 3, 10),
                MembershipStatus.PASSIVE,
                null,
                Set.of()
        );

        assertEquals(MembershipStatus.PASSIVE, member.getMembershipStatus());
        assertNull(member.getMemberType());
        assertTrue(member.getDisciplines().isEmpty());
        assertEquals(1, club.getMembers().size());
    }
    @Test
    void createsCompetitiveMember() {
        Member member = club.createMember(
                "Anna Jensen",
                LocalDate.of(2008, 4, 20),
                MembershipStatus.ACTIVE,
                MemberType.COMPETITIVE,
                Set.of(Discipline.CRAWL)
        );

        assertTrue(member.isCompetitive());
        assertEquals(Set.of(Discipline.CRAWL), member.getDisciplines());
        assertEquals(1, club.getMembers().size());
    }
    @Test
    void membersWithSameNameReceiveUniqueIds() {
        Member first = club.createMember(
                "Anders Jensen",
                LocalDate.of(2005, 6, 15),
                MembershipStatus.ACTIVE,
                MemberType.RECREATIONAL,
                Set.of()
        );

        Member second = club.createMember(
                "Anders Jensen",
                LocalDate.of(2005, 6, 15),
                MembershipStatus.ACTIVE,
                MemberType.RECREATIONAL,
                Set.of()
        );

        assertEquals(first.getName(), second.getName());
        assertNotEquals(first.getMemberId(), second.getMemberId());
        assertEquals(1, first.getMemberId());
        assertEquals(2, second.getMemberId());
        assertEquals(2, club.getMembers().size());
        assertEquals(3, club.getNextMemberId());
    }
    @Test
    void rejectsFutureBirthDate() {
        assertThrows(IllegalArgumentException.class, () ->
                club.createMember(
                        "Anders Jensen",
                        LocalDate.now().plusDays(1),
                        MembershipStatus.ACTIVE,
                        MemberType.RECREATIONAL,
                        Set.of()
                )
        );

        assertTrue(club.getMembers().isEmpty());
        assertEquals(1, club.getNextMemberId());
    }
    @Test
    void rejectsInvalidMemberName() {
        assertThrows(IllegalArgumentException.class, () ->
                club.createMember(
                        "Anders;Jensen",
                        LocalDate.of(2005, 6, 15),
                        MembershipStatus.ACTIVE,
                        MemberType.RECREATIONAL,
                        Set.of()
                )
        );

        assertTrue(club.getMembers().isEmpty());
        assertEquals(1, club.getNextMemberId());
    }
    @Test
    void rejectsCompetitiveMemberWithoutDiscipline() {
        assertThrows(IllegalArgumentException.class, () ->
                club.createMember(
                        "Anna Jensen",
                        LocalDate.of(2008, 4, 20),
                        MembershipStatus.ACTIVE,
                        MemberType.COMPETITIVE,
                        Set.of()
                )
        );

        assertTrue(club.getMembers().isEmpty());
        assertEquals(1, club.getNextMemberId());
    }
    @Test
    void createsCompetitiveMemberWithMultipleDisciplines() {
        // Arrange
        Set<Discipline> disciplines = Set.of(
                Discipline.CRAWL,
                Discipline.BUTTERFLY
        );

        // Act
        Member member = club.createMember(
                "Anna Jensen",
                date.minusYears(20),
                MembershipStatus.ACTIVE,
                MemberType.COMPETITIVE,
                disciplines
        );

        // Assert
        assertEquals(disciplines, member.getDisciplines());
        assertEquals(2, member.getDisciplines().size());
    }
    @Test
    void createsCompetitiveMemberWithAllFourDisciplines() {
        // Arrange
        Set<Discipline> disciplines = Set.of(
                Discipline.CRAWL,
                Discipline.BUTTERFLY,
                Discipline.BACKSTROKE,
                Discipline.BREASTSTROKE
        );

        // Act
        Member member = club.createMember(
                "Peter Hansen",
                date.minusYears(20),
                MembershipStatus.ACTIVE,
                MemberType.COMPETITIVE,
                disciplines
        );

        // Assert
        assertEquals(disciplines, member.getDisciplines());
        assertEquals(4, member.getDisciplines().size());
    }
}
