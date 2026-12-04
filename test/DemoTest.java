import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

// Automatic demo of every menu option: it types the inputs into Main for you,
// then checks that the expected lines appear, in order, and prints PASS / FAIL.
// Run it from the folder that contains the CSV files (run_tests.bat does this).
public class DemoTest {

    // Each step: { description, the lines typed (separated by |), expected text 1, expected text 2, ... }
    static final String[][] STEPS = {
        {"Load the three CSV files", "",
            "Loaded 100 riders from riders_100.csv.", "Loaded 30 drivers from drivers_30.csv.", "Loaded 40 rides from rides_40.csv."},
        {"Option 6: sizes and heights of the 9 indexes", "6",
            "RIDERS_BY_ID 100 100 7", "RIDERS_BY_NAME 96 13 7", "DRIVERS_BY_ID 30 30 5", "RIDES_BY_ID 40 40 6", "RIDES_BY_PICKUP_TIME 40 10 6"},
        {"Option 2: rider 1 -> 1 key comparison", "2|1", "Rider [ID: 1,", "Key comparisons: 1"},
        {"Option 2: rider 50 -> 50 key comparisons", "2|50", "Rider [ID: 50,", "Key comparisons: 50"},
        {"Option 2: rider 100 -> 100 key comparisons", "2|100", "Rider [ID: 100,", "Key comparisons: 100"},
        {"Option 2: rider 101 (missing) -> 100 key comparisons", "2|101", "No rider with ID 101.", "Key comparisons: 100"},
        {"Option 3: riders from RiyadhSouth (BST inside a BST)", "3|RiyadhSouth",
            "Rider [ID: 3,", "Rider [ID: 17,", "Rider [ID: 73,", "(3 results)"},
        {"Option 4: all rides alphabetically by pickup location", "4",
            "Shared ride [ID: 7, From: AbhaCenter", "Shared ride [ID: 30, From: YanbuIndustrial", "(40 results)"},
        {"Option 5: schedule of rider 27", "5|R|27", "Shared ride [ID: 1, From: RiyadhSouth", "(1 result)"},
        {"Option 5: schedule of driver 4 (in time order)", "5|D|4", "[ID: 7,", "[ID: 2,", "[ID: 1,", "(3 results)"},
        {"Option 8: rides with pickup time in Sept 1-10", "8|09/01/2026 00:00|09/10/2026 23:59",
            "[ID: 7,", "[ID: 23,", "[ID: 4,", "[ID: 39,", "(4 results)"},
        {"Option 9: available SUV drivers on 10/28 09:00-09:30", "9|SUV|10/28/2026 09:00|10/28/2026 09:30",
            "Driver [ID: 1,", "Driver [ID: 30,", "(7 results)"},
        {"Option 7: add rider 101", "7|101|Test Rider|test@example.com|0555555555|AbhaCenter", "Rider added."},
        {"Option 7: add rider 101 again (duplicate ID)", "7|101|Other|o@example.com|0555555555|Abha", "already exists"},
        {"Option 7: invalid phone number is rejected", "7|102|Bad Phone|b@example.com|123|Abha", "Error: Invalid phone number"},
        {"Option 10: add a private ride (rider 101, driver 1)", "10|P|AbhaCenter|RiyadhEast|11/01/2026 10:00|11/01/2026 11:00|101|1",
            "Ride added with ID 41."},
        {"Option 10: overlapping ride for rider 101 is refused", "10|P|X|Y|11/01/2026 10:30|11/01/2026 11:30|101|2",
            "The ride was not added"},
        {"Option 10: shared ride starting exactly at 11:00 is accepted", "10|S|A|B|11/01/2026 11:00|11/01/2026 12:00|101 27|2",
            "Ride added with ID 42."},
        {"Option 10: shared ride with only one rider is refused", "10|S|A|B|11/02/2026 11:00|11/02/2026 12:00|5|3",
            "The ride was not added"},
        {"Option 10: time slot that ends before it starts", "10|P|A|B|11/03/2026 12:00|11/03/2026 11:00",
            "Error: Invalid time slot"},
        {"Option 11: cancel ride 41", "11|41", "Ride 41 was cancelled."},
        {"Option 11: cancel a ride that does not exist", "11|999", "No ride with ID 999."},
        {"Option 12: remove rider 27 (cascade)", "12|27", "Rider 27 was removed"},
        {"After removing 27: shared ride 1 keeps rider 15", "5|R|15", "Shared ride [ID: 1,", "Riders: 15]"},
        {"After removing 27: ride 42 keeps rider 101", "5|R|101", "Shared ride [ID: 42,", "Riders: 101]"},
        {"Rider 27 is gone", "2|27", "No rider with ID 27."},
        {"Option 6 after the changes", "6", "RIDERS_BY_ID 100", "RIDES_BY_ID 41"},
        {"Exit", "0", "Goodbye."},
    };

    public static void main(String[] args) throws Exception {
        // 1) build the whole input that a user would type
        StringBuilder typed = new StringBuilder();
        for (String[] step : STEPS)
            if (step[1].length() > 0)
                typed.append(step[1].replace('|', '\n')).append('\n');

        // 2) run Main with that input and capture everything it prints
        PrintStream realOut = System.out;
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        System.setIn(new ByteArrayInputStream(typed.toString().getBytes("UTF-8")));
        System.setOut(new PrintStream(captured, true, "UTF-8"));
        try {
            Main.main(new String[0]);
        } finally {
            System.setOut(realOut);
        }
        // spaces are collapsed so the table columns compare easily
        String out = captured.toString("UTF-8").replace("\r", "").replaceAll("[ \\t]+", " ");

        // 3) check every expected text, in order
        int pos = 0, passed = 0;
        for (String[] step : STEPS) {
            String missing = null;
            for (int i = 2; i < step.length; i++) {
                int at = out.indexOf(step[i], pos);
                if (at < 0) {
                    missing = step[i];
                    break;
                }
                pos = at + step[i].length();
            }
            if (missing == null) {
                passed++;
                System.out.println("[PASS] " + step[0]);
            } else {
                System.out.println("[FAIL] " + step[0] + "   (expected to see: " + missing + ")");
            }
        }
        System.out.println();
        System.out.println(passed == STEPS.length
                ? "ALL " + passed + " DEMO STEPS PASSED"
                : (STEPS.length - passed) + " of " + STEPS.length + " demo steps FAILED");
    }
}
