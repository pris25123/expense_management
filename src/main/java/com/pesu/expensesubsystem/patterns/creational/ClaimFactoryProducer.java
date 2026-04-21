package com.pesu.expensesubsystem.patterns.creational;

import com.pesu.expensesubsystem.enums.CategoryType;

public class ClaimFactoryProducer {
    public static ClaimFactory getFactory(CategoryType category) {
        switch (category) {
            case TRAVEL: return new TravelClaimFactory();
            case FOOD: return new FoodClaimFactory();
            case ACCOMMODATION: return new AccommodationClaimFactory();
            case OTHER: return new OtherClaimFactory();
            default: throw new IllegalArgumentException("Unknown category: " + category);
        }
    }
}