package ch.epfl.rechor.gui;


import ch.epfl.rechor.journey.Vehicle;
import javafx.scene.image.Image;

import java.util.EnumMap;
import java.util.Map;

public abstract class VehicleIcons {

    private static Map<Vehicle, Image> vehicleToIcon = new EnumMap<>(Vehicle.class);
    public static Image iconFor(Vehicle vehicle) {
        return vehicleToIcon.computeIfAbsent(vehicle, k -> new Image(vehicle.name() + ".png"));
    };
}
