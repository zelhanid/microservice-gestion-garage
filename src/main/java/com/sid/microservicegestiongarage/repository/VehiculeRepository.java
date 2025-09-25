package com.sid.microservicegestiongarage.repository;

import com.sid.microservicegestiongarage.entity.Vehicule;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface VehiculeRepository extends JpaRepository<Vehicule, Long> {
    Page<Vehicule> findByGarageId(Long garageId, Pageable pageable);
    Page<Vehicule> findByModelIgnoreCase(String model, Pageable pageable);
    long countByGarageId(Long garageId);
}
