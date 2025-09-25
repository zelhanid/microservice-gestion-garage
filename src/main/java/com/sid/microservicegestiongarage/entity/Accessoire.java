package com.sid.microservicegestiongarage.entity;

import com.sid.microservicegestiongarage.enums.AccessoireType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class Accessoire {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String description;
    private BigDecimal price;
    @Enumerated(EnumType.STRING)
    private AccessoireType accessoireType;

    @ManyToOne(fetch = FetchType.LAZY)
    private Vehicule vehicule;
}
