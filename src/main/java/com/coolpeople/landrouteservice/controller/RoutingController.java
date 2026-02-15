package com.coolpeople.landrouteservice.controller;


import com.coolpeople.landrouteservice.model.RouteResponse;
import com.coolpeople.landrouteservice.service.RouteService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/routing")
@RequiredArgsConstructor
@Slf4j
public class RoutingController {

    private final RouteService routeService;

    @GetMapping("/{origin}/{destination}")
    public ResponseEntity<RouteResponse> getRoute(
            @PathVariable String origin,
            @PathVariable String destination) {

        log.info("Received routing request: {} -> {}", origin, destination);

        List<String> route = routeService.findRoute(
                origin.toUpperCase(),
                destination.toUpperCase()
        );

        return ResponseEntity.ok(new RouteResponse(route));
    }
}
