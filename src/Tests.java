public class Tests {
    private static int number = 0;
    private static int passed = 0;

    public static void main(String[] args) {
        System.out.println("| # | Input | Expected | Actual | Result |");
        System.out.println("|---|-------|----------|--------|--------|");

        // Обычные случаи
        test(new String[]{}, "put Aliya 15", "Aliya -> locker 2 (20 l)");
        test(new String[]{"put Aliya 15", "put Dias 25"}, "put Erlan 18", "Erlan -> locker 3 (20 l)");
        test(new String[]{"put Aliya 15"}, "take Aliya", "Aliya took the bag from locker 2");
        test(new String[]{"put Dias 25"}, "where Dias", "Dias: locker 4");
        test(new String[]{"put Aliya 15", "put Dias 25", "put Erlan 18"}, "report",
                "Occupied volume: 70 l (bags 58 l, empty 12 l)");

        // Особые случаи
        test(new String[]{}, "put Dias 30", "Dias -> locker 4 (30 l)");
        test(new String[]{}, "put Aliya 20", "Aliya -> locker 2 (20 l)");
        test(new String[]{"put Aliya 20"}, "put Dias 20", "Dias -> locker 3 (20 l)");
        test(new String[]{}, "put Timur 80", "Timur -> locker 6 (80 l)");
        test(new String[]{"put Aliya 15", "take Aliya"}, "put Dias 15", "Dias -> locker 2 (20 l)");
        test(new String[]{}, "put Timur 90", "Error: no free locker for Timur");

        // Неверные данные
        test(new String[]{}, "put Erlan 120", "Error: a bag must have 1-100 l");
        test(new String[]{}, "put Erlan 0", "Error: a bag must have 1-100 l");
        test(new String[]{}, "put Erlan abc", "Error: a bag size must be an integer");
        test(new String[]{"put Aliya 15"}, "put Aliya 5", "Error: Aliya already has a locker");
        test(new String[]{}, "take Bob", "Error: Bob has no locker");
        test(new String[]{}, "where Bob", "Error: Bob has no locker");
        test(new String[]{}, "put Aliya", "Error: usage: put <name> <bagSize>");
        test(new String[]{}, "fly Aliya", "Error: unknown command fly");

        String[] lines = Main.runBarcode("230789").split("\n");
        check("--barcode 230789", "Occupied volume: 180 l (bags 115 l, empty 65 l)", lines[lines.length - 1]);

        System.out.println();
        System.out.println("Passed " + passed + " of " + number);
    }

    private static void test(String[] before, String input, String expected) {
        LockerRoom room = new LockerRoom(6);
        Main.addLockers(room, "10 20 20 30 50 80");
        for (int i = 0; i < before.length; i++) {
            Main.execute(room, before[i]);
        }
        String output = Main.execute(room, input);
        String[] lines = output.split("\n");
        String shown = before.length == 0 ? input : String.join("; ", before) + "; " + input;
        check(shown, expected, lines[lines.length - 1]);
    }

    private static void check(String input, String expected, String actual) {
        number++;
        boolean ok = expected.equals(actual);
        if (ok) {
            passed++;
        }
        System.out.println("| " + number + " | " + input + " | " + expected + " | " + actual + " | "
                + (ok ? "PASS" : "FAIL") + " |");
    }
}
