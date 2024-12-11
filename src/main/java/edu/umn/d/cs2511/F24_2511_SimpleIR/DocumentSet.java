package edu.umn.d.cs2511.F24_2511_SimpleIR;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.math.*;

public class DocumentSet {
    // Path to the directory where files were read from
    private String docDirectory;

    // A mapping to let you look up what ID# a word has been given, you say wordMap.get("taxes") and
    // it will return the index that has been assigned to the word taxes
    private HashMap<String, Integer> wordMap; // A mapping for all of the words in all the documents

    // A mapping from the word Index to the WordInformation object associated with the index
    private HashMap<Integer, WordInformation> words;

    // An ArrayList of Document objects, one for each file read
    private ArrayList<Document> documents;

    private HashMap<Integer, Double> currTop;

    // Java to get the list of non-directory files in a directory
    private Set<String> getDirectoryFileNames(String dir) throws IOException {
        Set<String> fileSet = new HashSet<>();
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(Paths.get(dir))) {
            for (Path path : stream) {
                if (!Files.isDirectory(path)) {
                    fileSet.add(path.getFileName()
                            .toString());
                }
            }
        }
        return fileSet;
    }

    // No argument constructor should not be called
    private DocumentSet() {}

    // Check if a word has already been assigned an index, if yes then simply return that index
    // if no, then add it to wordMap, assign it a new index and create a new WordInformation object for it
    private int findInsertWord(String word) {
        int wIndex;
        WordInformation wordInfo;
        if (wordMap.containsKey(word)) {
            wIndex = wordMap.get(word);
            wordInfo = words.get(wIndex);
        }
        else {
            wordInfo = new WordInformation(word);
            wIndex = wordInfo.getWordIndex();
            wordMap.put(word,wIndex);
            words.put(wIndex,wordInfo);
        }
        wordInfo.incrementOccurrences();
        return wIndex;
    }

    // Read all of the words from a document file and return an ArrayList of the indices assigned
    // to the words in the document
    private ArrayList<Integer> readDocumentWords(String docFile) {
        ArrayList<Integer> wordIndices = new ArrayList<>();
        try (Scanner scanner = new Scanner(new File(docFile))) {
            scanner.useDelimiter("[ |\t|\n|.|!|,|;|:|(|)]+");
            while (scanner.hasNext()) {
                String word = scanner.next().toLowerCase();
                int wIndex = findInsertWord(word);
                wordIndices.add(wIndex);
            }
        } catch (FileNotFoundException e) {
            System.err.println("File not found: " + e.getMessage());
        }
        return wordIndices;
    }

    // Look up a word, if not in the map simply return a -1 to indicate it is not there, otherwise return
    // its index
    public Integer indexOfWord(String w) {
        if (wordMap.containsKey(w)) {
            return wordMap.get(w);
        }
        else {
            return -1;
        }
    }

    // Constructor for the class, takes a directory that should contain files, reads each of those files
    // adding the words from the file to the list of words and then creating a Document object with the
    // ArrayList of all the wordIndices in that file
    public DocumentSet(String dir) {
        wordMap = new HashMap<>();
        words = new HashMap<>();
        documents = new ArrayList<>();
        try {
            Set<String> files = getDirectoryFileNames(dir);
            docDirectory = dir;
            for (String f : files) {
                ArrayList<Integer> docWords = readDocumentWords(dir + f);
                documents.add(new Document(docWords,dir + f));
            }
        }
        catch (IOException e) {
            System.err.println("Error! Path " + dir + " is not valid");
        }
    }

    public void showKMostRelevantDocuments(ArrayList<Integer> searchWords, ArrayList<String> searchWordStrings, int K) {
        // THIS IS WHERE YOUR CODE GOES
        currTop = new HashMap<>();
        System.out.println("For each of the documents:");
        int[] currIndexes = new int[K];
        for(int x = 0; x < K; x++) {
            currIndexes[x] = 0;
        }
        double currCalc;
        int[] indexes = {0,0,0};
        ArrayList<Integer> currCount = new ArrayList<>();
        ArrayList<Integer> DocsWithWord = new ArrayList<>();
        int counter = 0;
        int numCounterForDocWithWord = 0;
        for(int z = 0; z < searchWords.size(); z++){
            DocsWithWord.add(0);
        }
        for(Integer i: searchWords) {
            for (Document d: documents) {

                for (Integer j : d.getWordIndices()) {
                    if (i.equals(j)) {
                        counter++;
                        break;
                    }

                }

            }
            DocsWithWord.set(numCounterForDocWithWord,counter);
            numCounterForDocWithWord++;
            counter = 0;
        }
        int currDoc = 0;

        for (Document d: documents) {
            int count = 0;
            int totalWords = 0;
            System.out.println("  " + d.getDocumentFileName());

            for(Integer i: searchWords) {
                for(Integer j: d.getWordIndices()) {
                    if (i.equals(j)) {
                        count++;
                    }
                    if(i.equals(searchWords.get(0))) {
                        totalWords++;
                    }
                }
                currCount.add(count);
                count = 0;
            }
            currCalc = Calculations(currCount, totalWords, documents, DocsWithWord);
            topDocFinder(currCalc, currDoc, K, currIndexes);

            currDoc++;
            currCount.clear();

        }
        System.out.println(" the top " + K + " by TF-IDF are: ");
        for(int z = 0; z < K; z++) {
            System.out.println(documents.get(currIndexes[z]).getDocumentFileName() + ": " + currTop.get(currIndexes[z]));
        }
    }
    //runs a calculation for TF-IDF searching in order to find the relevance of the document to the searched words. 
    private double Calculations(ArrayList<Integer> count, int totalCount, ArrayList<Document> totalDocs, ArrayList<Integer> totalDocsUsedWord) {
        double finalCalc = 0.0;
        double currRatio, currLog;
        ArrayList<Double> currDocCalculations = new ArrayList<>();
        ArrayList<Double> logCalculations = new ArrayList<>();
        int counter = 0;
        for(int c: count) {

            currRatio = (double) c / totalCount;
            currLog = Math.log(((double) totalDocs.size() / totalDocsUsedWord.get(counter))) / Math.log(2.0);
            finalCalc += currRatio * currLog;

            counter++;
        }
        System.out.println(finalCalc);
        return finalCalc;
    }
//searches through the current top number of documents and replaces them so that the order is correct
    private void topDocFinder(double calculation, int currDocument, int K, int[] currIndexes) {
        int nextDoc = 0;
        double nextCalc = 0;
        boolean replace = false;
        if(currTop.size() < K) {
            currTop.put(currDocument, calculation);
            currIndexes[currTop.size() - 1] = currDocument;

        }
        else{
            for(int i = 0; i < K; i++) {
                if(currTop.get(currIndexes[i]) < calculation) {
                    nextDoc = currIndexes[i];
                    nextCalc = currTop.get(currIndexes[i]);
                    currTop.remove(currIndexes[i]);
                    currTop.put(currDocument,calculation);
                    currIndexes[i] = currDocument;
                    replace = true;
                    break;
                }
            }
            if(replace) {
                topDocFinder(nextCalc, nextDoc, K, currIndexes);
            }

        }

    }
}

