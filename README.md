# Ride-Sharing System — Phase 2 (BST Implementation)

CSC 212 Data Structures project, King Saud University, Fall 2026.

In Phase 1 the system stored riders, drivers and rides in linked lists, so almost every
operation was linear. In Phase 2 every list that stores data is replaced by **Binary Search
Trees**, so searches, insertions and removals cost O(h), where h is the height of the tree
(O(log n) when the tree is balanced).

## What is inside

| Path | Contents |
|---|---|
| `src/` | All Java source files (provided interfaces + our implementation) |
| `riders_100.csv`, `drivers_30.csv`, `rides_40.csv` | The data files (same as Phase 1) |
| `report/CSC212_Phase2_Report.pdf` | The report: class diagram, complexity, BSTs inside BSTs, real tree shapes, time-slot proof |
| `report/CSC212_Phase2_Report.docx` | Editable version of the report |
| `report/classdiagram.png` | Class diagram (generated from `classdiagram.dot` with Graphviz) |
| `test/` | `DemoTest` (automatic menu demo) and `SystemTest` (random self-check); not part of the submission |
| `run_tests.bat`, `run_menu.bat`, `run_menu_balanced.bat` | Double-click on Windows to test or run |

## Design in short

* **Generic BST** — `BST<K extends Comparable<K>, T> implements IBST<K, T>` with nodes
  `BSTNode<K, T>`. Keys are compared only with `compareTo`; `size()` is O(1) (a counter
  updated by `insert` and `removeKey`). Every tree of the project is an instance of this one class.
* **Nine indexes** kept by `RideSharingSystem`, all referring to the same objects:

  | Data | Index | Type |
  |---|---|---|
  | Riders | by ID | `IBST<Integer, IRider>` |
  | | by name | `IBST<String, IBST<Integer, IRider>>` |
  | | by home city | `IBST<String, IBST<Integer, IRider>>` |
  | Drivers | by ID | `IBST<Integer, IDriver>` |
  | | by vehicle plate | `IBST<String, IDriver>` |
  | | by vehicle type | `IBST<VehicleType, IBST<Integer, IDriver>>` |
  | Rides | by ride ID | `IBST<Integer, IRide>` |
  | | by pickup location | `IBST<String, IBST<Integer, IRide>>` |
  | | by pickup date/time | `IBST<IDateTime, IBST<Integer, IRide>>` |

* **BSTs inside BSTs** for non-unique keys (names, cities, vehicle types, locations, times):
  the outer key maps to an inner BST keyed by ID. When an inner BST becomes empty, its outer
  key is removed.
* **Schedules** — every person has an `IBST<ITimeSlot, IRide>`. `TimeSlot.compareTo` returns 0
  when two slots overlap, so a conflict check is one `getSchedule().findKey(slot)`. A ride that
  starts exactly when another ends is not a conflict (slots are half-open `[start, end)`).
* No class from the Java collection library is used (only `Scanner` and `java.io`);
  `LinkedList` (the course list) is used only to return results; `RideSharingSystem` prints nothing.

## Build and run

From the repository folder (the CSV files must be in the working directory):

```bash
javac -d out src/*.java
java -cp out Main            # normal loading
java -cp out Main balanced   # bonus: loads the files so the ID indexes are balanced
```

Menu:

```
1. List all riders.
2. Search for a rider by ID (with the number of key comparisons).
3. Search for riders by home city.
4. List all rides alphabetically by pickup location.
5. Show the schedule of a rider or a driver.
6. Show the size and height of the nine indexes.
7. Add a rider.
8. List the rides whose pickup time falls in a range.
9. Find the available drivers of a vehicle type for a time slot.
10. Add a ride.
11. Cancel a ride.
12. Remove a rider.
0. Exit the program.
```

Date/times are entered as `MM/DD/YYYY HH:MM`.

## Tree shapes after loading (menu option 6)

| Index | Size | Height | Smallest height | Height with `balanced` |
|---|---|---|---|---|
| RIDERS_BY_ID | 100 | 100 | 7 | **7** |
| RIDERS_BY_NAME | 96 | 13 | 7 | 13 |
| RIDERS_BY_HOME_CITY | 28 | 11 | 5 | 9 |
| DRIVERS_BY_ID | 30 | 30 | 5 | **5** |
| DRIVERS_BY_PLATE | 30 | 7 | 5 | 8 |
| DRIVERS_BY_VEHICLE_TYPE | 4 | 3 | 3 | 3 |
| RIDES_BY_ID | 40 | 40 | 6 | **6** |
| RIDES_BY_PICKUP_LOCATION | 24 | 11 | 5 | 11 |
| RIDES_BY_PICKUP_TIME | 40 | 10 | 6 | 10 |

The ID indexes are chains with normal loading because the IDs arrive in increasing order;
the report (question 3) explains this and the balanced loading.

## Testing (the easy way)

On Windows, **double-click `run_tests.bat`**. It compiles everything and runs two tests:

1. **`test/DemoTest.java`**: types a full menu session into `Main` for you (all 12 options:
   searches, schedules, adding riders and rides, an overlapping ride, a ride that starts exactly
   when another ends, cancel, cascading remove, ...) and prints `[PASS]` / `[FAIL]` for each of
   28 steps.
2. **`test/SystemTest.java`**: 20,000 random operations compared with a simple reference model.

You should see `ALL 28 DEMO STEPS PASSED` and `ALL CHECKS PASSED`.

To use the menu yourself, double-click **`run_menu.bat`** (or **`run_menu_balanced.bat`** for the bonus).

From a terminal instead:

```bash
javac -d out src/*.java
javac -d test-out -cp out test/DemoTest.java test/SystemTest.java
java -cp out:test-out DemoTest       # on Windows use "out;test-out"
java -cp out:test-out SystemTest
```

The tests are not part of the LMS submission (`SystemTest` uses `java.util` for its reference model).

## Team

| Name | Student ID |
|---|---|
| Abdulrahman Alsadiq Almuarafi | 446109484 |
| Abdulrahman Ahmed Mohammed Albakoush | 446109795 |
| Faisal Alomair | 447105536 |

Instructor: Dr. Mohammed Al-Dhelaan.

`List`, `LinkedList`, `Node` and `DateTime` are our Phase 1 classes, reused unchanged.
