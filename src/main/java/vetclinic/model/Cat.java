package vetclinic.model;

public class Cat extends Animal {

    public Cat(int id, String name, int age, Owner owner) {
        super(id, name, age, owner);
    }

    @Override
    public double getBasePrice() {
        return 35;
    }

    @Override
    public String getType() {
        return "Cat";
    }
}
