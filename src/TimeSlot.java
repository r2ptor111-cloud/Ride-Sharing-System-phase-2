// A half-open interval [start, end) used as a BST key in the schedules.
// Two slots that overlap compare as equal (compareTo returns 0).
public class TimeSlot implements ITimeSlot {
    private final IDateTime start;
    private final IDateTime end;

    public TimeSlot(IDateTime start, IDateTime end) {
        if (start == null || end == null || start.compareTo(end) >= 0)
            throw new IllegalArgumentException("Invalid time slot: the start must be before the end.");
        this.start = start;
        this.end = end;
    }

    public IDateTime getStart() {
        return start;
    }

    public IDateTime getEnd() {
        return end;
    }

    // Negative: this slot ends at or before other starts (it is completely before).
    // Positive: this slot starts at or after other ends (it is completely after).
    // Zero: the slots overlap. A slot that starts exactly when the other ends does not overlap.
    public int compareTo(ITimeSlot other) {
        if (end.compareTo(other.getStart()) <= 0)
            return -1;
        if (start.compareTo(other.getEnd()) >= 0)
            return 1;
        return 0;
    }

    @Override
    public String toString() {
        return start.format() + " - " + end.format();
    }
}
