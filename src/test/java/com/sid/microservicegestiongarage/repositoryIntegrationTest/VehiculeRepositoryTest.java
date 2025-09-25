package com.sid.microservicegestiongarage.repositoryIntegrationTest;

import com.sid.microservicegestiongarage.entity.Garage;
import com.sid.microservicegestiongarage.entity.Vehicule;
import com.sid.microservicegestiongarage.enums.CarburantType;
import com.sid.microservicegestiongarage.enums.VehiculeType;
import com.sid.microservicegestiongarage.repository.GarageRepository;
import com.sid.microservicegestiongarage.repository.VehiculeRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class VehiculeRepositoryTest {

    @Autowired
    GarageRepository garageRepository;
    @Autowired
    VehiculeRepository vehiculeRepository;

    private Garage newGarage(String name) {
        Garage garage = new Garage();
        garage.setName("Casa");
        garage.setAddress("GarageSidiMaarouf");
        garage.setTelephone("+212600000000");
        garage.setEmail("zakaria.elhanid@gmail.com");
        garage.setVille("Casa");
        garage.setSupportedTypes(Set.of(VehiculeType.CITADINE));
        return garageRepository.save(garage);
    }

    private Vehicule newVehicule(Garage g, String model, int year, CarburantType fuel, VehiculeType type) {
        Vehicule v = new Vehicule();
        v.setBrand("Renault");
        v.setModel(model);
        v.setAnneeFabrication(year);
        v.setTypeCarburant(fuel);
        v.setTypeVehicule(type);
        v.setGarage(g);
        return vehiculeRepository.save(v);
    }

    @Test
    void save_and_findByGarageId() {
        Garage g = newGarage("G1");

        Vehicule v1 = newVehicule(g, "Clio", 2022, CarburantType.ESSENCE, VehiculeType.CITADINE);
        Vehicule v2 = newVehicule(g, "Austral", 2023, CarburantType.HYBRIDE, VehiculeType.SUV);

        var page = vehiculeRepository.findByGarageId(g.getId(), PageRequest.of(0, 10));
        assertThat(page.getTotalElements()).isEqualTo(2);
        List<Vehicule> list = page.getContent();
        assertThat(list).extracting(Vehicule::getModel).containsExactlyInAnyOrder("Clio", "Austral");
    }

    @Test
    void findByModelIgnoreCase_across_garages() {
        Garage g1 = newGarage("G1");
        Garage g2 = newGarage("G2");

        newVehicule(g1, "CLIO", 2022, CarburantType.ESSENCE, VehiculeType.CITADINE);
        newVehicule(g2, "clio", 2021, CarburantType.DIESEL, VehiculeType.CITADINE);

        var page = vehiculeRepository.findByModelIgnoreCase("Clio", PageRequest.of(0, 10));
        assertThat(page.getTotalElements()).isEqualTo(2);
    }

    @Test
    void countByGarageId() {
        Garage g = newGarage("G1");
        assertThat(vehiculeRepository.countByGarageId(g.getId())).isZero();

        newVehicule(g, "Clio", 2022, CarburantType.ESSENCE, VehiculeType.CITADINE);
        newVehicule(g, "Austral", 2023, CarburantType.HYBRIDE, VehiculeType.SUV);

        assertThat(vehiculeRepository.countByGarageId(g.getId())).isEqualTo(2);
    }
}
