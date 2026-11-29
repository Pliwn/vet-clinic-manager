# Vet Clinic

This is my project for Programming 2. It is a console program for a small veterinary clinic. You can add owners and their pets, book appointments with a vet and get the price when the appointment is done.

## Problem

In a small vet clinic the appointments are often written on paper. Then a vet can get two patients at the same time or the prices are not always the same. My program saves all owners, animals and appointments, does not allow a vet to have two appointments at the same time and calculates the price.

## What you need

- Java 17 or newer
- Maven (IntelliJ already has Maven inside)

## Build and run

Build the project and run the tests:

```bash
mvn clean package
```

Start the program:

```bash
java -jar target/vet-clinic-manager-1.0.0.jar
```

You can also open `src/main/java/vetclinic/ui/Main.java` in IntelliJ or VS Code and click Run.

Only run the tests:

```bash
mvn test
```

The first time the program starts it adds some example data (2 vets, 2 owners, 3 animals). When you exit with 0 everything is saved in the file `clinic.dat` and loaded again next time.

## Example

```
Pricing: Standard price
1) List animals
2) Add owner
3) Add animal
4) Book appointment
5) List appointments
6) Complete appointment
7) Change pricing
0) Save and exit
Choose: 4
2. Luna (Cat, 3 years) - owner: Sara Fischer
1. Rocky (Dog, 5 years) - owner: Sara Fischer
3. Tom (Cat, 8 years) - owner: Mehmet Aydin
Animal number: 1
1. Dr. Laura Weber
2. Dr. Emre Demir
Vet number: 1
Date and time (yyyy-MM-dd HH:mm): 2026-12-01 10:00
Booked: 1. 2026-12-01 10:00 - Rocky with Dr. Laura Weber [waiting]
```

If you book another animal with Dr. Weber at the same time you get:
`Error: Dr. Laura Weber already has an appointment at 2026-12-01 10:00`

## Packages

- `model` - Animal, Dog, Cat, Owner, Veterinarian, Appointment
- `pricing` - PricingStrategy, StandardPricing, DiscountPricing
- `service` - Clinic (has all the lists and the rules)
- `storage` - FileStorage (saving and loading)
- `exception` - NotFoundException, AppointmentConflictException
- `ui` - Main (the menu)

## Requirements

- Encapsulation: all fields are private. The constructors check the values (name and phone not empty, age and weight not negative).
- Abstraction: `Animal` is an abstract class and `PricingStrategy` is an interface.
- Inheritance and polymorphism: `Dog` and `Cat` extend `Animal` and override `getBasePrice()` and `getType()`. The clinic only uses `Animal`, so it depends on the object which price is used (big dog 60 EUR, small dog 45 EUR, cat 35 EUR).
- Relationships: one owner has 0..* animals, one appointment has 1 animal and 1 vet, the clinic has the lists of everything.
- Collections and sorting: I use `ArrayList`. Animals are sorted by name with `Comparable`, appointments are sorted by date with a lambda `Comparator`.
- Exceptions: `NotFoundException` when a number does not exist and `AppointmentConflictException` when the vet is not free. If you type letters instead of a number the program asks again.
- Persistence: `FileStorage` saves the clinic with Java serialization (`ObjectOutputStream`) and try-with-resources.
- Tests: 7 JUnit tests in `ClinicTest`.

## Design pattern: Strategy

The clinic sometimes wants to give a discount. I did not want to change the code of `completeAppointment()` every time, so I used the Strategy pattern.

- `PricingStrategy` is the interface with `calculatePrice(Animal)`
- `StandardPricing` returns the normal price
- `DiscountPricing` returns the price minus a percent
- `Clinic` has a `PricingStrategy` and calls it when an appointment is completed

In the menu (option 7) you can change the pricing while the program is running. If the clinic wants a new price rule, I only need to write one new class.

The UML class diagram is in [docs/class-diagram.md](docs/class-diagram.md) and the user stories are in [docs/user-stories.md](docs/user-stories.md).

## Design decisions

- `Clinic` has all the data and checks the rules. `Main` only reads the input and prints.
- A vet is busy if there is already an appointment with this vet at exactly the same time. This keeps the check simple.
- I used serialization because it saves the whole clinic with only a few lines.

## Known limitations

- Vets can not be added in the menu, only in the example data.
- Appointments can not be cancelled.
- The program only checks the exact same time, not if two appointments overlap.

## Contributors

Onur Coşkun

## License

MIT
