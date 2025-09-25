package com.sid.microservicegestiongarage.repositoryIntegrationTest;

import com.sid.microservicegestiongarage.entity.Garage;
import com.sid.microservicegestiongarage.enums.VehiculeType;
import com.sid.microservicegestiongarage.repository.GarageRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import java.util.Set;
import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class GarageRepositoryTest {

    @Autowired
    GarageRepository garageRepository;

    private Garage newGarage(String name, String ville, Set<VehiculeType> supported) {
        Garage g = new Garage();
        g.setName(name);
        g.setVille(ville);
        g.setAddress("GarageSidiMaarouf");
        g.setTelephone("+212600000000");
        g.setEmail(name.toLowerCase() + "@r.ma");
        g.setSupportedTypes(supported);
        g = garageRepository.save(g);
        assertThat(g.getId()).isNotNull();
        assertThat(garageRepository.findById(g.getId())).isPresent();
        return g;
    }

    @Test
    void findAllGarages() {
        newGarage("G-B", "Rabat", Set.of(VehiculeType.SUV));
        newGarage("G-A", "Casa", Set.of(VehiculeType.CITADINE));
        newGarage("G-C", "Tanger", Set.of(VehiculeType.FOURGON_MOYEN));

        Page<Garage> page = garageRepository.findAll(
                PageRequest.of(0, 2, Sort.by(Sort.Direction.ASC, "name"))
        );

        assertThat(page.getTotalElements()).isEqualTo(3);
        assertThat(page.getContent()).extracting(Garage::getName)
                .containsExactly("G-A", "G-B");
    }

    @Test
    void searchBySupportedType() {
        Garage g1 = newGarage("G1", "Casa", Set.of(VehiculeType.CITADINE, VehiculeType.SUV));
        Garage g2 = newGarage("G2", "Rabat", Set.of(VehiculeType.FOURGON_MOYEN));
        Garage g3 = newGarage("G3", "Casa", Set.of(VehiculeType.CITADINE));

        Page<Garage> page = garageRepository.searchBySupportedType(
                VehiculeType.CITADINE, PageRequest.of(0, 10));

        assertThat(page.getContent()).extracting(Garage::getId)
                .containsExactlyInAnyOrder(g1.getId(), g3.getId());
        assertThat(page.getContent()).extracting(Garage::getId)
                .doesNotContain(g2.getId());
    }
}

