package com.example.webdev2.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;

public class PatchPigRequest {

    // All fields are optional for PATCH; supplied values are still validated.
    @Size(max = 50, message = "Tag number must not exceed 50 characters")
    private String tagNumber;

    @Size(max = 100, message = "Name must not exceed 100 characters")
    private String name;

    @Size(max = 50, message = "Breed must not exceed 50 characters")
    private String breed;

    @DecimalMin(value = "0.1", message = "Weight must be at least 0.1 kg")
    private Double weightKg;

    public PatchPigRequest() {
    }

    public String getTagNumber() {
        return tagNumber;
    }

    public void setTagNumber(String tagNumber) {
        this.tagNumber = tagNumber;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getBreed() {
        return breed;
    }

    public void setBreed(String breed) {
        this.breed = breed;
    }

    public Double getWeightKg() {
        return weightKg;
    }

    public void setWeightKg(Double weightKg) {
        this.weightKg = weightKg;
    }
}
