package com.sid.microservicegestiongarage.dto;

import com.sid.microservicegestiongarage.enums.CarburantType;
import com.sid.microservicegestiongarage.enums.VehiculeType;

public record VehiculeDTO(
        Long id,
        String brand,
        String model,
        Integer anneeFabrication,
        CarburantType typeCarburant,
        VehiculeType vehiculeType,
        Long garageId
) {
}
