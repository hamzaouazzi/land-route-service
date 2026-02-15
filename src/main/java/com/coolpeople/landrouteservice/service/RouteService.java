package com.coolpeople.landrouteservice.service;

import com.coolpeople.landrouteservice.exception.NoRouteFoundException;
import com.coolpeople.landrouteservice.model.Country;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class RouteService {

    private final Map<String, Country> countryMap;

    @Cacheable(value = "routes", key = "#origin + '-' + #destination")
    public List<String> findRoute(String origin, String destination) {
        log.info("Finding route from {} to {}", origin, destination);

        // Validate input
        validateCountryCode(origin);
        validateCountryCode(destination);

        // If origin equals destination
        if (origin.equals(destination)) {
            return Collections.singletonList(origin);
        }

        // BFS to find shortest path
        Queue<String> queue = new LinkedList<>();
        Map<String, String> parentMap = new HashMap<>();
        Set<String> visited = new HashSet<>();

        queue.offer(origin);
        visited.add(origin);
        parentMap.put(origin, null);

        while (!queue.isEmpty()) {
            String current = queue.poll();
            Country currentCountry = countryMap.get(current);

            // ✅ AJOUT : Vérifier que le pays existe
            if (currentCountry == null) {
                log.warn("Country {} not found in map during BFS", current);
                continue;
            }

            // Get neighbors (bordering countries)
            List<String> borders = currentCountry.getBorders();
            if (borders == null || borders.isEmpty()) {
                continue;
            }

            for (String neighbor : borders) {
                // ✅ AJOUT : Vérifier que le voisin existe dans la map
                if (!countryMap.containsKey(neighbor)) {
                    log.debug("Border country {} not found in map, skipping", neighbor);
                    continue;
                }

                if (!visited.contains(neighbor)) {
                    visited.add(neighbor);
                    parentMap.put(neighbor, current);
                    queue.offer(neighbor);

                    // Check if we reached destination
                    if (neighbor.equals(destination)) {
                        return reconstructPath(parentMap, origin, destination);
                    }
                }
            }
        }

        // No route found
        throw new NoRouteFoundException(origin, destination);
    }

    private List<String> reconstructPath(Map<String, String> parentMap,
                                         String origin,
                                         String destination) {
        LinkedList<String> path = new LinkedList<>();
        String current = destination;

        while (current != null) {
            path.addFirst(current);
            current = parentMap.get(current);
        }

        log.info("Route found: {}", path);
        return path;
    }

    private void validateCountryCode(String countryCode) {
        if (!countryMap.containsKey(countryCode)) {
            throw new IllegalArgumentException("Invalid country code: " + countryCode);
        }
    }
}
