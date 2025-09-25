package com.sid.microservicegestiongarage.serviceIntegrationTest;

import com.sid.microservicegestiongarage.dto.GarageDTO;
import com.sid.microservicegestiongarage.entity.Accessoire;
import com.sid.microservicegestiongarage.entity.Garage;
import com.sid.microservicegestiongarage.entity.OpeningTime;
import com.sid.microservicegestiongarage.entity.Vehicule;
import com.sid.microservicegestiongarage.enums.AccessoireType;
import com.sid.microservicegestiongarage.enums.CarburantType;
import com.sid.microservicegestiongarage.enums.VehiculeType;
import com.sid.microservicegestiongarage.exception.NotFoundException;
import com.sid.microservicegestiongarage.repository.AccessoireRepository;
import com.sid.microservicegestiongarage.repository.GarageRepository;
import com.sid.microservicegestiongarage.repository.VehiculeRepository;
import com.sid.microservicegestiongarage.service.GarageService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
@Transactional
public class GarageServiceTest {

    @Autowired
    private GarageService garageService;
    @Autowired
    private GarageRepository garageRepository;
    @Autowired
    private VehiculeRepository vehiculeRepository;
    @Autowired
    private AccessoireRepository accessoireRepository;

    private List<OpeningTime> sampleHoraires() {
        List<OpeningTime> list = new ArrayList<>();
        list.add(OpeningTime.builder()
                .dayOfWeek(DayOfWeek.MONDAY)
                .startTime(LocalTime.of(9, 0))
                .endTime(LocalTime.of(18, 0))
                .build());
        return list;
    }

    private GarageDTO newGarageDTO(String name, Set<VehiculeType> supported) {
        return new GarageDTO(
                null,
                name,
                "Casablanca",
                "Casa - Maarif",
                "+212600000000",
                "zakaria.elhanid@renault.ma",
                sampleHoraires(),
                supported
        );
    }

    @Test
    void create_get_update_delete() {
        /*----------------------------------------------------------------------------------------------------*/

        GarageDTO created = garageService.createGarage(newGarageDTO("G1", Set.of(VehiculeType.CITADINE)));
        assertThat(created.id()).isNotNull();
        assertThat(created.name()).isEqualTo("G1");

        /*----------------------------------------------------------------------------------------------------*/

        GarageDTO loaded = garageService.getGarageById(created.id());
        assertThat(loaded.ville()).isEqualTo("Casablanca");
        assertThat(loaded.supportedTypes()).contains(VehiculeType.CITADINE);

        /*----------------------------------------------------------------------------------------------------*/

        GarageDTO updateDto = new GarageDTO(
                created.id(),
                "G1-Updated",
                loaded.ville(),
                loaded.address(),
                loaded.telephone(),
                loaded.email(),
                loaded.horaires_ouverture(),
                loaded.supportedTypes()
        );
        GarageDTO updated = garageService.updateGarage(created.id(), updateDto);
        assertThat(updated.name()).isEqualTo("G1-Updated");

        /*----------------------------------------------------------------------------------------------------*/

        garageService.deleteGarage(created.id());
        assertThatThrownBy(() -> garageService.getGarageById(created.id()))
                .isInstanceOf(NotFoundException.class);

    }

    @Test
    void getAllGarages() {

        garageService.createGarage(newGarageDTO("G-A", Set.of(VehiculeType.SUV)));
        garageService.createGarage(newGarageDTO("G-B", Set.of(VehiculeType.CITADINE)));
        garageService.createGarage(newGarageDTO("G-C", Set.of(VehiculeType.COUPE)));

        Page<GarageDTO> page = garageService.getAllGarages(
                PageRequest.of(0, 2, Sort.by(Sort.Direction.ASC, "name"))
        );

        assertThat(page.getTotalElements()).isEqualTo(3);
        assertThat(page.getContent()).extracting(GarageDTO::name).containsExactly("G-A", "G-B");
    }

    @Test
    void searchBySupportedType() {
        garageService.createGarage(newGarageDTO("G-Citadine-1", Set.of(VehiculeType.CITADINE)));
        garageService.createGarage(newGarageDTO("G-Citadine-2", Set.of(VehiculeType.CITADINE, VehiculeType.SUV)));
        garageService.createGarage(newGarageDTO("G-SUV", Set.of(VehiculeType.SUV)));

        Page<GarageDTO> cit = garageService.searchBySupportedType(VehiculeType.CITADINE, PageRequest.of(0, 10));
        assertThat(cit.getTotalElements()).isGreaterThanOrEqualTo(2);

        assertThatThrownBy(() -> garageService.searchBySupportedType(VehiculeType.FOURGON_GRAND, PageRequest.of(0, 10)))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void searchByAccessoryAvailability() {
        Garage g = new Garage();
        g.setName("G-Acc");
        g.setVille("Casa");
        g.setAddress("Adr");
        g.setTelephone("+2126");
        g.setEmail("acc@test.ma");
        g.setSupportedTypes(Set.of(VehiculeType.CITADINE));
        g = garageRepository.save(g);

        Vehicule v = new Vehicule();
        v.setBrand("Renault");
        v.setModel("Clio");
        v.setAnneeFabrication(2022);
        v.setTypeCarburant(CarburantType.ESSENCE);
        v.setTypeVehicule(VehiculeType.CITADINE);
        v.setGarage(g);
        v = vehiculeRepository.save(v);

        Accessoire a = new Accessoire();
        a.setName("Pareprise");
        a.setDescription("Pareprise");
        a.setPrice(BigDecimal.valueOf(900));
        a.setAccessoireType(AccessoireType.TECHNOLOGIE);
        a.setVehicule(v);
        accessoireRepository.save(a);

        List<GarageDTO> list = garageService.searchByAccessoryAvailability("Pareprise");
        assertThat(list).extracting(GarageDTO::name).contains("G-Acc");

        assertThatThrownBy(() -> garageService.searchByAccessoryAvailability("INEXISTANT"))
                .isInstanceOf(NotFoundException.class);
    }
}
