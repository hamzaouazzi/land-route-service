package com.coolpeople.landrouteservice.exception;

public class NoRouteFoundException extends RuntimeException {
    public NoRouteFoundException(String origin, String destination) {
        super(String.format("No land route found from %s to %s", origin, destination));
    }
}
