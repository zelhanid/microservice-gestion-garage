package com.sid.microservicegestiongarage.dto;

import com.sid.microservicegestiongarage.enums.AccessoireType;
import jakarta.persistence.Column;

import java.math.BigDecimal;

public record AccessoireDTO(
        Long id,
        String name,
        String description,
        BigDecimal price,
        AccessoireType accessoireType,
        Long vehiculeId
) {
}