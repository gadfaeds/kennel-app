package com.kennel.dogs;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

/**
 * Service layer: validates the rules and then calls the DAO.
 * The screen talks to this class, never directly to the DAO.
 */
public class DogService {

    private final DogDAO dao = new DogDAO();

    public List<Dog> list() throws SQLException {
        return dao.findAll();
    }

    public void add(Dog dog) throws SQLException {
        validate(dog);
        dao.insert(dog);
    }

    public void update(Dog dog) throws SQLException {
        validate(dog);
        dao.update(dog);
    }

    public void delete(int dogId) throws SQLException {
        dao.delete(dogId);
    }

    public List<DogDAO.Option> breeds() throws SQLException {
        return dao.findBreeds();
    }

    public List<DogDAO.Option> sizes() throws SQLException {
        return dao.findSizes();
    }

    public List<DogDAO.Option> people() throws SQLException {
        return dao.findPeople();
    }

    /** Throws IllegalArgumentException with a clear message when a rule is broken. */
    private void validate(Dog dog) {
        if (dog.getName() == null || dog.getName().isBlank()) {
            throw new IllegalArgumentException("Name is required.");
        }
        if (dog.getName().length() > 80) {
            throw new IllegalArgumentException("Name can have at most 80 characters.");
        }
        if (dog.getBreedCode() == null) {
            throw new IllegalArgumentException("Breed is required.");
        }
        if (dog.getSizeCode() == null) {
            throw new IllegalArgumentException("Size is required.");
        }
        if (!"Y".equals(dog.getAbandonedYn()) && !"N".equals(dog.getAbandonedYn())) {
            throw new IllegalArgumentException("Abandoned must be Y or N.");
        }
        if (dog.getAge() != null && dog.getAge() < 0) {
            throw new IllegalArgumentException("Age must be 0 or greater.");
        }
        if (dog.getWeight() != null && dog.getWeight().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Weight must be greater than 0.");
        }
        if (dog.getSellingPrice() != null && dog.getSellingPrice().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Selling price must be 0 or greater.");
        }
        if (dog.getDateArrived() != null && dog.getDateDeparted() != null
                && dog.getDateDeparted().isBefore(dog.getDateArrived())) {
            throw new IllegalArgumentException("Departure date cannot be before arrival date.");
        }
        if (dog.getDateArrived() != null && dog.getDateAdopted() != null
                && dog.getDateAdopted().isBefore(dog.getDateArrived())) {
            throw new IllegalArgumentException("Adoption date cannot be before arrival date.");
        }
    }
}
