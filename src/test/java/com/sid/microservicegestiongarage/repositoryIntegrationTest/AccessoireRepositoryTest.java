package com.sid.microservicegestiongarage.repositoryIntegrationTest;

import com.sid.microservicegestiongarage.entity.Accessoire;
import com.sid.microservicegestiongarage.entity.Garage;
import com.sid.microservicegestiongarage.entity.Vehicule;
import com.sid.microservicegestiongarage.enums.AccessoireType;
import com.sid.microservicegestiongarage.enums.CarburantType;
import com.sid.microservicegestiongarage.enums.VehiculeType;
import com.sid.microservicegestiongarage.repository.AccessoireRepository;
import com.sid.microservicegestiongarage.repository.GarageRepository;
import com.sid.microservicegestiongarage.repository.VehiculeRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class AccessoireRepositoryTest {

    @Autowired
    GarageRepository garageRepository;
    @Autowired
    VehiculeRepository vehiculeRepository;
    @Autowired
    AccessoireRepository accessoireRepository;

    private Garage newGarage(String name) {
        Garage g = new Garage();
        g.setName("Casa");
        g.setAddress("GarageSidiMaarouf");
        g.setTelephone("+212600000000");
        g.setEmail("zakaria.elhanid@gmail.com");
        g.setVille("Casa");
        g.setSupportedTypes(Set.of(VehiculeType.CITADINE));
        return garageRepository.save(g);
    }

    private Vehicule newVehicule(Garage g, String model) {
        Vehicule v = new Vehicule();
        v.setBrand("Renault");
        v.setModel(model);
        v.setAnneeFabrication(2022);
        v.setTypeCarburant(CarburantType.ESSENCE);
        v.setTypeVehicule(VehiculeType.CITADINE);
        v.setGarage(g);
        return vehiculeRepository.save(v);
    }

    private Accessoire newAccessoire(Vehicule v, String name, double price, AccessoireType type) {
        Accessoire a = new Accessoire();
        a.setName(name);
        a.setDescription("Desc " + name);
        a.setPrice(BigDecimal.valueOf(price));
        a.setAccessoireType(type);
        a.setVehicule(v);
        return accessoireRepository.save(a);
    }

    @Test
    void findByVehiculeId() {
        Garage g = newGarage("G1");
        Vehicule v = newVehicule(g, "Clio");

        Accessoire a1 = newAccessoire(v, "PAREPRISE", 900, AccessoireType.EXTERIEUR);
        Accessoire a2 = newAccessoire(v, "PARECHOC", 300, AccessoireType.EXTERIEUR);

        List<Accessoire> list = accessoireRepository.findByVehiculeId(v.getId());
        assertThat(list).extracting(Accessoire::getId)
                .containsExactlyInAnyOrder(a1.getId(), a2.getId());
    }

    @Test
    void findGaragesHavingAccessory() {
        Garage g1 = newGarage("G2");
        Garage g2 = newGarage("G3");
        Vehicule v1 = newVehicule(g1, "Clio");
        Vehicule v2 = newVehicule(g2, "Austral");

        newAccessoire(v1, "PAREPRISE", 900, AccessoireType.EXTERIEUR);
        newAccessoire(v2, "PARECHOC", 300, AccessoireType.EXTERIEUR);

        List<Garage> gpsGarages = accessoireRepository.findGaragesHavingAccessory("PAREPRISE");
        assertThat(gpsGarages).extracting(Garage::getId).containsExactly(g1.getId());

        List<Garage> tapisGarages = accessoireRepository.findGaragesHavingAccessory("PARECHOC");
        assertThat(tapisGarages).extracting(Garage::getId).containsExactly(g2.getId());
    }
}
