package com.sid.microservicegestiongarage.serviceIntegrationTest;

import com.sid.microservicegestiongarage.dto.VehiculeDTO;
import com.sid.microservicegestiongarage.entity.Garage;
import com.sid.microservicegestiongarage.entity.Vehicule;
import com.sid.microservicegestiongarage.enums.CarburantType;
import com.sid.microservicegestiongarage.enums.VehiculeType;
import com.sid.microservicegestiongarage.event.VehiculeEventPublisher;
import com.sid.microservicegestiongarage.repository.GarageRepository;
import com.sid.microservicegestiongarage.repository.VehiculeRepository;
import com.sid.microservicegestiongarage.service.VehiculeService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
public class VehiculeServiceTest {

    @Autowired
    private VehiculeService vehiculeService;
    @Autowired
    private GarageRepository garageRepository;
    @Autowired
    private VehiculeRepository vehiculeRepository;
    @MockitoSpyBean
    private VehiculeEventPublisher publisher;

    private Garage newGarage(String name) {
        Garage g = new Garage();
        g.setName(name);
        g.setAddress("Casablanca-Sidi Maaroud");
        g.setTelephone("+2126006170908");
        g.setEmail(name.toLowerCase() + "zakaria.elhanid@renault.ma");
        g.setVille("Casablanca");
        return garageRepository.save(g);
    }

    private VehiculeDTO viheculeDto(Long garageId) {
        return new VehiculeDTO(
                null,
                "Renault",
                "Clio",
                2022,
                CarburantType.ESSENCE,
                VehiculeType.CITADINE,
                garageId
        );
    }

    @Test
    void addToGarage() {
        Garage g = newGarage("G1");

        VehiculeDTO saved = vehiculeService.addToGarage(g.getId(), viheculeDto(g.getId()));
        assertThat(saved.id()).isNotNull();

        Mockito.verify(publisher, Mockito.timeout(300))
                .publish(Mockito.argThat(e ->
                        e.id().equals(saved.id()) &&
                                e.garageId().equals(g.getId()) &&
                                "Renault".equals(e.brand())));

        var page = vehiculeService.listByGarageId(g.getId(), PageRequest.of(0, 10));
        assertThat(page.getTotalElements()).isEqualTo(1);
    }

    @Test
    void addToGarage_blocks_when_reaching_capacity_50() {
        Garage g = newGarage("GCap");

        for (int i = 0; i < 50; i++) {
            Vehicule v = new Vehicule();
            v.setBrand("Renault");
            v.setModel("Clio");
            v.setAnneeFabrication(2020);
            v.setTypeCarburant(CarburantType.ESSENCE);
            v.setTypeVehicule(VehiculeType.CITADINE);
            v.setGarage(g);
            vehiculeRepository.save(v);
        }
        assertThat(vehiculeRepository.countByGarageId(g.getId())).isEqualTo(50);

        assertThatThrownBy(() -> vehiculeService.addToGarage(g.getId(), viheculeDto(g.getId())))
                .isInstanceOf(com.sid.microservicegestiongarage.exception.CapacityExceededException.class);
    }

    @Test
    void updateVehicule() {
        Garage g = newGarage("G2");

        Vehicule v = new Vehicule();
        v.setBrand("Renault");
        v.setModel("Clio");
        v.setAnneeFabrication(2022);
        v.setTypeCarburant(CarburantType.ESSENCE);
        v.setTypeVehicule(VehiculeType.CITADINE);
        v.setGarage(g);
        v = vehiculeRepository.save(v);

        VehiculeDTO dto = new VehiculeDTO(
                v.getId(),
                "Renault",
                "Clio V",
                2023,
                CarburantType.HYBRIDE,
                VehiculeType.CITADINE,
                g.getId()
        );

        VehiculeDTO updated = vehiculeService.updateVehicule(v.getId(), dto);

        assertThat(updated.model()).isEqualTo("Clio V");
        assertThat(updated.typeCarburant()).isEqualTo(CarburantType.HYBRIDE);
    }

    @Test
    void deleteVehicule() {
        Garage g = newGarage("G3");

        Vehicule v = new Vehicule();
        v.setBrand("Renault");
        v.setModel("Austral");
        v.setAnneeFabrication(2023);
        v.setTypeCarburant(CarburantType.HYBRIDE);
        v.setTypeVehicule(VehiculeType.SUV);
        v.setGarage(g);
        v = vehiculeRepository.save(v);

        vehiculeService.deleteVehicule(v.getId());
        assertThat(vehiculeRepository.findById(v.getId())).isEmpty();
    }

    @Test
    void listByModel() {
        Garage g1 = newGarage("G4");
        Garage g2 = newGarage("G5");

        Vehicule v1 = new Vehicule();
        v1.setBrand("Renault");
        v1.setModel("CLIO");
        v1.setAnneeFabrication(2021);
        v1.setTypeCarburant(CarburantType.DIESEL);
        v1.setTypeVehicule(VehiculeType.CITADINE);
        v1.setGarage(g1);
        vehiculeRepository.save(v1);

        Vehicule v2 = new Vehicule();
        v2.setBrand("Renault");
        v2.setModel("clio");
        v2.setAnneeFabrication(2022);
        v2.setTypeCarburant(CarburantType.ESSENCE);
        v2.setTypeVehicule(VehiculeType.CITADINE);
        v2.setGarage(g2);
        vehiculeRepository.save(v2);

        var page = vehiculeService.listByModel("Clio", PageRequest.of(0, 10));
        assertThat(page.getTotalElements()).isEqualTo(2);
    }
}
