package com.kennel.people.service;

import com.kennel.people.dao.PersonDAO;
import com.kennel.people.model.Person;
import com.kennel.people.model.PersonType;

import java.sql.SQLException;
import java.util.List;
import java.util.regex.Pattern;

public class PersonService {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private final PersonDAO personDAO;

    public PersonService(PersonDAO personDAO) {
        this.personDAO = new PersonDAO();
    }

    public List<PersonType> getAllPersonTypes() throws SQLException {
        return personDAO.findAllPersonTypes();
    }

    public List<Person> getAllPeople() throws SQLException {
        return personDAO.findAll();
    }

    public List<Person> getPeopleByType(String typeCode) throws SQLException {
        return personDAO.findByTypeCode(typeCode);
    }
    public void createPerson(Person person) throws Exception {
        validatePerson(person, true);
        personDAO.insert(person);
    }

    public void updatePerson(Person person) throws Exception {
        if (person.getPersonId() == null) {
            throw new IllegalArgumentException("Se requiere el ID de la persona para realizar la actualización.");
        }
        validatePerson(person, false);
        personDAO.update(person);
    }

    public void deletePerson(int personId) throws Exception {
        try {
            personDAO.delete(personId);
        } catch (SQLException e) {
            if ("23503".equals(e.getSQLState())) {
                throw new IllegalStateException(
                    "No es posible eliminar a esta persona, ya que aparece referenciada en perros, usuarios, tratamientos o solicitudes de adopción."
                );
            }
            throw e;
        }
    }

    private void validatePerson(Person person, boolean isNew) throws Exception {
        if (person == null) {
            throw new IllegalArgumentException("Los datos de la persona no pueden ser nulos.");
        }
        if (person.getPeopleTypeCode() == null || person.getPeopleTypeCode().isBlank()) {
            throw new IllegalArgumentException("El tipo de persona es obligatorio.");
        }
        if (person.getFirstName() == null || person.getFirstName().isBlank()) {
            throw new IllegalArgumentException("El nombre es obligatorio.");
        }
        if (person.getLastName() == null || person.getLastName().isBlank()) {
            throw new IllegalArgumentException("El apellido es obligatorio.");
        }

        String email = person.getEmailAddress();
        if (email != null && !email.isBlank()) {
            String trimmed = email.trim();

            if (!EMAIL_PATTERN.matcher(trimmed).matches()) {
                throw new IllegalArgumentException("Formato de dirección de Email no válido.");
            }

            Integer excludeId = isNew ? null : person.getPersonId();
            if (personDAO.emailExists(trimmed, excludeId)) {
                throw new IllegalArgumentException("Dirección Email '" + trimmed + "' ya existe.");
            }
        }
    }
}
