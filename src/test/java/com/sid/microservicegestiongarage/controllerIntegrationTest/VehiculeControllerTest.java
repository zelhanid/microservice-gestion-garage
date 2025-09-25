package com.sid.microservicegestiongarage.controllerIntegrationTest;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.sid.microservicegestiongarage.dto.GarageDTO;
import com.sid.microservicegestiongarage.dto.VehiculeDTO;
import com.sid.microservicegestiongarage.entity.OpeningTime;
import com.sid.microservicegestiongarage.enums.CarburantType;
import com.sid.microservicegestiongarage.enums.VehiculeType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class VehiculeControllerTest {

    @Autowired
    MockMvc mvc;
    @Autowired
    ObjectMapper objectMapper;

    @Test
    void create_list_update_delete_vehicule() throws Exception {

        GarageDTO garageDTO = new GarageDTO(
                null,
                "GarageSidiMaarouf",
                "Casa",
                "Casa Sidi Maarouf",
                "212600000000",
                "zakaria.elhanid@gmail.com",
                List.of(new OpeningTime(DayOfWeek.MONDAY, LocalTime.of(9, 0), LocalTime.of(18, 0))),
                Set.of()
        );

        var gResponse = mvc.perform(post("/api/garages")
                        .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(garageDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andReturn().getResponse().getContentAsString();

        GarageDTO savedGarage = objectMapper.readValue(gResponse, GarageDTO.class);
        Long garageId = savedGarage.id();
        assertThat(garageId).isNotNull();

        /*--------------------------------------------------------------------------------------------------------------------- */

        VehiculeDTO vehicule = new VehiculeDTO(
                null,
                "Renault",
                "Clio",
                2023,
                CarburantType.HYBRIDE,
                VehiculeType.COUPE,
                1L
        );

        var vCreateJson = mvc.perform(post("/api/vehicules/garages/{garageId}", garageId)
                        .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(vehicule)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.brand").value("Renault"))
                .andExpect(jsonPath("$.model").value("Clio"))
                .andReturn().getResponse().getContentAsString();

        VehiculeDTO savedVehicule = objectMapper.readValue(vCreateJson, VehiculeDTO.class);

        Long vehiculeId = savedVehicule.id();
        assertThat(vehiculeId).isNotNull();

        /*--------------------------------------------------------------------------------------------------------------------- */

        mvc.perform(get("/api/vehicules/garages/{garageId}", garageId)
                        .param("page", "0").param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(vehiculeId));


        /*--------------------------------------------------------------------------------------------------------------------- */


        mvc.perform(get("/api/vehicules/model/{model}", "Clio")
                        .param("page", "0").param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].model").value("Clio"));

        VehiculeDTO vehiculeUpdated = new VehiculeDTO(
                null,
                "Renault",
                "Megane",
                2023,
                CarburantType.HYBRIDE,
                VehiculeType.COUPE,
                1L
        );


        /*--------------------------------------------------------------------------------------------------------------------- */


        mvc.perform(put("/api/vehicules/{id}", vehiculeId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(vehiculeUpdated)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.model").value("Megane"))
                .andExpect(jsonPath("$.typeCarburant").value("HYBRIDE"));

        /*--------------------------------------------------------------------------------------------------------------------- */



        mvc.perform(delete("/api/vehicules/{id}", vehiculeId))
                .andExpect(status().isOk());
    }
}
