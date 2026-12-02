import java.time.LocalDate;

public class Observation {
    private final int day;            // experiment ka kaunsa din 
    private final int newGerminated;  // us din kitne naye seeds ugge
    private final LocalDate date;

    public Observation(int day, int newGerminated) {
        this.day = day;
        this.newGerminated = newGerminated;
        this.date = LocalDate.now();
    }

    public int getDay() { return day; }
    public int getNewGerminated() { return newGerminated; }
    public LocalDate getDate() { return date; }

    @Override
    public String toString() {
        return "Day " + day + ": " + newGerminated + " seeds germinated";
    }
}