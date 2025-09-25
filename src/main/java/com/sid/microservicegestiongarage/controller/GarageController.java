package com.sid.microservicegestiongarage.controller;

import com.sid.microservicegestiongarage.dto.GarageDTO;
import com.sid.microservicegestiongarage.enums.VehiculeType;
import com.sid.microservicegestiongarage.service.GarageService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/garages")
public class GarageController {
    private final GarageService garageService;

    public GarageController(GarageService garageService) {
        this.garageService = garageService;
    }


    @PostMapping
    public GarageDTO createGarage(@RequestBody GarageDTO dto) {
        return garageService.createGarage(dto);
    }

    @PutMapping("/{id}")
    public GarageDTO updateGarage(@PathVariable Long id,@RequestBody GarageDTO dto) {
        return garageService.updateGarage(id, dto);
    }

    @DeleteMapping("/{id}")
    public void deleteGarage(@PathVariable Long id) {
        garageService.deleteGarage(id);
    }

    @GetMapping("/{id}")
    public GarageDTO getGarageById(@PathVariable Long id) {
        return garageService.getGarageById(id);
    }

    @GetMapping
    public Page<GarageDTO> getAllGarages(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDirection) {

        Sort sort = sortDirection.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        return garageService.getAllGarages(pageable);
    }

    @GetMapping("/search/accessoire")
    public List<GarageDTO> searchByAccessory(@RequestParam String name) {
        return garageService.searchByAccessoryAvailability(name);
    }

    @GetMapping("/search/supported")
    public Page<GarageDTO> searchBySupportedType(@RequestParam("type") VehiculeType type,
                                                 @RequestParam(defaultValue = "0") int page,
                                                 @RequestParam(defaultValue = "10") int size,
                                                 @RequestParam(defaultValue = "name") String sortBy,
                                                 @RequestParam(defaultValue = "asc") String direction) {
        Sort.Direction dir = Sort.Direction.fromString(direction);
        Pageable pageable = PageRequest.of(page, size, Sort.by(dir, sortBy));
        return garageService.searchBySupportedType(type, pageable);
    }
}