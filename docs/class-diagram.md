# UML Class Diagram

Source file: `class-diagram.mmd` (Mermaid, can be edited at https://mermaid.live).

```mermaid
classDiagram
    class Animal {
        <<abstract>>
        -int id
        -String name
        -int age
        -Owner owner
        +getBasePrice()* double
        +getType()* String
        +compareTo(Animal) int
    }
    class Dog {
        -double weight
        +getBasePrice() double
        +getType() String
    }
    class Cat {
        +getBasePrice() double
        +getType() String
    }
    class Owner {
        -int id
        -String name
        -String phone
        -List~Animal~ animals
        +addAnimal(Animal)
    }
    class Veterinarian {
        -int id
        -String name
    }
    class Appointment {
        -int id
        -LocalDateTime dateTime
        -boolean completed
        -double price
        +complete(double)
    }
    class PricingStrategy {
        <<interface>>
        +calculatePrice(Animal) double
        +getName() String
    }
    class StandardPricing
    class DiscountPricing {
        -int percent
    }
    class Clinic {
        -List~Owner~ owners
        -List~Animal~ animals
        -List~Veterinarian~ vets
        -List~Appointment~ appointments
        -PricingStrategy pricing
        +addOwner(name, phone) Owner
        +addDog(...) Dog
        +addCat(...) Cat
        +bookAppointment(animalId, vetId, dateTime) Appointment
        +completeAppointment(id) double
        +setPricing(PricingStrategy)
    }
    class FileStorage {
        -File file
        +save(Clinic)
        +load() Clinic
    }
    class Main {
        +main(String[])
    }
    class NotFoundException
    class AppointmentConflictException

    Animal <|-- Dog
    Animal <|-- Cat
    PricingStrategy <|.. StandardPricing
    PricingStrategy <|.. DiscountPricing

    Owner "1" -- "0..*" Animal : owns
    Appointment "0..*" --> "1" Animal
    Appointment "0..*" --> "1" Veterinarian
    Clinic "1" *-- "0..*" Appointment
    Clinic "1" o-- "0..*" Owner
    Clinic "1" o-- "0..*" Animal
    Clinic "1" o-- "0..*" Veterinarian
    Clinic --> "1" PricingStrategy : uses

    Main --> Clinic
    Main --> FileStorage
    FileStorage ..> Clinic
    Clinic ..> NotFoundException : throws
    Clinic ..> AppointmentConflictException : throws
```
