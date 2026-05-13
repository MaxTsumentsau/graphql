package com.max2ba.graphql.util;

import com.max2ba.graphql.entity.Category;
import com.max2ba.graphql.entity.Product;
import com.max2ba.graphql.entity.Review;
import lombok.experimental.UtilityClass;
import org.jeasy.random.EasyRandom;
import org.jeasy.random.EasyRandomParameters;
import org.jeasy.random.validation.BeanValidationRandomizerRegistry;

import java.util.concurrent.ThreadLocalRandom;

import static org.jeasy.random.FieldPredicates.inClass;
import static org.jeasy.random.FieldPredicates.named;

@UtilityClass
public class RandomClassGenerator {
    private final EasyRandomParameters parameters = new EasyRandomParameters()
            .randomizerRegistry(new BeanValidationRandomizerRegistry())
            .randomize(named("id").and(inClass(Product.class)), () -> null)
            .randomize(named("id").and(inClass(Category.class)), () -> null)
            .randomize(named("id").and(inClass(Review.class)), () -> null);

    private final EasyRandom easyRandom = new EasyRandom(parameters);

    public <T> T create(Class<T> type) {
        return easyRandom.nextObject(type);
    }
}
