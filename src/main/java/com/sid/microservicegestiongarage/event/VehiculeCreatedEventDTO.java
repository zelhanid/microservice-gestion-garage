package com.sid.microservicegestiongarage.event;

public record VehiculeCreatedEventDTO(
        Long id,
        String brand,
        String model,
        Long garageId) {
}