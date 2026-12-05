package bg.sofia.uni.fmi.mjt.maythecoursebewithyou.entity;

public record Course(String code, String title, Department department, int capacity) {
    public Course {
        if (code == null || code.isBlank()
            || title == null || title.isBlank()
            || department == null
            || capacity <= 0) {
            throw new IllegalArgumentException("Invalid arguments");
        }
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof Course other)) {
            return false;
        }

        return code.equals(other.code);
    }

    @Override
    public int hashCode() {
        return code.hashCode();
    }
}
