package vetclinic.pricing;

import java.io.Serializable;

import vetclinic.model.Animal;

public interface PricingStrategy extends Serializable {
    double calculatePrice(Animal animal);

    String getName();
}
