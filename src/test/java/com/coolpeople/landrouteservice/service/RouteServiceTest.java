package com.coolpeople.landrouteservice.service;

import com.coolpeople.landrouteservice.exception.NoRouteFoundException;
import com.coolpeople.landrouteservice.model.Country;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class RouteServiceTest {

    private RouteService routeService;
    private Map<String, Country> countryMap;

    @BeforeEach
    void setUp() {
        countryMap = createTestCountryMap();
        routeService = new RouteService(countryMap);
    }

    @Test
    void testDirectRoute() {
        List<String> route = routeService.findRoute("CZE", "AUT");
        assertEquals(Arrays.asList("CZE", "AUT"), route);
    }

    @Test
    void testMultiHopRoute() {
        List<String> route = routeService.findRoute("CZE", "ITA");
        assertEquals(Arrays.asList("CZE", "AUT", "ITA"), route);
    }

    @Test
    void testSameOriginDestination() {
        List<String> route = routeService.findRoute("CZE", "CZE");
        assertEquals(Collections.singletonList("CZE"), route);
    }

    @Test
    void testNoRoute() {
        // JPN est une île sans frontières terrestres
        assertThrows(NoRouteFoundException.class, () -> {
            routeService.findRoute("CZE", "JPN");
        });
    }

    @Test
    void testInvalidCountryCode() {
        assertThrows(IllegalArgumentException.class, () -> {
            routeService.findRoute("XXX", "CZE");
        });
    }

    private Map<String, Country> createTestCountryMap() {
        Map<String, Country> map = new HashMap<>();

        // Réseau de pays connectés
        Country cze = createCountry("CZE", Arrays.asList("AUT"));
        Country aut = createCountry("AUT", Arrays.asList("CZE", "ITA"));
        Country ita = createCountry("ITA", Arrays.asList("AUT"));

        // Pays isolé (île)
        Country jpn = createCountry("JPN", Collections.emptyList());

        map.put("CZE", cze);
        map.put("AUT", aut);
        map.put("ITA", ita);
        map.put("JPN", jpn);

        return map;
    }

    private Country createCountry(String code, List<String> borders) {
        Country country = new Country();
        country.setCca3(code);
        country.setBorders(borders);
        return country;
    }
}
