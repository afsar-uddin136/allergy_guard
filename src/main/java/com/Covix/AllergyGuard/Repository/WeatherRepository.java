package com.Covix.AllergyGuard.Repository;

import com.Covix.AllergyGuard.Entity.Weather;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface WeatherRepository extends JpaRepository<Weather, Integer> {
    // সবশেষে যে আবহাওয়া এন্ট্রি দেওয়া হয়েছে সেটি খুঁজে বের করার জন্য
    Optional<Weather> findFirstByOrderByRecordDateDesc();
}