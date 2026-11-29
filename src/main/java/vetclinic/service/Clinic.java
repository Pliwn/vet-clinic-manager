package vetclinic.service;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import vetclinic.exception.AppointmentConflictException;
import vetclinic.exception.NotFoundException;
import vetclinic.model.Animal;
import vetclinic.model.Appointment;
import vetclinic.model.Cat;
import vetclinic.model.Dog;
import vetclinic.model.Owner;
import vetclinic.model.Veterinarian;
import vetclinic.pricing.PricingStrategy;
import vetclinic.pricing.StandardPricing;

public class Clinic implements Serializable {
    private final List<Owner> owners = new ArrayList<>();
    private final List<Animal> animals = new ArrayList<>();
    private final List<Veterinarian> vets = new ArrayList<>();
    private final List<Appointment> appointments = new ArrayList<>();
    private PricingStrategy pricing = new StandardPricing();

    public Owner addOwner(String name, String phone) {
        Owner owner = new Owner(owners.size() + 1, name, phone);
        owners.add(owner);
        return owner;
    }

    public Dog addDog(int ownerId, String name, int age, double weight) throws NotFoundException {
        Owner owner = findOwner(ownerId);
        Dog dog = new Dog(animals.size() + 1, name, age, owner, weight);
        animals.add(dog);
        owner.addAnimal(dog);
        return dog;
    }

    public Cat addCat(int ownerId, String name, int age) throws NotFoundException {
        Owner owner = findOwner(ownerId);
        Cat cat = new Cat(animals.size() + 1, name, age, owner);
        animals.add(cat);
        owner.addAnimal(cat);
        return cat;
    }

    public Veterinarian addVet(String name) {
        Veterinarian vet = new Veterinarian(vets.size() + 1, name);
        vets.add(vet);
        return vet;
    }

    public Appointment bookAppointment(int animalId, int vetId, LocalDateTime dateTime)
            throws NotFoundException, AppointmentConflictException {
        Animal animal = findAnimal(animalId);
        Veterinarian vet = findVet(vetId);

        // the vet cannot have two appointments at the same time
        for (Appointment a : appointments) {
            if (a.getVet() == vet && a.getDateTime().equals(dateTime) && !a.isCompleted()) {
                throw new AppointmentConflictException(vet.getName() + " already has an appointment at "
                        + a.getDateTime().format(Appointment.FORMAT));
            }
        }

        Appointment appointment = new Appointment(appointments.size() + 1, animal, vet, dateTime);
        appointments.add(appointment);
        return appointment;
    }

    public double completeAppointment(int appointmentId) throws NotFoundException {
        Appointment appointment = findAppointment(appointmentId);
        if (appointment.isCompleted()) {
            throw new IllegalArgumentException("This appointment is already completed");
        }
        double price = pricing.calculatePrice(appointment.getAnimal());
        appointment.complete(price);
        return price;
    }

    public List<Animal> getAnimalsSortedByName() {
        List<Animal> sorted = new ArrayList<>(animals);
        Collections.sort(sorted);
        return sorted;
    }

    public List<Appointment> getAppointmentsSortedByDate() {
        List<Appointment> sorted = new ArrayList<>(appointments);
        sorted.sort((a, b) -> a.getDateTime().compareTo(b.getDateTime()));
        return sorted;
    }

    public Owner findOwner(int id) throws NotFoundException {
        for (Owner o : owners) {
            if (o.getId() == id) {
                return o;
            }
        }
        throw new NotFoundException("No owner with number " + id);
    }

    public Animal findAnimal(int id) throws NotFoundException {
        for (Animal a : animals) {
            if (a.getId() == id) {
                return a;
            }
        }
        throw new NotFoundException("No animal with number " + id);
    }

    public Veterinarian findVet(int id) throws NotFoundException {
        for (Veterinarian v : vets) {
            if (v.getId() == id) {
                return v;
            }
        }
        throw new NotFoundException("No vet with number " + id);
    }

    public Appointment findAppointment(int id) throws NotFoundException {
        for (Appointment a : appointments) {
            if (a.getId() == id) {
                return a;
            }
        }
        throw new NotFoundException("No appointment with number " + id);
    }

    public List<Owner> getOwners() {
        return new ArrayList<>(owners);
    }

    public List<Veterinarian> getVets() {
        return new ArrayList<>(vets);
    }

    public PricingStrategy getPricing() {
        return pricing;
    }

    public void setPricing(PricingStrategy pricing) {
        this.pricing = pricing;
    }
}
