public class LockerRoom {
    private Locker[] lockers;
    private int count;

    public LockerRoom(int capacity) {
        if (capacity < 1) {
            throw new IllegalArgumentException("Capacity must be at least 1.");
        }
        this.lockers = new Locker[capacity];
        this.count = 0;
    }

    public boolean addLocker(int size) {
        if (count >= lockers.length || size < 1 || size > 100) {
            return false;
        }
        lockers[count] = new Locker(count + 1, size);
        count++;
        return true;
    }

    public Locker put(Student student) {
        if (student == null || hasLocker(student.getName())) {
            return null;
        }

        Locker best = null;
        for (int i = 0; i < count; i++) {
            Locker candidate = lockers[i];
            if (!candidate.isFree() || candidate.getSize() < student.getBagSize()) {
                continue;
            }
            if (best == null
                    || candidate.getSize() < best.getSize()
                    || (candidate.getSize() == best.getSize() && candidate.getNumber() < best.getNumber())) {
                best = candidate;
            }
        }

        if (best != null && best.put(student)) {
            return best;
        }
        return null;
    }

    public Student take(String name) {
        if (name == null || name.trim().isEmpty()) {
            return null;
        }
        String target = name.trim();
        for (int i = 0; i < count; i++) {
            if (!lockers[i].isFree() && lockers[i].getOwner().getName().equals(target)) {
                return lockers[i].take();
            }
        }
        return null;
    }

    public Locker findLockerByOwner(String name) {
        if (name == null || name.trim().isEmpty()) {
            return null;
        }
        String target = name.trim();
        for (int i = 0; i < count; i++) {
            if (!lockers[i].isFree() && lockers[i].getOwner().getName().equals(target)) {
                return lockers[i];
            }
        }
        return null;
    }

    public boolean hasLocker(String name) {
        return findLockerByOwner(name) != null;
    }

    public int getOccupiedCount() {
        int occupied = 0;
        for (int i = 0; i < count; i++) {
            if (!lockers[i].isFree()) {
                occupied++;
            }
        }
        return occupied;
    }

    public int getFreeVolume() {
        int freeVolume = 0;
        for (int i = 0; i < count; i++) {
            if (lockers[i].isFree()) {
                freeVolume += lockers[i].getSize();
            }
        }
        return freeVolume;
    }

    public int getOccupiedVolume() {
        int occupiedVolume = 0;
        for (int i = 0; i < count; i++) {
            if (!lockers[i].isFree()) {
                occupiedVolume += lockers[i].getSize();
            }
        }
        return occupiedVolume;
    }

    public int getOccupiedBagsVolume() {
        int bagsVolume = 0;
        for (int i = 0; i < count; i++) {
            if (!lockers[i].isFree()) {
                bagsVolume += lockers[i].getOwner().getBagSize();
            }
        }
        return bagsVolume;
    }

    public int getOccupiedEmptySpace() {
        int emptySpace = 0;
        for (int i = 0; i < count; i++) {
            if (!lockers[i].isFree()) {
                emptySpace += lockers[i].getEmptySpace();
            }
        }
        return emptySpace;
    }

    public int getCount() {
        return count;
    }

    public Locker getLocker(int index) {
        if (index < 0 || index >= count) {
            return null;
        }
        return lockers[index];
    }

    public void printLockers() {
        for (int i = 0; i < count; i++) {
            System.out.println(lockers[i].toString());
        }
    }

    public void printReport() {
        printLockers();
        System.out.println("Occupied lockers: " + getOccupiedCount());
        System.out.println("Free volume: " + getFreeVolume() + " l");
        System.out.println("Occupied volume: " + getOccupiedVolume() + " l (bags "
                + getOccupiedBagsVolume() + " l, empty " + getOccupiedEmptySpace() + " l)");
    }
}
