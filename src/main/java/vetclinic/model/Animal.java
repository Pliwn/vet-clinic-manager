package vetclinic.model;

import java.io.Serializable;

public abstract class Animal implements Comparable<Animal>, Serializable {
    private final int id;
    private final String name;
    private final int age;
    private final Owner owner;

    public Animal(int id, String name, int age, Owner owner) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be empty");
        }
        if (age < 0) {
            throw new IllegalArgumentException("Age cannot be negative");
        }
        this.id = id;
        this.name = name;
        this.age = age;
        this.owner = owner;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public Owner getOwner() {
        return owner;
    }

    public abstract double getBasePrice();

    public abstract String getType();

    @Override
    public int compareTo(Animal other) {
        return name.compareToIgnoreCase(other.name);
    }

    @Override
    public String toString() {
        return id + ". " + name + " (" + getType() + ", " + age + " years) - owner: " + owner.getName();
    }
}
