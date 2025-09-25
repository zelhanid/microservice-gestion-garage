package com.sid.microservicegestiongarage.repository;

import com.sid.microservicegestiongarage.entity.Accessoire;
import com.sid.microservicegestiongarage.entity.Garage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface AccessoireRepository extends JpaRepository<Accessoire, Long> {
    @Query("select a from Accessoire a where a.vehicule.id = :vehiculeId")
    List<Accessoire> findByVehiculeId(@Param("vehiculeId") Long vehiculeId);

    @Query("""
       select distinct g from Garage g 
       join g.vehicules v join v.accessoires a 
       where lower(a.name) = lower(:name)
    """)
    List<Garage> findGaragesHavingAccessory(@Param("name") String name);
}
