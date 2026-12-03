package com.kennel.people.model;

public class DogOption {
    private int dogId;
    private String name;
    private boolean available;

    public DogOption(int dogId, String name, boolean available) {
        this.dogId = dogId;
        this.name = name;
        this.available = available;
    }

    public int getDogId() {
        return dogId;
    }

    public String getName() {
        return name;
    }

    public boolean isAvailable() {
        return available;
    }

    @Override
    public String toString() {
        return dogId + " - " + name + (available ? "" : " [Unavailable]");
    }
}
