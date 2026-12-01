package domainmodel;

import domainmodel.enums.Discipline;

import java.time.LocalDate;

public class CompetitionResult {

    // Identifies the member
    private final int memberId;

    // Competition result information
    private final Discipline discipline;
    private final LocalDate date;
    private final double time;
    private final String eventName;
    private final int placement;

    // Constructor
    public CompetitionResult(int memberId, Discipline discipline,
                             LocalDate date, double time,
                             String eventName, int placement) {
        this.memberId = memberId;
        this.discipline = discipline;
        this.date = date;
        this.time = time;
        this.eventName = eventName;
        this.placement = placement;
    }

    // Getters
    public int getMemberId() {
        return memberId;
    }

    public Discipline getDiscipline() {
        return discipline;
    }

    public LocalDate getDate() {
        return date;
    }

    public double getTime() {
        return time;
    }

    public String getEventName() {
        return eventName;
    }

    public int getPlacement() {
        return placement;
    }
}
