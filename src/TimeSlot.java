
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
