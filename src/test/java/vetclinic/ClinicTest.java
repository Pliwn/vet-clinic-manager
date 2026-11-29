package vetclinic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import vetclinic.exception.AppointmentConflictException;
import vetclinic.exception.NotFoundException;
import vetclinic.model.Animal;
import vetclinic.model.Dog;
import vetclinic.pricing.DiscountPricing;
import vetclinic.service.Clinic;
import vetclinic.storage.FileStorage;

class ClinicTest {
    private static final LocalDateTime TEN_O_CLOCK = LocalDateTime.of(2026, 12, 1, 10, 0);
    private Clinic clinic;

    @BeforeEach
    void setUp() throws Exception {
        clinic = new Clinic();
        clinic.addVet("Dr. Weber");
        clinic.addOwner("Anna", "0151 1234567");
        clinic.addDog(1, "Rex", 4, 30);
        clinic.addCat(1, "Mia", 2);
    }

    @Test
    void dogAndCatHaveDifferentPrices() throws Exception {
        assertEquals(60, clinic.findAnimal(1).getBasePrice());
        assertEquals(35, clinic.findAnimal(2).getBasePrice());
        assertEquals(45, new Dog(9, "Small", 1, clinic.findOwner(1), 8).getBasePrice());
    }

    @Test
    void vetCannotHaveTwoAppointmentsAtTheSameTime() throws Exception {
        clinic.bookAppointment(1, 1, TEN_O_CLOCK);
        assertThrows(AppointmentConflictException.class,
                () -> clinic.bookAppointment(2, 1, TEN_O_CLOCK));
        clinic.bookAppointment(2, 1, TEN_O_CLOCK.plusMinutes(30));
    }

    @Test
    void unknownNumbersThrowNotFound() {
        assertThrows(NotFoundException.class, () -> clinic.findAnimal(99));
        assertThrows(NotFoundException.class, () -> clinic.bookAppointment(1, 5, TEN_O_CLOCK));
    }

    @Test
    void invalidInputIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> clinic.addOwner("", "0151 1234567"));
        assertThrows(IllegalArgumentException.class, () -> clinic.addOwner("Bob", ""));
        assertThrows(IllegalArgumentException.class, () -> clinic.addDog(1, "Rex", -2, 10));
    }

    @Test
    void pricingStrategyCanBeChanged() throws Exception {
        clinic.bookAppointment(1, 1, TEN_O_CLOCK);
        clinic.bookAppointment(2, 1, TEN_O_CLOCK.plusHours(1));

        assertEquals(60, clinic.completeAppointment(1));
        clinic.setPricing(new DiscountPricing(20));
        assertEquals(28, clinic.completeAppointment(2));
    }

    @Test
    void animalsAreSortedByName() {
        List<Animal> animals = clinic.getAnimalsSortedByName();
        assertEquals("Mia", animals.get(0).getName());
        assertEquals("Rex", animals.get(1).getName());
    }

    @Test
    void clinicCanBeSavedAndLoaded(@TempDir File folder) throws Exception {
        clinic.bookAppointment(1, 1, TEN_O_CLOCK);
        FileStorage storage = new FileStorage(new File(folder, "test.dat").getPath());
        storage.save(clinic);

        Clinic loaded = storage.load();
        assertTrue(storage.exists());
        assertEquals(2, loaded.getAnimalsSortedByName().size());
        assertEquals("Rex", loaded.findAppointment(1).getAnimal().getName());
    }
}
