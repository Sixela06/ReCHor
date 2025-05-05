package ch.epfl.rechor;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public interface Json {

    record JArray(List<Json> elements) implements Json{
        @Override
        public String toString(){
            return elements.stream()
                    .map(Json::toString)
                    .collect(Collectors.joining(",","[","]"));
        }
    }

    record JObject(Map<Json,String> map) implements Json{
        @Override
        public String toString(){
            return map.keySet().stream()
                    .map(key -> key.toString()+":"+map.get(key))
                    .collect(Collectors.joining(",","{","}"));
        }
    }

    record JString(String string) implements Json{
        @Override
        public String toString(){
            return "\""+string+ "\"";
        }
    }

    record JNumber(double value) implements Json{
        @Override
        public String toString(){
            return Double.toString(value);
        }
    }
}
