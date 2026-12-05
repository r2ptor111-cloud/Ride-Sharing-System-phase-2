// date and time of a ride (year, month, day, hour, minute), it can't be changed after we create it
public class DateTime implements IDateTime {
    private final int year;
    private final int month;
    private final int day;
    private final int hour;
    private final int minute;

    // O(1) - just a few if statements
    public DateTime(int year, int month, int day, int hour, int minute) {
        if (month < 1 || month > 12) {
            throw new IllegalArgumentException("Month must be between 1 and 12.");
        }
        if (day < 1 || day > daysInMonth(year, month)) {
            throw new IllegalArgumentException("Invalid day for the given month.");
        }
        if (hour < 0 || hour > 23) {
            throw new IllegalArgumentException("Hour must be between 0 and 23.");
        }
        if (minute < 0 || minute > 59) {
            throw new IllegalArgumentException("Minute must be between 0 and 59.");
        }
        this.year = year;
        this.month = month;
        this.day = day;
        this.hour = hour;
        this.minute = minute;
    }

    // O(1) - february has 29 days in a leap year
    private static int daysInMonth(int year, int month) {
        switch (month) {
            case 2:
                boolean leap = (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0);
                return leap ? 29 : 28;
            case 4: case 6: case 9: case 11:
                return 30;
            default:
                return 31;
        }
    }

    // O(1) - reads "MM/DD/YYYY HH:MM", the text always has the same length
    public static DateTime parse(String text) {
        if (text == null) {
            throw new IllegalArgumentException("Date/time must not be empty.");
        }
        try {
            String[] dateAndTime = text.trim().split("\\s+");
            String[] date = dateAndTime[0].split("/");
            String[] time = dateAndTime[1].split(":");
            int month = Integer.parseInt(date[0]);
            int day = Integer.parseInt(date[1]);
            int year = Integer.parseInt(date[2]);
            int hour = Integer.parseInt(time[0]);
            int minute = Integer.parseInt(time[1]);
            return new DateTime(year, month, day, hour, minute);
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("Date/time must use the format MM/DD/YYYY HH:MM.");
        }
    }

    // O(1) for all the getters
    @Override
    public int getYear() { return year; }

    @Override
    public int getMonth() { return month; }

    @Override
    public int getDay() { return day; }

    @Override
    public int getHour() { return hour; }

    @Override
    public int getMinute() { return minute; }

    // O(1)
    @Override
    public String format() {
        return String.format("%02d/%02d/%04d %02d:%02d", month, day, year, hour, minute);
    }

    // O(1) - at most 5 comparisons (year, month, day, hour, minute)
    @Override
    public int compareTo(IDateTime other) {
        if (this.year != other.getYear()) return Integer.compare(this.year, other.getYear());
        if (this.month != other.getMonth()) return Integer.compare(this.month, other.getMonth());
        if (this.day != other.getDay()) return Integer.compare(this.day, other.getDay());
        if (this.hour != other.getHour()) return Integer.compare(this.hour, other.getHour());
        return Integer.compare(this.minute, other.getMinute());
    }

    // O(1)
    @Override
    public String toString() {
        return format();
    }
}
