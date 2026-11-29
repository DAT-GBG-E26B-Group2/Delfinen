package domainmodel;

import domainmodel.enums.MemberType;
import domainmodel.enums.MembershipStatus;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.util.List;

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
}
