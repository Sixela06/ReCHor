package ch.epfl.rechor.journey;

import ch.epfl.rechor.Json;

import java.util.*;

public class JourneyGeoJsonConverter {

    public Json.JObject toGeoJson(Journey journey){
        Map<Json, String > map = new HashMap<>();
        map.put( new Json.JString("LineString"), "type");
        Set<Json> list = new HashSet<>();
        for (Journey.Leg leg : journey.legs()) {
            Json subList = new Json.JArray(List.of( new Json.JNumber(leg.depStop().longitude()),new Json.JNumber(leg.arrStop().latitude())));
            list.add(subList);
        }
        map.put(new Json.JArray(list.stream().toList()), "coordinates");
        return new Json.JObject(map);
    }
}