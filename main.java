import java.util.Scanner;

public class main {
    private static boolean isValidInt(String s) {
        if (s == null || s.isEmpty()) {
            return false;
        }
        int start = 0;
        if (s.charAt(0) == '-' || s.charAt(0) == '+') {
            if (s.length() == 1) {
                return false;
            }
            start = 1;
        }
        for (int i = start; i < s.length(); i++) {
            if (!Character.isDigit(s.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    public static void runBarcodeDay(LockerRoom room, String barcode) {
        if (barcode == null || !barcode.matches("\\d{6}")) {
            System.out.println("Barcode must be exactly 6 digits.");
            return;
        }

        for (int i = 0; i < 6; i++) {
            int digit = barcode.charAt(i) - '0';
            int bagSize = (digit + 1) * 5;
            String studentName = "S" + (i + 1);
            Student s = new Student(studentName, bagSize);
            Locker assigned = room.put(s);
            if (assigned != null) {
                System.out.println("Put bag (" + bagSize + " l) for " + studentName + " into locker " + assigned.getNumber());
            } else {
                System.out.println("Refused " + studentName);
            }
        }

        String[] toTake = {"S2", "S5"};
        for (int i = 0; i < toTake.length; i++) {
            Student taken = room.take(toTake[i]);
            if (taken != null) {
                System.out.println("Took bag for " + taken.getName());
            } else {
                System.out.println("No locker found for " + toTake[i]);
            }
        }

        Student s7 = new Student("S7", 40);
        Locker l7 = room.put(s7);
        System.out.println(l7 != null
                ? "Put bag (40 l) for S7 into locker " + l7.getNumber()
                : "Refused S7");

        Student s8 = new Student("S8", 15);
        Locker l8 = room.put(s8);
        System.out.println(l8 != null
                ? "Put bag (15 l) for S8 into locker " + l8.getNumber()
                : "Refused S8");

        room.printReport();
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        if (!scanner.hasNextLine()) {
            scanner.close();
            return;
        }
        String firstLine = scanner.nextLine().trim();
        if (!isValidInt(firstLine)) {
            System.out.println("Invalid locker count.");
            scanner.close();
            return;
        }

        int n = Integer.parseInt(firstLine);
        LockerRoom room = new LockerRoom(n);

        if (scanner.hasNextLine()) {
            String[] sizeTokens = scanner.nextLine().trim().split("\\s+");
            for (int i = 0; i < sizeTokens.length && room.getCount() < n; i++) {
                if (isValidInt(sizeTokens[i])) {
                    room.addLocker(Integer.parseInt(sizeTokens[i]));
                }
            }
        }

        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) {
                continue;
            }
            if (line.equalsIgnoreCase("exit") || line.equalsIgnoreCase("quit")) {
                break;
            }

            String[] words = line.split("\\s+");
            String command = words[0];

            if (command.equals("put")) {
                if (words.length < 3 || !isValidInt(words[2])) {
                    System.out.println("Invalid put command.");
                    continue;
                }
                String name = words[1];
                int size = Integer.parseInt(words[2]);
                try {
                    Student student = new Student(name, size);
                    Locker assigned = room.put(student);
                    if (assigned != null) {
                        System.out.println("Put bag (" + size + " l) for " + name + " into locker " + assigned.getNumber());
                    } else {
                        System.out.println("Refused " + name);
                    }
                } catch (IllegalArgumentException e) {
                    System.out.println("Invalid student data: " + e.getMessage());
                }
            } else if (command.equals("take")) {
                if (words.length < 2) {
                    System.out.println("Invalid take command.");
                    continue;
                }
                String name = words[1];
                Student taken = room.take(name);
                if (taken != null) {
                    System.out.println("Took bag for " + taken.getName());
                } else {
                    System.out.println("No locker found for " + name);
                }
            } else if (command.equals("find")) {
                if (words.length < 2) {
                    System.out.println("Invalid find command.");
                    continue;
                }
                String name = words[1];
                Locker found = room.findLockerByOwner(name);
                if (found != null) {
                    System.out.println("Found: " + found.toString());
                } else {
                    System.out.println("No locker found for " + name);
                }
            } else if (command.equals("report")) {
                room.printReport();
            } else if (command.equals("barcode")) {
                if (words.length < 2) {
                    System.out.println("Usage: barcode <6-digit-code>");
                    continue;
                }
                runBarcodeDay(room, words[1]);
            } else {
                System.out.println("Unknown command.");
            }
        }

        scanner.close();
    }
}
