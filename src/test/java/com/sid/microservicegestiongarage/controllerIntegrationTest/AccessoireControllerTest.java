package com.sid.microservicegestiongarage.controllerIntegrationTest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sid.microservicegestiongarage.dto.AccessoireDTO;
import com.sid.microservicegestiongarage.entity.Garage;
import com.sid.microservicegestiongarage.entity.Vehicule;
import com.sid.microservicegestiongarage.enums.AccessoireType;
import com.sid.microservicegestiongarage.enums.CarburantType;
import com.sid.microservicegestiongarage.enums.VehiculeType;
import com.sid.microservicegestiongarage.repository.GarageRepository;
import com.sid.microservicegestiongarage.repository.VehiculeRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AccessoireControllerTest {

    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper om;

    @Autowired private GarageRepository garageRepository;
    @Autowired private VehiculeRepository vehiculeRepository;

    private Garage newGarage(String name) {
        Garage g = new Garage();
        g.setName(name);
        g.setVille("Casa");
        g.setAddress("Adr");
        g.setTelephone("+212600000000");
        g.setEmail(name.toLowerCase() + "@r.ma");
        g = garageRepository.save(g);

        assertThat(g.getId()).isNotNull();
        return g;
    }

    private Vehicule newVehicule(Garage g, String model) {
        Vehicule v = new Vehicule();
        v.setBrand("Renault");
        v.setModel(model);
        v.setAnneeFabrication(2022);
        v.setTypeCarburant(CarburantType.ESSENCE);
        v.setTypeVehicule(VehiculeType.CITADINE);
        v.setGarage(g);
        v = vehiculeRepository.save(v);

        assertThat(v.getId()).isNotNull();
        return v;
    }

    @Test
    void create_update_list_delete_accessoire() throws Exception {
        Garage g = newGarage("G-Acc-IT");
        Vehicule v = newVehicule(g, "Clio");

        AccessoireDTO createDto = new AccessoireDTO(
                null, "Pareprise", "Pareprise",
                BigDecimal.valueOf(900),
                AccessoireType.EXTERIEUR,
                v.getId()
        );

        /*--------------------------------------------------------------------------------------------------------------------- */

        String createdJson = mvc.perform(post("/api/accessoires")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(createDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("Pareprise"))
                .andExpect(jsonPath("$.vehiculeId").value(v.getId()))
                .andReturn().getResponse().getContentAsString();

        AccessoireDTO created = om.readValue(createdJson, AccessoireDTO.class);
        Long accId = created.id();
        assertThat(accId).isNotNull();

        /*--------------------------------------------------------------------------------------------------------------------- */

        var updateDto = new AccessoireDTO(
                accId, "Pareprise", "Pareprise v2",
                BigDecimal.valueOf(950),
                AccessoireType.INTERIEUR,
                v.getId()
        );

        mvc.perform(put("/api/accessoires/{id}", accId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(updateDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description").value("Pareprise v2"))
                .andExpect(jsonPath("$.price").value(950))
                .andExpect(jsonPath("$.accessoireType").value("INTERIEUR"));

        /*--------------------------------------------------------------------------------------------------------------------- */

        mvc.perform(get("/api/accessoires/by-vehicule/{vehiculeId}", v.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(accId));

        /*--------------------------------------------------------------------------------------------------------------------- */

        mvc.perform(delete("/api/accessoires/{id}", accId))
                .andExpect(status().isOk());

        /*--------------------------------------------------------------------------------------------------------------------- */

        mvc.perform(get("/api/accessoires/by-vehicule/{vehiculeId}", v.getId()))
                .andExpect(status().isNotFound());
    }

    @Test
    void listByVehicle() throws Exception {
        Garage g = newGarage("G-Empty");
        Vehicule v = newVehicule(g, "Austral");

        mvc.perform(get("/api/accessoires/by-vehicule/{vehiculeId}", v.getId()))
                .andExpect(status().isNotFound());
    }
}
