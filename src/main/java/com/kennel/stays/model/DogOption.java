package com.kennel.stays.model;

/** A dog choice for a JComboBox. */
public record DogOption(int dogId, String name) {
    @Override
    public String toString() {
        return name + " (#" + dogId + ")";
    }
}
