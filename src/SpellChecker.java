import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Scanner;

public class SpellChecker {
    // Use this field everytime you need to read user input
    private Scanner inputReader; // DO NOT MODIFY

    private ArrayList<String> dictionaryWords = new ArrayList<>(); // create a dictionaryWords list

    public SpellChecker() {
        inputReader = new Scanner(System.in); // DO NOT MODIFY - must be included in this method
    }

    public void start() {
        WordRecommender recommender = loadDictionary(); // input dictionary

        Object[] io = loadInputAndOutput(); // input file to spellcheck
        Scanner fileReader = (Scanner) io[0];
        PrintWriter writer = (PrintWriter) io[1];

        // process each word
        while (fileReader.hasNextLine()) {
            String line = fileReader.nextLine();

            if (line.trim().isEmpty()) {
                writer.println();   // preserve blank lines
                continue;
            }

            Scanner lineScanner = new Scanner(line);
            StringBuilder newLine = new StringBuilder();

            while (lineScanner.hasNext()) {
                String word = lineScanner.next();

                String corrected;
                if (dictionaryWords.contains(word)) {
                    corrected = word;
                } else {
                    corrected = handleMisspelledWord(word, recommender);
                }

                // add space if needed
                if (!newLine.isEmpty()) {
                    newLine.append(" ");
                }
                newLine.append(corrected);
            }

            lineScanner.close();
            writer.println(newLine.toString()); // write the whole line!
        }


        fileReader.close(); // close input file reader
        writer.close(); // close writer or file will be empty
        inputReader.close();  // DO NOT MODIFY - must be the last line of this method!
    }

    // INPUT DICTIONARY
    private WordRecommender loadDictionary(){
        WordRecommender recommender;
        while (true) {
            System.out.printf(Util.DICTIONARY_PROMPT);
            System.out.print(">> ");
            String dicFile = inputReader.nextLine(); // open a dictionary file
            // try if the file can open successfully
            try {
                FileInputStream testFile = new FileInputStream(dicFile);
                testFile.close();
                // success
                recommender = new WordRecommender(dicFile);

                // load dictionary words into list
                dictionaryWords.clear();
                Scanner dicReader = new Scanner(new FileInputStream(dicFile));

                while (dicReader.hasNextLine()) {
                    String w = dicReader.nextLine().trim();
                    if (!w.isEmpty() && !dictionaryWords.contains(w)) {
                        dictionaryWords.add(w);
                    }
                }
                dicReader.close();

                System.out.printf(Util.DICTIONARY_SUCCESS_NOTIFICATION, dicFile);
                return recommender;
            } catch (IOException e) {
                // failed
                System.out.printf(Util.FILE_OPENING_ERROR);
            }
        }
    }

    // INPUT FILE TO SPELLCHECK
    private Object[] loadInputAndOutput(){
        Scanner fileReader;
        PrintWriter writer;
        String outFilename;
        while (true){
            System.out.printf(Util.FILENAME_PROMPT);
            System.out.print(">> ");
            String fileCheck = inputReader.nextLine(); // open a check file
            // try if the file can open successfully
            try {
                FileInputStream testFile = new FileInputStream(fileCheck);
                testFile.close();
                // success
                fileReader = new Scanner(new FileInputStream(fileCheck)); // for reading
                // output file name
                if (fileCheck.endsWith(".txt")) {
                    outFilename = fileCheck.substring(0, fileCheck.length() - 4) + "_chk.txt";
                } else {
                    outFilename = fileCheck + "_chk.txt"; // fallback
                }
                writer = new PrintWriter(new FileOutputStream(outFilename)); // for writing
                System.out.printf(Util.FILE_SUCCESS_NOTIFICATION, fileCheck, outFilename);
                return new Object[]{fileReader, writer};
            } catch (IOException e) {
                // failed
                System.out.printf(Util.FILE_OPENING_ERROR);
            }
        }
    }

    // DECIDING HOW TO FIX MISSPELLED WORDS
    private String handleMisspelledWord(String word, WordRecommender recommender) {

        // Notify that the word is misspelled
        System.out.printf(Util.MISSPELL_NOTIFICATION, word);

        // Retrieve suggestions from the recommender
        ArrayList<String> suggestions = recommender.getWordSuggestions(word, 2, 0.5, 4);
        if (suggestions == null) suggestions = new ArrayList<>();

        // Suggestions available
        if (!suggestions.isEmpty()) {

            // Print suggestions
            System.out.printf(Util.FOLLOWING_SUGGESTIONS);
            for (int i = 0; i < suggestions.size(); i++) {
                System.out.printf(Util.SUGGESTION_ENTRY, i + 1, suggestions.get(i));
            }

            // Prompt user for r / a / t until input is valid
            while (true) {
                System.out.printf(Util.THREE_OPTION_PROMPT);
                System.out.print(">> ");
                String choice = inputReader.nextLine().trim();

                // a: Accept the original word
                if (choice.equals("a")) {
                    return word;
                }
                // t: User types a manual replacement
                else if (choice.equals("t")) {
                    System.out.printf(Util.MANUAL_REPLACEMENT_PROMPT);
                    System.out.print(">> ");
                    return inputReader.nextLine().trim();
                }
                // r: Replace using a suggestion
                else if (choice.equals("r")) {
                    System.out.printf(Util.AUTOMATIC_REPLACEMENT_PROMPT);
                    System.out.print(">> ");
                    String numStr = inputReader.nextLine().trim();

                    try {
                        int index = Integer.parseInt(numStr) - 1; // change string into int
                        // Check if the index is within the valid range
                        if (index >= 0 && index < suggestions.size()) {
                            return suggestions.get(index);
                        } else {
                            System.out.printf(Util.INVALID_RESPONSE);
                        }
                    } catch (NumberFormatException e) {
                        System.out.printf(Util.INVALID_RESPONSE);
                    }
                }
                // Invalid input
                else {
                    System.out.printf(Util.INVALID_RESPONSE);
                }
            }
        }

        // No suggestions available
        else {
            // Notify user that no suggestions exist
            System.out.printf(Util.NO_SUGGESTIONS);

            // Only two valid choices: accept or type
            while (true) {
                System.out.printf(Util.TWO_OPTION_PROMPT);
                System.out.print(">> ");
                String choice = inputReader.nextLine().trim();

                // a: Accept original word
                if (choice.equals("a")) {
                    return word;
                }
                // t: User enters their own replacement
                else if (choice.equals("t")) {
                    System.out.printf(Util.MANUAL_REPLACEMENT_PROMPT);
                    System.out.print(">> ");
                    return inputReader.nextLine().trim();
                }
                // Invalid input
                else {
                    System.out.printf(Util.INVALID_RESPONSE);
                }
            }
        }
    }

}