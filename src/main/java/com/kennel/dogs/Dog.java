package com.kennel.dogs;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Model class: one object = one row of the Dogs table.
 * Nullable columns use wrapper types (Integer, BigDecimal, LocalDate) so they can hold null.
 */
public class Dog {

    private int dogId;
    private String breedCode;
    private String breedName;      // comes from the Breeds table (only for display)
    private Integer personId;      // owner or contact, can be null
    private String sizeCode;
    private String sizeName;       // comes from the Sizes table (only for display)
    private String abandonedYn;    // 'Y' or 'N'
    private String name;
    private Integer age;
    private LocalDate dateOfBirth;
    private String gender;
    private BigDecimal weight;
    private LocalDate dateArrived;
    private LocalDate dateAdopted;
    private LocalDate dateDeparted;
    private BigDecimal sellingPrice;
    private String otherDetails;

    public int getDogId() { return dogId; }
    public void setDogId(int dogId) { this.dogId = dogId; }

    public String getBreedCode() { return breedCode; }
    public void setBreedCode(String breedCode) { this.breedCode = breedCode; }

    public String getBreedName() { return breedName; }
    public void setBreedName(String breedName) { this.breedName = breedName; }

    public Integer getPersonId() { return personId; }
    public void setPersonId(Integer personId) { this.personId = personId; }

    public String getSizeCode() { return sizeCode; }
    public void setSizeCode(String sizeCode) { this.sizeCode = sizeCode; }

    public String getSizeName() { return sizeName; }
    public void setSizeName(String sizeName) { this.sizeName = sizeName; }

    public String getAbandonedYn() { return abandonedYn; }
    public void setAbandonedYn(String abandonedYn) { this.abandonedYn = abandonedYn; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }

    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public BigDecimal getWeight() { return weight; }
    public void setWeight(BigDecimal weight) { this.weight = weight; }

    public LocalDate getDateArrived() { return dateArrived; }
    public void setDateArrived(LocalDate dateArrived) { this.dateArrived = dateArrived; }

    public LocalDate getDateAdopted() { return dateAdopted; }
    public void setDateAdopted(LocalDate dateAdopted) { this.dateAdopted = dateAdopted; }

    public LocalDate getDateDeparted() { return dateDeparted; }
    public void setDateDeparted(LocalDate dateDeparted) { this.dateDeparted = dateDeparted; }

    public BigDecimal getSellingPrice() { return sellingPrice; }
    public void setSellingPrice(BigDecimal sellingPrice) { this.sellingPrice = sellingPrice; }

    public String getOtherDetails() { return otherDetails; }
    public void setOtherDetails(String otherDetails) { this.otherDetails = otherDetails; }
}
