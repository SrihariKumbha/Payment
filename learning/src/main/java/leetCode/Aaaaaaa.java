package leetCode;

class Person {
    private String name;
    private int age;

    public Person setName(String name) {
        this.name = name;
        return this;
    }

    public Person getAge() {
        this.age=44;
        return this;
    }

    public Person display() {
        System.out.println("Name: " + name + ", Age: " + age);
        return this;
    }
}

public class Aaaaaaa {
    public static void main(String[] args) {
        new Person()
                .setName("John")
                .getAge()
                .display();
    }
}

