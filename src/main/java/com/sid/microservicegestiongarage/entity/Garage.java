package com.sid.microservicegestiongarage.entity;

import com.sid.microservicegestiongarage.enums.VehiculeType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Garage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String ville;
    private String address;
    private String telephone;
    private String email;

    @ElementCollection
    @CollectionTable(name = "garage_schedule", joinColumns = @JoinColumn(name = "garage_id"))
    private List<OpeningTime> horaires_ouverture = new ArrayList<>();


    @OneToMany(mappedBy = "garage", cascade = CascadeType.ALL)
    private List<Vehicule> vehicules = new ArrayList<>();

    @ElementCollection(targetClass = VehiculeType.class)
    @CollectionTable(name = "garage_supported_types", joinColumns = @JoinColumn(name = "garage_id"))
    @Column(name = "vehicule_type")
    @Enumerated(EnumType.STRING)
    private Set<VehiculeType> supportedTypes = new HashSet<>();
}
