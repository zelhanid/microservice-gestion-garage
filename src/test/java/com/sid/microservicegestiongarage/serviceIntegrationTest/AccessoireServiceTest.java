package com.sid.microservicegestiongarage.serviceIntegrationTest;

import com.sid.microservicegestiongarage.dto.AccessoireDTO;
import com.sid.microservicegestiongarage.entity.Accessoire;
import com.sid.microservicegestiongarage.entity.Garage;
import com.sid.microservicegestiongarage.entity.Vehicule;
import com.sid.microservicegestiongarage.enums.AccessoireType;
import com.sid.microservicegestiongarage.enums.CarburantType;
import com.sid.microservicegestiongarage.enums.VehiculeType;
import com.sid.microservicegestiongarage.exception.NotFoundException;
import com.sid.microservicegestiongarage.repository.AccessoireRepository;
import com.sid.microservicegestiongarage.repository.GarageRepository;
import com.sid.microservicegestiongarage.repository.VehiculeRepository;
import com.sid.microservicegestiongarage.service.AccessoireService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
@Transactional
public class AccessoireServiceTest {

    @Autowired
    private AccessoireService accessoireService;
    @Autowired
    private GarageRepository garageRepository;
    @Autowired
    private VehiculeRepository vehiculeRepository;
    @Autowired
    private AccessoireRepository accessoireRepository;


    private Garage newGarage(String name) {
        Garage g = new Garage();
        g.setName(name);
        g.setAddress("Adr");
        g.setTelephone("+2126");
        g.setEmail(name.toLowerCase() + "@r.ma");
        g.setVille("Casa");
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

    private AccessoireDTO sampleDto(Long vehiculeId) {
        return new AccessoireDTO(
                null,
                "Pareprise",
                "Pareprise",
                BigDecimal.valueOf(900),
                AccessoireType.TECHNOLOGIE,
                vehiculeId
        );
    }


    @Test
    void createAccessoire() {
        Garage g = newGarage("G-Acc-1");
        Vehicule v = newVehicule(g, "Clio");

        AccessoireDTO created = accessoireService.createAccessoire(sampleDto(v.getId()));

        assertThat(created.id()).isNotNull();
        assertThat(created.name()).isEqualTo("Pareprise");
        assertThat(created.vehiculeId()).isEqualTo(v.getId());

        Accessoire reloaded = accessoireRepository.findById(created.id()).orElseThrow();
        assertThat(reloaded.getVehicule().getId()).isEqualTo(v.getId());
        assertThat(reloaded.getAccessoireType()).isEqualTo(AccessoireType.TECHNOLOGIE);
    }

    @Test
    void updateAccessoire() {
        Garage g = newGarage("G-Acc-2");
        Vehicule v1 = newVehicule(g, "Clio");
        Vehicule v2 = newVehicule(g, "Megane");

        Accessoire a = new Accessoire();
        a.setName("Boite à vitesse");
        a.setDescription("Boite à vitesse auto");
        a.setPrice(BigDecimal.valueOf(5000));
        a.setAccessoireType(AccessoireType.MECHANIQUE);
        a.setVehicule(v1);
        a = accessoireRepository.save(a);

        AccessoireDTO dto = new AccessoireDTO(
                a.getId(),
                "Parechoc",
                "Parechoc",
                BigDecimal.valueOf(350),
                AccessoireType.INTERIEUR,
                v2.getId()
        );

        AccessoireDTO updated = accessoireService.updateAccessoire(a.getId(), dto);

        assertThat(updated.description()).isEqualTo("Parechoc");
        assertThat(updated.price()).isEqualTo(BigDecimal.valueOf(350));
        assertThat(updated.accessoireType()).isEqualTo(AccessoireType.INTERIEUR);
        assertThat(updated.vehiculeId()).isEqualTo(v2.getId());

        Accessoire reload = accessoireRepository.findById(a.getId()).orElseThrow();
        assertThat(reload.getVehicule().getId()).isEqualTo(v2.getId());
        assertThat(reload.getAccessoireType()).isEqualTo(AccessoireType.INTERIEUR);
    }

    @Test
    void deleteAccessoire() {
        Garage g = newGarage("G-Acc-3");
        Vehicule v = newVehicule(g, "Clio");

        Accessoire a = new Accessoire();
        a.setName("Alerte-angle-mort");
        a.setDescription("Capteur AAM");
        a.setPrice(BigDecimal.valueOf(1200));
        a.setAccessoireType(AccessoireType.SECURITE);
        a.setVehicule(v);
        a = accessoireRepository.save(a);

        accessoireService.deleteAccessoire(a.getId());
        assertThat(accessoireRepository.findById(a.getId())).isEmpty();
    }

    @Test
    void listByVehicule() {
        Garage g = newGarage("G-Acc-4");
        Vehicule v = newVehicule(g, "Clio");

        assertThatThrownBy(() -> accessoireService.listByVehicule(v.getId()))
                .isInstanceOf(NotFoundException.class);

        accessoireService.createAccessoire(new AccessoireDTO(null, "Pareprise", "Pareprise",
                BigDecimal.valueOf(900), AccessoireType.TECHNOLOGIE, v.getId()));
        accessoireService.createAccessoire(new AccessoireDTO(null, "Parechoc", "Velours",
                BigDecimal.valueOf(350), AccessoireType.INTERIEUR, v.getId()));

        List<AccessoireDTO> list = accessoireService.listByVehicule(v.getId());
        assertThat(list).hasSize(2);
        assertThat(list).extracting(AccessoireDTO::name)
                .containsExactlyInAnyOrder("Pareprise", "Parechoc");
    }
}
