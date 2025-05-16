package ch.epfl.rechor.journey;

import ch.epfl.rechor.Json;

import java.util.*;
/*
This class has only one methode and converts a journey into a Json representation.
 */
public  abstract class  JourneyGeoJsonConverter {
    /**
     * This methode receives a journey and returns its Json representation.
     * @param journey represents the journey we are interests in converting
     * @return returns a JObject which is the general Json representation of multiple types of element put together.
     */
    public static Json.JObject toGeoJson(Journey journey){
        Map<Json, String > map = new HashMap<>();
        map.put( new Json.JString("LineString"), "\"type\"");
        Set<Json> list = new HashSet<>();
        for (Journey.Leg leg : journey.legs()) {
            Json subList = new Json.JArray(List.of( new Json.JNumber(leg.depStop().longitude()),new Json.JNumber(leg.arrStop().latitude())));
            list.add(subList);
        }
        map.put(new Json.JArray(list.stream().toList()), "\"coordinates\"");
        return new Json.JObject(map);
    }
}