package ch.epfl.rechor;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * StopIndex is an index of stop names in which it is possible to search for a given name.
 */
public final class StopIndex {
    private static final String ALPHABET_CAPS = "[A-Z]";
    private final List<String> stopNames;
    private final Map<String, String> altNames;
    private static final int START_SEQUENCE_MULTIPLIER = 4;
    private static final int END_SEQUENCE_MULTIPLIER = 2;
    private static final String CHARS_WITH_ALTERNATIVES = "[caeiou]";
    private static final Map<Character, String> CHARS_ALTERNATIVE = Map.of('c', "[cç]",
                                                        'a', "[aáàâä]",
                                                        'e', "[eéèêë]",
                                                        'i', "[iíìîï]",
                                                        'o', "[oóòôö]",
                                                        'u', "[uúùûü]");

    public StopIndex(List<String> stopNames, Map<String, String> altNames ) {
        this.stopNames = List.copyOf(stopNames);
        this.altNames = Map.copyOf(altNames);

    }

    /**
     * Looks for any possible stop name that could match the request
     * @param request the search query
     * @param maxOutput the maximum amount of matches it will output
     * @return a list of size maxOutput at most containing the stop names that match request the
     * most.
     */
    public List<String> stopsMatching(String request, int maxOutput){
        //split the request in a list
        String[] subRequests = request.trim().split(" ");
        //for each subrequest create a pattern
        //first check if there are any caps and then make a pattern
        boolean isEmptyRequest = request.isEmpty();
        List<Pattern> patterns = new ArrayList<>();
        for (String sr : subRequests) {
            int flag = (Pattern.compile(ALPHABET_CAPS).matcher(sr).find() ? 0 :
                                                (Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE) );

            StringBuilder patternString = new StringBuilder();
            Arrays.stream(Pattern.compile(CHARS_WITH_ALTERNATIVES).splitWithDelimiters(sr, sr.length()))
                    .filter(s -> !s.isEmpty())
                    .forEach(s -> patternString.append(
                            s.length() == 1 && CHARS_ALTERNATIVE.containsKey(s.charAt(0)) ?
                                    CHARS_ALTERNATIVE.get(s.charAt(0)) :
                                    Pattern.quote(s) ));

            patterns.add(Pattern.compile(patternString.toString(), flag));
        }

        Set<String> allNames = new LinkedHashSet<>(stopNames);
        allNames.addAll(altNames.keySet());
        //check all the strings in stopNames and assign a score to each and sort.
        return allNames.stream()
                .sorted( (s1,s2) -> Integer.compare(evaluateScore(s2, patterns),
                                                    evaluateScore(s1, patterns) ))
                .distinct()
                .filter(e -> isEmptyRequest || evaluateScore(e, patterns) != 0 )
                .limit(maxOutput)
                .map(s -> altNames.getOrDefault(s, s))
                .collect(Collectors.toList());

    }


    /**
     * calculates the score of a string with the given sub requests
     * the string must contain all the sub requests to have a score > 0
     * First the string is given a score based on the percentage each subrequest covers of it
     * Then we apply a 4 times multiplier if the sub request is at the start of the string and a 2
     * time multiplier if
     * it is at the end
     * @param name the string that will be evaluated
     * @param subRequests all the patters that have to be included in the string
     * @return an int score
     */
    private int evaluateScore(String name, List<Pattern> subRequests){

        List<Integer> scores = subRequests.stream().map(sr -> {
            Matcher matcher = sr.matcher(name);
            if (matcher.find()) {
                int startIndex = matcher.start();
                int endIndex = matcher.end();
                int length = endIndex-startIndex;
                int baseScore = length*100/name.length();
                boolean isStartOfWord = ( startIndex == 0 || !Character.isLetter(name.charAt(startIndex-1)) );
                boolean isEndOfWord = ( endIndex == name.length() || !Character.isLetter(name.charAt(endIndex)) );
                int multiplier = ( (isStartOfWord) ? START_SEQUENCE_MULTIPLIER : 1 )
                                * ( (isEndOfWord) ? END_SEQUENCE_MULTIPLIER : 1 );

                return baseScore*multiplier;
            }
            return 0;

        }).toList();

        return scores.contains(0) ? 0 : scores.stream().mapToInt(i -> i).sum();

    }
}
