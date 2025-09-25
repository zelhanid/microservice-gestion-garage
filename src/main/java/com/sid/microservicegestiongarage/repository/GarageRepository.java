package com.sid.microservicegestiongarage.repository;

import com.sid.microservicegestiongarage.entity.Garage;
import com.sid.microservicegestiongarage.enums.VehiculeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;


@Repository
public interface GarageRepository extends JpaRepository<Garage, Long> {
    @Query("""
              select distinct g
              from Garage g join g.supportedTypes t
              where t = :type
            """)
    Page<Garage> searchBySupportedType(@Param("type") VehiculeType type, Pageable pageable);
}
