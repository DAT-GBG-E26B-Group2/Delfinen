package domainmodel;

import domainmodel.enums.Discipline;

import java.time.LocalDate;

public class TrainingResult {

    // Identifies the member
    private final int memberId;

    // Training result information
    private final Discipline discipline;
    private final LocalDate date;
    private final double time;

    // Constructor
    public TrainingResult(int memberId, Discipline discipline,
                          LocalDate date, double time) {
        this.memberId = memberId;
        this.discipline = discipline;
        this.date = date;
        this.time = time;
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
}
