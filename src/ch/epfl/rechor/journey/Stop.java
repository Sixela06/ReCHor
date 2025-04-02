package ch.epfl.rechor.journey;

import ch.epfl.rechor.Preconditions;

import java.util.Objects;

/**
 * A Stop is a place where a vehicle can stop
 * It can either be a station or a platform
 * @param name the name of the Stop
 * @param platformName the name of the platform. {@code null} if the Stop is a station
 * @param longitude of the position of the stop
 * @param latitude of the position of the stop
 */
public record Stop(String name, String platformName, double longitude, double latitude) {
    public Stop {
        Objects.requireNonNull(name);
        Preconditions.checkArgument(Math.abs(longitude) <= 180 && Math.abs(latitude) <= 90);
    }
}
