package vetclinic.model;

public class Dog extends Animal {
    private final double weight;

    public Dog(int id, String name, int age, Owner owner, double weight) {
        super(id, name, age, owner);
        if (weight <= 0) {
            throw new IllegalArgumentException("Weight must be positive");
        }
        this.weight = weight;
    }

    public double getWeight() {
        return weight;
    }

    @Override
    public double getBasePrice() {
        // big dogs need more medicine and time
        if (weight > 25) {
            return 60;
        }
        return 45;
    }

    @Override
    public String getType() {
        return "Dog";
    }
}
