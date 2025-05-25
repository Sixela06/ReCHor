package ch.epfl.rechor.gui;


import ch.epfl.rechor.journey.Vehicle;
import javafx.scene.image.Image;

import java.util.EnumMap;
import java.util.Map;

public abstract class VehicleIcons {

    private static final Map<Vehicle, Image> vehicleToIcon = new EnumMap<>(Vehicle.class);

    /**
     * Returns the icon for a given vehicle
     * Each icon is loaded into a cache on the first call
     * @param vehicle the vehicle
     * @return the icon corresponding to the vehicle
     */
    public static Image iconFor(Vehicle vehicle) {
        return vehicleToIcon.computeIfAbsent(vehicle, k -> new Image(vehicle.name() + ".png"));
    };
}
