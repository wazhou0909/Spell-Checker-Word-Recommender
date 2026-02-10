import java.io.FileInputStream;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Scanner;
import java.io.IOException;

public class WordRecommender {
    private ArrayList<String> dictionary;
    public WordRecommender(String dictionaryFile) throws IOException {
        dictionary = new ArrayList<>();
        FileInputStream input = new FileInputStream(dictionaryFile);
        Scanner scnr = new Scanner(input);
        while(scnr.hasNextLine()){
            dictionary.add(scnr.nextLine());
        }
        scnr.close();
    }

    public double getSimilarity(String word1, String word2) {
        int leftCount = 0;
        int len = Math.min(word1.length(), word2.length());
        for (int i = 0; i < len; i++) {
            if (word1.charAt(i) == word2.charAt(i)) {
                leftCount++;
            }
        }
        int rightCount = 0;
        for (int j = 0; j < len; j++) {
            char b1 = word1.charAt(word1.length() - 1 - j);
            char b2 = word2.charAt(word2.length() - 1 - j);
            if (b1 == b2) {
                rightCount++;
            }
        }
        return (leftCount + rightCount) / 2.0;
    }

    public ArrayList<String> getWordSuggestions(String word, int tolerance, double commonPercent, int topN) {
        ArrayList<String> dictionaryFit = new ArrayList<>();
        for (int i = 0; i < dictionary.size(); i++) {
            String wordIn = dictionary.get(i);
            if (!(wordIn.length() < (word.length() - tolerance) || wordIn.length() > (word.length() + tolerance))) {
                dictionaryFit.add(wordIn);
            }
        }
        HashSet<Character> aSet = new HashSet<>();
        for (int i = 0; i < word.length(); i++) {
            aSet.add(word.charAt(i));
        }

        ArrayList<String> dictionaryFitPercentage = new ArrayList<>();
        ArrayList<Double> similarityFitPercentage = new ArrayList<>();
        for (int j = 0; j < dictionaryFit.size(); j++) {
            HashSet<Character> bSet = new HashSet<>();
            String wordFit = dictionaryFit.get(j);
            for (int k = 0; k < wordFit.length(); k++) {
                bSet.add(wordFit.charAt(k));
            }
            HashSet<Character> intersectionSet = intersection(aSet, bSet);
            HashSet<Character> union = union(aSet, bSet);
            double score = (double) intersectionSet.size() / union.size();
            if (score >= commonPercent) {
                dictionaryFitPercentage.add(wordFit);
                double scores = getSimilarity(word,wordFit);
                similarityFitPercentage.add(scores);
            }
        }

        ArrayList<String> result = new ArrayList<>();
        int limit = Math.min(topN, dictionaryFitPercentage.size());
        for(int x = 0; x < limit;x++){
            int indexTop = 0;
            for (int q = 1; q < similarityFitPercentage.size();q++){
                if(similarityFitPercentage.get(q) > similarityFitPercentage.get(indexTop)){
                    indexTop = q;
                }
            }
            result.add(dictionaryFitPercentage.get(indexTop));
            dictionaryFitPercentage.remove(indexTop);
            similarityFitPercentage.remove(indexTop);
        }
        return result;
    }

    public static HashSet<Character> intersection(HashSet<Character> A, HashSet<Character> B) {
        HashSet<Character> intersection = new HashSet<>();
        for (char i : A) {
            if (B.contains(i)) {
                intersection.add(i);
            }
        }
        return intersection;
    }

    public static HashSet<Character> union(HashSet<Character> A, HashSet<Character> B) {
        HashSet<Character> union = new HashSet<>();
        for (char i : A) {
            union.add(i);
        }
        for (char i : B) {
            union.add(i);
        }
        return union;
    }
}


