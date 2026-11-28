package domainmodel;

import domainmodel.enums.MemberType;
import domainmodel.enums.MembershipStatus;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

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
}
