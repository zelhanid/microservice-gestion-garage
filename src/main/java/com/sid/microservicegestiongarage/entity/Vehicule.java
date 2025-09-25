package com.sid.microservicegestiongarage.entity;

import com.sid.microservicegestiongarage.enums.CarburantType;
import com.sid.microservicegestiongarage.enums.VehiculeType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
public class Vehicule {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String brand;
    private String model;
    private Integer anneeFabrication;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_carburant")
    private CarburantType typeCarburant;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_vehicule")
    private VehiculeType typeVehicule;


    @ManyToOne
    private Garage garage;

    @OneToMany(mappedBy = "vehicule", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Accessoire> accessoires = new ArrayList<>();

}