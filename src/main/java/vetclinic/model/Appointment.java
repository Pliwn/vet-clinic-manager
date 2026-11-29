package vetclinic.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Appointment implements Serializable {
    public static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final int id;
    private final Animal animal;
    private final Veterinarian vet;
    private final LocalDateTime dateTime;
    private boolean completed;
    private double price;

    public Appointment(int id, Animal animal, Veterinarian vet, LocalDateTime dateTime) {
        this.id = id;
        this.animal = animal;
        this.vet = vet;
        this.dateTime = dateTime;
    }

    public int getId() {
        return id;
    }

    public Animal getAnimal() {
        return animal;
    }

    public Veterinarian getVet() {
        return vet;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public boolean isCompleted() {
        return completed;
    }

    public double getPrice() {
        return price;
    }

    public void complete(double price) {
        this.completed = true;
        this.price = price;
    }

    @Override
    public String toString() {
        String status = "waiting";
        if (completed) {
            status = "done, paid " + price + " EUR";
        }
        return id + ". " + dateTime.format(FORMAT) + " - " + animal.getName() + " with " + vet.getName()
                + " [" + status + "]";
    }
}
