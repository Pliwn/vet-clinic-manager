package vetclinic.ui;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

import vetclinic.exception.AppointmentConflictException;
import vetclinic.exception.NotFoundException;
import vetclinic.model.Animal;
import vetclinic.model.Appointment;
import vetclinic.model.Owner;
import vetclinic.model.Veterinarian;
import vetclinic.pricing.DiscountPricing;
import vetclinic.pricing.StandardPricing;
import vetclinic.service.Clinic;
import vetclinic.storage.FileStorage;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final FileStorage storage = new FileStorage("clinic.dat");
    private static Clinic clinic;

    public static void main(String[] args) {
        clinic = loadClinic();
        System.out.println("=== Vet Clinic ===");

        boolean running = true;
        while (running) {
            printMenu();
            int choice = readNumber("Choose: ");
            try {
                switch (choice) {
                    case 1:
                        listAnimals();
                        break;
                    case 2:
                        addOwner();
                        break;
                    case 3:
                        addAnimal();
                        break;
                    case 4:
                        bookAppointment();
                        break;
                    case 5:
                        listAppointments();
                        break;
                    case 6:
                        completeAppointment();
                        break;
                    case 7:
                        changePricing();
                        break;
                    case 0:
                        running = false;
                        break;
                    default:
                        System.out.println("Unknown option");
                }
            } catch (NotFoundException | AppointmentConflictException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid input: " + e.getMessage());
            }
        }

        saveClinic();
        System.out.println("Saved. Bye!");
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("Pricing: " + clinic.getPricing().getName());
        System.out.println("1) List animals");
        System.out.println("2) Add owner");
        System.out.println("3) Add animal");
        System.out.println("4) Book appointment");
        System.out.println("5) List appointments");
        System.out.println("6) Complete appointment");
        System.out.println("7) Change pricing");
        System.out.println("0) Save and exit");
    }

    private static void listAnimals() {
        for (Animal a : clinic.getAnimalsSortedByName()) {
            System.out.println(a);
        }
    }

    private static void addOwner() {
        String name = readText("Name: ");
        String phone = readText("Phone: ");
        Owner owner = clinic.addOwner(name, phone);
        System.out.println("Added owner number " + owner.getId());
    }

    private static void addAnimal() throws NotFoundException {
        for (Owner o : clinic.getOwners()) {
            System.out.println(o);
        }
        int ownerId = readNumber("Owner number: ");
        int type = readNumber("1) Dog  2) Cat: ");
        String name = readText("Name: ");
        int age = readNumber("Age: ");
        Animal animal;
        if (type == 1) {
            double weight = readNumber("Weight (kg): ");
            animal = clinic.addDog(ownerId, name, age, weight);
        } else if (type == 2) {
            animal = clinic.addCat(ownerId, name, age);
        } else {
            System.out.println("Unknown type");
            return;
        }
        System.out.println("Added: " + animal);
    }

    private static void bookAppointment() throws NotFoundException, AppointmentConflictException {
        listAnimals();
        int animalId = readNumber("Animal number: ");
        clinic.findAnimal(animalId);
        for (Veterinarian v : clinic.getVets()) {
            System.out.println(v);
        }
        int vetId = readNumber("Vet number: ");
        clinic.findVet(vetId);
        LocalDateTime dateTime = readDateTime("Date and time (yyyy-MM-dd HH:mm): ");
        Appointment appointment = clinic.bookAppointment(animalId, vetId, dateTime);
        System.out.println("Booked: " + appointment);
    }

    private static void listAppointments() {
        for (Appointment a : clinic.getAppointmentsSortedByDate()) {
            System.out.println(a);
        }
    }

    private static void completeAppointment() throws NotFoundException {
        listAppointments();
        int id = readNumber("Appointment number: ");
        double price = clinic.completeAppointment(id);
        System.out.println("Completed. Price: " + price + " EUR");
    }

    private static void changePricing() {
        int choice = readNumber("1) Standard  2) Discount: ");
        if (choice == 1) {
            clinic.setPricing(new StandardPricing());
        } else if (choice == 2) {
            int percent = readNumber("Discount percent: ");
            clinic.setPricing(new DiscountPricing(percent));
        }
        System.out.println("Pricing is now: " + clinic.getPricing().getName());
    }

    private static String readText(String message) {
        System.out.print(message);
        return scanner.nextLine().trim();
    }

    private static int readNumber(String message) {
        while (true) {
            try {
                return Integer.parseInt(readText(message));
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number.");
            }
        }
    }

    private static LocalDateTime readDateTime(String message) {
        while (true) {
            try {
                return LocalDateTime.parse(readText(message), Appointment.FORMAT);
            } catch (DateTimeParseException e) {
                System.out.println("Wrong format, example: 2026-12-01 10:30");
            }
        }
    }

    private static Clinic loadClinic() {
        if (storage.exists()) {
            try {
                return storage.load();
            } catch (IOException | ClassNotFoundException e) {
                System.out.println("Could not read saved data, starting with sample data.");
            }
        }
        return createSampleData();
    }

    private static void saveClinic() {
        try {
            storage.save(clinic);
        } catch (IOException e) {
            System.out.println("Could not save: " + e.getMessage());
        }
    }

    private static Clinic createSampleData() {
        Clinic sample = new Clinic();
        sample.addVet("Dr. Laura Weber");
        sample.addVet("Dr. Emre Demir");
        Owner sara = sample.addOwner("Sara Fischer", "0151 2345678");
        Owner mehmet = sample.addOwner("Mehmet Aydin", "0160 9876543");
        try {
            sample.addDog(sara.getId(), "Rocky", 5, 32);
            sample.addCat(sara.getId(), "Luna", 3);
            sample.addCat(mehmet.getId(), "Tom", 8);
        } catch (NotFoundException e) {
            System.out.println(e.getMessage());
        }
        return sample;
    }
}
