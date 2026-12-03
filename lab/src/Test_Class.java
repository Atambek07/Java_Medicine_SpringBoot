public class Test_Class {
    private String name;
    private Integer age;

    public Test_Class(String name, Integer age) {
        this.name = name;
        this.age = age;
    }

    @Override
    public String toString() {
        return name + " " + age;
    }
}

