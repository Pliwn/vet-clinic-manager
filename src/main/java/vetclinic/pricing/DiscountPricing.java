package vetclinic.pricing;

import vetclinic.model.Animal;

public class DiscountPricing implements PricingStrategy {
    private final int percent;

    public DiscountPricing(int percent) {
        if (percent < 0 || percent > 100) {
            throw new IllegalArgumentException("Discount must be between 0 and 100");
        }
        this.percent = percent;
    }

    @Override
    public double calculatePrice(Animal animal) {
        return animal.getBasePrice() * (100 - percent) / 100;
    }

    @Override
    public String getName() {
        return percent + "% discount";
    }
}
