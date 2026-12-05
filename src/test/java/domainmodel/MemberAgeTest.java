package domainmodel;

import domainmodel.enums.AgeGroup;
import domainmodel.enums.MemberType;
import domainmodel.enums.MembershipStatus;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MemberAgeTest {

    @Test
    void seventeenYearOldMemberIsJunior() {
        Member member = new Member(
                1, "Anna",
                LocalDate.now().minusYears(17),
                MembershipStatus.ACTIVE,
                MemberType.RECREATIONAL
        );

        assertEquals(17, member.getAge());
        assertEquals(AgeGroup.JUNIOR, member.getAgeGroup());
    }

    @Test
    void memberTurningEighteenTodayIsSenior() {
        Member member = new Member(
                1, "Peter",
                LocalDate.now().minusYears(18),
                MembershipStatus.ACTIVE,
                MemberType.RECREATIONAL
        );

        assertEquals(18, member.getAge());
        assertEquals(AgeGroup.SENIOR, member.getAgeGroup());
    }

    @Test
    void memberTurningEighteenTomorrowIsJunior() {
        Member member = new Member(
                1, "Oliver",
                LocalDate.now().minusYears(18).plusDays(1),
                MembershipStatus.ACTIVE,
                MemberType.RECREATIONAL
        );

        assertEquals(17, member.getAge());
        assertEquals(AgeGroup.JUNIOR, member.getAgeGroup());
    }
}