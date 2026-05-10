package com.Covix.AllergyGuard.Repository;

import com.Covix.AllergyGuard.Entity.Weather;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface WeatherRepository extends JpaRepository<Weather, Integer> {
    Weather findByLocationName(String locationName);
    Optional<Weather> findFirstByOrderByRecordDateDesc();

    Weather findByPersonIdAndLocationName(int personId, String locationName);
}