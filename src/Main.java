import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        if (args.length == 2 && args[0].equals("--barcode")) {
            System.out.println(runBarcode(args[1]));
            return;
        }

        Scanner scanner = new Scanner(System.in);
        LockerRoom room = readLockers(scanner);
        if (room == null) {
            return;
        }
        int commands = 0;
        while (scanner.hasNextLine()) {
            String result = execute(room, scanner.nextLine());
            if (result != null) {
                System.out.println(result);
                commands++;
            }
        }
        if (commands == 0) {
            System.out.println(room.statusText());
        }
    }

    private static LockerRoom readLockers(Scanner scanner) {
        if (!scanner.hasNextLine()) {
            System.out.println("Error: no input");
            return null;
        }
        int n;
        try {
            n = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Error: the number of lockers must be an integer");
            return null;
        }
        LockerRoom room;
        try {
            room = new LockerRoom(n);
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
            return null;
        }
        String line = scanner.hasNextLine() ? scanner.nextLine().trim() : "";
        if (!addLockers(room, line)) {
            return null;
        }
        return room;
    }

    static boolean addLockers(LockerRoom room, String line) {
        line = line.trim();
        if (line.isEmpty()) {
            return true;
        }
        String[] words = line.split("\\s+");
        for (int i = 0; i < words.length; i++) {
            try {
                room.addLocker(Integer.parseInt(words[i]));
            } catch (NumberFormatException e) {
                System.out.println("Error: a locker size must be an integer");
                return false;
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Error: " + e.getMessage());
                return false;
            }
        }
        return true;
    }

    static String execute(LockerRoom room, String line) {
        line = line.trim();
        if (line.isEmpty()) {
            return null;
        }
        String[] words = line.split("\\s+");
        String command = words[0];
        try {
            if (command.equals("put")) {
                if (words.length != 3) {
                    return "Error: usage: put <name> <bagSize>";
                }
                int size;
                try {
                    size = Integer.parseInt(words[2]);
                } catch (NumberFormatException e) {
                    return "Error: a bag size must be an integer";
                }
                Student student = new Student(words[1], size);
                Locker locker = room.put(student);
                return student.getName() + " -> locker " + locker.getNumber() + " (" + locker.getSize() + " l)";
            } else if (command.equals("take")) {
                if (words.length != 2) {
                    return "Error: usage: take <name>";
                }
                Locker locker = room.take(words[1]);
                return words[1] + " took the bag from locker " + locker.getNumber();
            } else if (command.equals("where")) {
                if (words.length != 2) {
                    return "Error: usage: where <name>";
                }
                Locker locker = room.find(words[1]);
                if (locker == null) {
                    return "Error: " + words[1] + " has no locker";
                }
                return words[1] + ": locker " + locker.getNumber();
            } else if (command.equals("status")) {
                return room.statusText();
            } else if (command.equals("report")) {
                return room.reportText();
            }
            return "Error: unknown command " + command;
        } catch (IllegalArgumentException | IllegalStateException e) {
            return "Error: " + e.getMessage();
        }
    }

    static String runBarcode(String barcode) {
        if (!barcode.matches("\\d{6}")) {
            return "Error: a barcode must have 6 digits";
        }
        LockerRoom room = new LockerRoom(6);
        addLockers(room, "10 20 20 30 50 80");

        StringBuilder out = new StringBuilder();
        for (int i = 0; i < 6; i++) {
            int digit = barcode.charAt(i) - '0';
            int bag = (digit + 1) * 5;
            out.append(execute(room, "put S" + (i + 1) + " " + bag)).append("\n");
        }
        out.append(execute(room, "take S2")).append("\n");
        out.append(execute(room, "take S5")).append("\n");
        out.append(execute(room, "put S7 40")).append("\n");
        out.append(execute(room, "put S8 15")).append("\n");
        out.append(execute(room, "report"));
        return out.toString();
    }
}
