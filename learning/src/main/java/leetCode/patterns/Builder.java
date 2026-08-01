package leetCode.patterns;


/*Without builder pattern

class Person {

    private String name;
    private int age;
    private String address;

    public Person(String name, int age, String address) {
        this.name = name;
        this.age = age;
        this.address = address;
    }

    @Override
    public String toString() {
        return "Person{name='" + name + "', age=" + age + ", address='" + address + "'}";
    }
}

public class Main {
    public static void main(String[] args) {
        Person person = new Person("John", 30, "New York");
        System.out.println(person);
    }
}*/


class Builder {
    private String name;
    private int age;
    private String address;

    // Private constructor to prevent direct object creation
    private Builder(PersonBuilder builder) {
        this.name = builder.name;
        this.age = builder.age;
        this.address = builder.address;
    }

    @Override
    public String toString() {
        return "Person{name='" + name + "', age=" + age + ", address='" + address + "'}";
    }

    // Static Builder Class
    public static class PersonBuilder {
        private String name;
        private int age;
        private String address;

        public PersonBuilder setName(String name) {
            this.name = name;
            return this;
        }

        public PersonBuilder setAge(int age) {
            this.age = age;
            return this;
        }

        public PersonBuilder setAddress(String address) {
            this.address = address;
            return this;
        }

        public Builder build() {
            return new Builder(this);
        }
    }
}

class Main {
    public static void main(String[] args) {
        Builder person = new Builder.PersonBuilder()
                .setName("John")
                .setAge(30)
                .setAddress("New York")
                .build();
        System.out.println(person);
    }
}

