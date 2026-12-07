package domainmodel;

import domainmodel.enums.Discipline;
import domainmodel.enums.MemberType;
import domainmodel.enums.MembershipStatus;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class MemberTest {

    private final Member member = new Member(
            1,
            "Test Member",
            LocalDate.of(2000, 1, 1),
            MembershipStatus.ACTIVE,
            MemberType.COMPETITIVE,
            Set.of(Discipline.CRAWL)
    );

    @Test
    void changesToPassive() {
        member.changeToPassive();

        assertEquals(MembershipStatus.PASSIVE,
                member.getMembershipStatus());
        assertNull(member.getMemberType());
        assertTrue(member.getDisciplines().isEmpty());
    }

    @Test
    void changesToRecreational() {
        member.changeToRecreational();

        assertEquals(MembershipStatus.ACTIVE,
                member.getMembershipStatus());
        assertEquals(MemberType.RECREATIONAL,
                member.getMemberType());
        assertTrue(member.getDisciplines().isEmpty());
    }

    @Test
    void changesFromPassiveToCompetitive() {
        member.changeToPassive();
        member.changeToCompetitive(Discipline.BUTTERFLY);

        assertEquals(MembershipStatus.ACTIVE,
                member.getMembershipStatus());
        assertEquals(MemberType.COMPETITIVE,
                member.getMemberType());
        assertEquals(Set.of(Discipline.BUTTERFLY),
                member.getDisciplines());
    }

    @Test
    void addsDiscipline() {
        member.addDisciplines(Discipline.BUTTERFLY);

        assertEquals(
                Set.of(Discipline.CRAWL, Discipline.BUTTERFLY),
                member.getDisciplines()
        );
    }

    @Test
    void removesDiscipline() {
        member.addDisciplines(Discipline.BUTTERFLY);
        member.removeDisciplines(Discipline.CRAWL);

        assertEquals(Set.of(Discipline.BUTTERFLY),
                member.getDisciplines());
    }

    @Test
    void cannotRemoveLastDiscipline() {
        assertThrows(IllegalArgumentException.class,
                () -> member.removeDisciplines(Discipline.CRAWL));

        assertEquals(Set.of(Discipline.CRAWL),
                member.getDisciplines());
    }

    @Test
    void passiveMemberCannotAddDiscipline() {
        member.changeToPassive();

        assertThrows(IllegalArgumentException.class,
                () -> member.addDisciplines(Discipline.CRAWL));
    }

    @Test
    void recreationalMemberCannotAddDiscipline() {
        member.changeToRecreational();

        assertThrows(IllegalArgumentException.class,
                () -> member.addDisciplines(Discipline.CRAWL));
    }

    @Test
    void cannotAddDuplicateDiscipline() {
        assertThrows(IllegalArgumentException.class,
                () -> member.addDisciplines(Discipline.CRAWL));
    }

    @Test
    void cannotBecomeCompetitiveWithoutDiscipline() {
        member.changeToPassive();

        assertThrows(IllegalArgumentException.class,
                () -> member.changeToCompetitive(null));

        assertEquals(MembershipStatus.PASSIVE,
                member.getMembershipStatus());
    }

    @Test
    void disciplinesCannotBeModifiedThroughGetter() {
        assertThrows(UnsupportedOperationException.class,
                () -> member.getDisciplines().clear());
    }
}