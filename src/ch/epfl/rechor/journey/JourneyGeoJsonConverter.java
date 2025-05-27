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
     * @return returns a JObject which is the general Json representation of
       multiple types of element put together.
     */
    public static Json.JObject toGeoJson(Journey journey){
        //Crrate map that used after with JObject methode.
        Map<Json, String > map = new HashMap<>();
        map.put( new Json.JString("LineString"), "\"type\"");

        //creat list and append it with the Json format for each depature Coordinate and arrival Coordinate
        List<Json> list = new ArrayList<>();
        for (Journey.Leg leg : journey.legs()) {
            Json depCoords = new Json.JArray(List.of( new Json.JNumber(leg.depStop().longitude()),
                    new Json.JNumber(leg.depStop().latitude())));

            Json arrCoords = new Json.JArray(List.of( new Json.JNumber(leg.arrStop().longitude()),
                    new Json.JNumber(leg.arrStop().latitude())));

            if (!list.contains(depCoords)) {
                list.add(depCoords);
            }
            if (!list.contains(arrCoords)) {
                list.add(arrCoords);
            }
        }
        //add list to make and return
        map.put(new Json.JArray(list), "\"coordinates\"");
        return new Json.JObject(map);
    }
}