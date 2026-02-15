package com.coolpeople.landrouteservice.config;

import com.coolpeople.landrouteservice.model.Country;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.net.URL;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Configuration
@Slf4j
public class CountryDataLoader {

    @Value("${countries.data.url:https://raw.githubusercontent.com/mledoze/countries/master/countries.json}")
    private String countriesDataUrl;

    @Bean
    public Map<String, Country> countryMap() {
        try {
            log.info("Loading country data from: {}", countriesDataUrl);
            ObjectMapper mapper = new ObjectMapper();
            List<Country> countries = mapper.readValue(
                    new URL(countriesDataUrl),
                    new TypeReference<List<Country>>() {}
            );

            Map<String, Country> countryMap = new HashMap<>();
            for (Country country : countries) {
                countryMap.put(country.getCca3(), country);
            }

            log.info("Successfully loaded {} countries", countryMap.size());
            return countryMap;
        } catch (Exception e) {
            log.error("Failed to load country data", e);
            throw new RuntimeException("Failed to load country data", e);
        }
    }
}
