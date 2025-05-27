package ch.epfl.rechor;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/*
This interface implements three records. This interface defines a type
 of way to represents other types such as number, array ans strings.
 */
/*
 */
public interface Json {
    /**
     *     This record defines an array list of Json type elements with a methode
     *      to show a specific string representation.
     * @param elements represents a list of elements of JSon type we want to format into String.
     */

    record JArray(List<Json> elements) implements Json{
        @Override
        public String toString(){
            return elements.stream()
                    .map(Json::toString)
                    .collect(Collectors.joining(",","[","]"));
        }
    }

    /**
     * This record defines an object map of Json and String type elements
     * with a methode to show a specific string representation.
     * @param map is the map in which the JSon and String elements are stored.
     */
    record JObject(Map<Json,String> map) implements Json{
        @Override
        public String toString(){
            return map.keySet().stream()
                    .map(key -> map.get(key) +":"+key.toString())
                    .collect(Collectors.joining(",","{","}"));
        }
    }

    /**
     * This record defines a string of Json type with a methode to show a specific string
     * representation.
     * @param string represent the string we want to convert into a Json format
     */
    record JString(String string) implements Json{
        @Override
        public String toString(){
            return "\""+string+ "\"";
        }
    }

    /**
     * This record defines a number  of Json type with a methode to show a specific
     * string representation.
     * @param value represents the double value we want to convert into Json format.
     */


    record JNumber(double value) implements Json{
        @Override
        public String toString(){
            return Double.toString(value);
        }
    }
}
