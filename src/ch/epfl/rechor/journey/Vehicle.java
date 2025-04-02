package ch.epfl.rechor.journey;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents the different vehicles in the transport network
 */
public enum Vehicle {
    TRAM,
    METRO,
    TRAIN,
    BUS,
    FERRY,
    AERIAL_LIFT,
    FUNICULAR;
    public static final List<Vehicle> ALL = List.of(Vehicle.values());
}
