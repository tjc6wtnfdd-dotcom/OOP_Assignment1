public class Student {
    private static final int MIN_BAG = 1;
    private static final int MAX_BAG = 100;

    private String name;
    private int bagSize;

    public Student(String name, int bagSize) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("a name must not be empty");
        }
        this.name = name.trim();
        setBagSize(bagSize);
    }

    public void setBagSize(int size) {
        if (size < MIN_BAG || size > MAX_BAG) {
            throw new IllegalArgumentException("a bag must have 1-100 l");
        }
        this.bagSize = size;
    }

    public String getName() {
        return name;
    }

    public int getBagSize() {
        return bagSize;
    }
}
