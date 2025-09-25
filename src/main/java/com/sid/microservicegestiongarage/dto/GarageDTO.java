package com.sid.microservicegestiongarage.dto;

import com.sid.microservicegestiongarage.entity.OpeningTime;
import com.sid.microservicegestiongarage.enums.VehiculeType;
import java.util.List;
import java.util.Set;

public record GarageDTO(
        Long id,
        String name,
        String ville,
        String address,
        String telephone,
        String email,
        List<OpeningTime> horaires_ouverture,
        Set<VehiculeType> supportedTypes  ) {
}
