package com.sid.microservicegestiongarage.controllerIntegrationTest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sid.microservicegestiongarage.dto.GarageDTO;
import com.sid.microservicegestiongarage.entity.OpeningTime;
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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class GarageControllerTest {

    @Autowired
    MockMvc mvc;
    @Autowired
    ObjectMapper objectMapper;

    @Test
    void create_list_get_update_delete_garage() throws Exception {
        GarageDTO dto = new GarageDTO(
                null,
                "GarageSidiMaarouf",
                "Casa",
                "Casa Sidi Maarouf",
                "212600000000",
                "zakaria.elhanid@gmail.com",
                List.of(new OpeningTime(DayOfWeek.MONDAY, LocalTime.of(9, 0), LocalTime.of(18, 0))),
                Set.of()
        );

        /*--------------------------------------------------------------------------------------------------------------------- */


        var createdJson = mvc.perform(post("/api/garages")
                        .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("GarageSidiMaarouf"))
                .andReturn().getResponse().getContentAsString();

        GarageDTO saved = objectMapper.readValue(createdJson, GarageDTO.class);

        /*--------------------------------------------------------------------------------------------------------------------- */

        mvc.perform(get("/api/garages?size=5&sortBy=name&direction=asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").exists());


        /*--------------------------------------------------------------------------------------------------------------------- */


        mvc.perform(get("/api/garages/{id}", saved.id()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("zakaria.elhanid@gmail.com"));

        GarageDTO updated = new GarageDTO(saved.id(), "Renault Test 2", saved.address(), saved.telephone(),
                saved.email(), saved.ville(), saved.horaires_ouverture(), saved.supportedTypes());

        /*--------------------------------------------------------------------------------------------------------------------- */

        mvc.perform(put("/api/garages/{id}", saved.id())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updated)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Renault Test 2"));


        /*--------------------------------------------------------------------------------------------------------------------- */

        mvc.perform(delete("/api/garages/{id}", saved.id()))
                .andExpect(status().isOk());
    }
}
