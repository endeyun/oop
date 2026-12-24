public class LockerRoomTest {
    private static String escapePipes(String s) {
        return s.replace("|", "\\|").replace("\n", "; ");
    }

    private static void printRow(int num, String input, String expected, String actual) {
        System.out.println("| " + num
                + " | " + escapePipes(input)
                + " | " + escapePipes(expected)
                + " | " + escapePipes(actual) + " |");
    }

    public static void main(String[] args) {
        System.out.println("| Test | Input | Expected Result | Actual Result |");
        System.out.println("| --- | --- | --- | --- |");

        int testNum = 1;

        // 1. Normal best-fit assignment
        LockerRoom r1 = new LockerRoom(3);
        r1.addLocker(10);
        r1.addLocker(30);
        r1.addLocker(20);
        Locker l1 = r1.put(new Student("alice", 15));
        String exp1 = "Assigned locker 3 (20 l), 5 l empty";
        String act1 = (l1 != null)
                ? "Assigned locker " + l1.getNumber() + " (" + l1.getSize() + " l), " + l1.getEmptySpace() + " l empty"
                : "Refused";
        printRow(testNum++, "Lockers [10, 30, 20]; put(alice, 15)", exp1, act1);

        // 2. Tie-breaking by smaller locker number
        LockerRoom r2 = new LockerRoom(3);
        r2.addLocker(20);
        r2.addLocker(20);
        r2.addLocker(50);
        Locker l2 = r2.put(new Student("bob", 15));
        String exp2 = "Assigned locker 1 (20 l)";
        String act2 = (l2 != null) ? "Assigned locker " + l2.getNumber() + " (" + l2.getSize() + " l)" : "Refused";
        printRow(testNum++, "Lockers [20, 20, 50]; put(bob, 15)", exp2, act2);

        // 3. Exact bag size fit
        LockerRoom r3 = new LockerRoom(2);
        r3.addLocker(25);
        r3.addLocker(40);
        Locker l3 = r3.put(new Student("carol", 25));
        String exp3 = "Assigned locker 1 (25 l), 0 l empty";
        String act3 = (l3 != null)
                ? "Assigned locker " + l3.getNumber() + " (" + l3.getSize() + " l), " + l3.getEmptySpace() + " l empty"
                : "Refused";
        printRow(testNum++, "Lockers [25, 40]; put(carol, 25)", exp3, act3);

        // 4. Bag too large for all lockers -> refused
        LockerRoom r4 = new LockerRoom(2);
        r4.addLocker(10);
        r4.addLocker(20);
        Locker l4 = r4.put(new Student("dave", 25));
        String exp4 = "Refused (null)";
        String act4 = (l4 == null) ? "Refused (null)" : "Assigned locker " + l4.getNumber();
        printRow(testNum++, "Lockers [10, 20]; put(dave, 25)", exp4, act4);

        // 5. Same student cannot hold two lockers at once
        LockerRoom r5 = new LockerRoom(2);
        r5.addLocker(20);
        r5.addLocker(30);
        r5.put(new Student("eve", 10));
        Locker secondEve = r5.put(new Student("eve", 15));
        String exp5 = "Second put refused (null)";
        String act5 = (secondEve == null) ? "Second put refused (null)" : "Assigned second locker " + secondEve.getNumber();
        printRow(testNum++, "put(eve, 10) then put(eve, 15)", exp5, act5);

        // 6. Take bag frees locker for reuse
        LockerRoom r6 = new LockerRoom(1);
        r6.addLocker(20);
        r6.put(new Student("frank", 12));
        Student takenFrank = r6.take("frank");
        Locker frankAgain = r6.put(new Student("frank", 12));
        String exp6 = "Taken frank; locker free again; reassigned locker 1";
        String act6 = (takenFrank != null && frankAgain != null && frankAgain.getNumber() == 1)
                ? "Taken frank; locker free again; reassigned locker 1"
                : "Unexpected state";
        printRow(testNum++, "put(frank, 12), take(frank), put(frank, 12)", exp6, act6);

        // 7. Find existing vs non-existing student
        LockerRoom r7 = new LockerRoom(2);
        r7.addLocker(20);
        r7.addLocker(40);
        r7.put(new Student("gina", 30));
        Locker foundGina = r7.findLockerByOwner("gina");
        Locker foundMissing = r7.findLockerByOwner("nobody");
        String exp7 = "Found locker 2 for gina; null for nobody";
        String act7 = "Found locker " + (foundGina != null ? foundGina.getNumber() : -1)
                + " for gina; " + (foundMissing == null ? "null" : "found") + " for nobody";
        printRow(testNum++, "put(gina, 30); find(gina); find(nobody)", exp7, act7);

        // 8. Report volume calculation (occupied total, bags, empty, free)
        LockerRoom r8 = new LockerRoom(3);
        r8.addLocker(20);
        r8.addLocker(30);
        r8.addLocker(50);
        r8.put(new Student("hank", 15)); // locker 1 (20 l), 5 l empty
        String exp8 = "Occupied: 1, Free vol: 80 l, Occ vol: 20 l (bags 15 l, empty 5 l)";
        String act8 = "Occupied: " + r8.getOccupiedCount()
                + ", Free vol: " + r8.getFreeVolume()
                + " l, Occ vol: " + r8.getOccupiedVolume()
                + " l (bags " + r8.getOccupiedBagsVolume()
                + " l, empty " + r8.getOccupiedEmptySpace() + " l)";
        printRow(testNum++, "Lockers [20, 30, 50]; put(hank, 15)", exp8, act8);

        // 9. Invalid bag size (0 and 101) rejected
        String exp9 = "Rejected both 0 and 101 with IllegalArgumentException";
        boolean zeroRejected = false;
        boolean overRejected = false;
        try {
            new Student("bad1", 0);
        } catch (IllegalArgumentException e) {
            zeroRejected = true;
        }
        try {
            new Student("bad2", 101);
        } catch (IllegalArgumentException e) {
            overRejected = true;
        }
        String act9 = (zeroRejected && overRejected)
                ? "Rejected both 0 and 101 with IllegalArgumentException"
                : "Failed validation";
        printRow(testNum++, "new Student(\"bad\", 0) and new Student(\"bad\", 101)", exp9, act9);

        // 10. Invalid locker size (0 or >100) rejected
        String exp10 = "addLocker(0) and addLocker(101) return false";
        LockerRoom r10 = new LockerRoom(3);
        boolean a0 = r10.addLocker(0);
        boolean a101 = r10.addLocker(101);
        String act10 = "addLocker(0)=" + a0 + ", addLocker(101)=" + a101 + ", count=" + r10.getCount();
        printRow(testNum++, "Lockers [10, 20, 20, 30, 50, 80] -> addLocker(0), addLocker(101)", exp10, act10);
    }
}
