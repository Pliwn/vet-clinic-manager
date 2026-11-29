package vetclinic.pricing;

import vetclinic.model.Animal;

public class StandardPricing implements PricingStrategy {
    @Override
    public double calculatePrice(Animal animal) {
        return animal.getBasePrice();
    }

    @Override
    public String getName() {
        return "Standard price";
    }
}
