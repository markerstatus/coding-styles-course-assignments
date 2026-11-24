import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;

public class Exercise8Iterators {

    static class WordIterator implements Iterator<String> {
        Scanner scanner;

        // constructor
        WordIterator(Scanner input) {
            scanner = input.useDelimiter("[^a-zA-Z0-9]+");
        }

        // py for loop uses checks next for each iteration. thats why we do this
        public boolean hasNext() {
            return scanner.hasNext();
        }

        public String next() {
            return scanner.next().toLowerCase();
        }
    }

    static class NonStopWordsIterator implements Iterator<String> {
        Iterator<String> words;
        Set<String> stopWords;
        String nextWord;

        // constructor
        NonStopWordsIterator(Iterator<String> input, String stopWordsText) {
            words = input;
            stopWords = new HashSet<>(List.of(stopWordsText.split(",")));
            for (char c = 'a'; c <= 'z'; c++) {
                stopWords.add(String.valueOf(c));
            }
        }

        public boolean hasNext() {
            while (nextWord == null && words.hasNext()) {
                String w = words.next();
                if (!stopWords.contains(w)) {
                    nextWord = w;
                }
            }
            return nextWord != null;
        }

        public String next() {
            hasNext();
            String w = nextWord;
            nextWord = null;
            return w;
        }
    }

    static class CountAndSortIterator implements Iterator<List<Map.Entry<String, Integer>>> {
        Iterator<String> words;
        Map<String, Integer> freqs = new LinkedHashMap<>();
        boolean finished = false;

        // constructor
        CountAndSortIterator(Iterator<String> input) {
            words = input;
        }

        public boolean hasNext() {
            return !finished;
        }

        public List<Map.Entry<String, Integer>> next() {
            for (int i = 0; i < 5000 && words.hasNext(); i++) {
                freqs.merge(words.next(), 1, Integer::sum);
            }
            finished = !words.hasNext();
            List<Map.Entry<String, Integer>> sorted = new ArrayList<>(freqs.entrySet());
            sorted.sort((a, b) -> b.getValue() - a.getValue());
            return sorted;
        }
    }

    public static void main(String[] args) throws IOException {
        Scanner book = new Scanner(Path.of(args[0]));
        String stopWordsText = Files.readString(Path.of("../stop_words.txt"));

        Iterator<List<Map.Entry<String, Integer>>> itr =
                new CountAndSortIterator(new NonStopWordsIterator(new WordIterator(book), stopWordsText));

        while (itr.hasNext()) {
            System.out.println("-----------------------------");
            for (Map.Entry<String, Integer> e : itr.next().subList(0, 25)) {
                System.out.println(e.getKey() + " - " + e.getValue());
            }
        }
    }
}
