package com.pesu.expensesubsystem.enums;

public enum CategoryType {
    TRAVEL("Travel", "Flight, train, taxi, fuel"),
    FOOD("Food", "Meals, groceries, restaurants"),
    ACCOMMODATION("Accommodation", "Hotels, lodging"),
    OTHER("Other", "Miscellaneous expenses");
    
    private final String displayName;
    private final String description;
    
    CategoryType(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }
    
    public String getDisplayName() { return displayName; }
    public String getDescription() { return description; }
}