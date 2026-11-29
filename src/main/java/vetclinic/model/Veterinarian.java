package vetclinic.model;

import java.io.Serializable;

public class Veterinarian implements Serializable {
    private final int id;
    private final String name;

    public Veterinarian(int id, String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be empty");
        }
        this.id = id;
        this.name = name;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return id + ". " + name;
    }
}
