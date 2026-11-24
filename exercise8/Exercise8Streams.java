import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public class Exercise8Streams {

    static Stream<String> allWords(Stream<String> lines) {
        return lines
                .flatMap(line -> Arrays.stream(line.toLowerCase().split("[^a-zA-Z0-9]+")))
                .filter(w -> !w.isEmpty());
    }

    static Stream<String> nonStopWords(Stream<String> words, String stopWordsText) {
        Set<String> stopWords = Stream.concat(
                        Arrays.stream(stopWordsText.split(",")),
                        IntStream.rangeClosed('a', 'z').mapToObj(c -> String.valueOf((char) c)))
                .collect(Collectors.toSet());
        return words.filter(w -> !stopWords.contains(w));
    }

    static Stream<List<Map.Entry<String, Integer>>> countAndSort(Stream<String> nonStopWords) {
        Iterator<String> words = nonStopWords.iterator();
        Map<String, Integer> freqs = new LinkedHashMap<>();

        return Stream.iterate(true, more -> more, more -> words.hasNext())
                .map(more -> {
                    for (int i = 0; i < 5000 && words.hasNext(); i++) {
                        freqs.merge(words.next(), 1, Integer::sum);
                    }
                    return freqs.entrySet().stream()
                            .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                            .collect(Collectors.toList());
                });
    }

    public static void main(String[] args) throws IOException {
        Stream<String> lines = Files.lines(Path.of(args[0]));
        String stopWordsText = Files.readString(Path.of("../stop_words.txt"));

        countAndSort(nonStopWords(allWords(lines), stopWordsText)).forEach(wordFreqs -> {
            System.out.println("-----------------------------");
            wordFreqs.stream()
                    .limit(25)
                    .forEach(e -> System.out.println(e.getKey() + " - " + e.getValue()));
        });
    }
}
