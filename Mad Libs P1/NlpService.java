package com.madlibs.service;

import com.madlibs.model.ParsedWord;
import com.madlibs.model.ResultResponse;
import edu.stanford.nlp.pipeline.CoreDocument;
import edu.stanford.nlp.pipeline.CoreLabel;
import edu.stanford.nlp.pipeline.StanfordCoreNLP;
import org.springframework.stereotype.Service;
import org.springframework.web.util.HtmlUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Properties;

@Service
public class NlpService {

    private final StanfordCoreNLP pipeline;

    public NlpService() {
        System.out.println("Initializing Stanford CoreNLP... (This may take a moment)");
        Properties props = new Properties();
        props.setProperty("annotators", "tokenize,ssplit,pos");
        this.pipeline = new StanfordCoreNLP(props);
        System.out.println("Stanford CoreNLP Initialized Successfully!");
    }

    public List<ParsedWord> parse(String text) {
        List<ParsedWord> parsedWords = new ArrayList<>();
        if (text == null || text.trim().isEmpty()) {
            return parsedWords;
        }

        CoreDocument document = new CoreDocument(text);
        pipeline.annotate(document);

        int index = 0;
        for (CoreLabel token : document.tokens()) {
            String original = token.word();
            String pos = token.tag();
            String category = mapPosToCategory(pos);
            
            // Make it playable: randomize blanks so it's not overwhelmingly filled with blanks.
            // Prioritize fun words (Nouns, Verbs, Adjectives, Adverbs)
            boolean isBlank = false;
            if (category != null) {
                double chance = Math.random();
                if (category.matches("NOUN|VERB|ADJECTIVE|ADVERB")) {
                    isBlank = chance < 0.35; // 35% chance to hide
                } else {
                    isBlank = chance < 0.10; // 10% chance for pronouns, articles, etc.
                }
            }

            parsedWords.add(new ParsedWord(index++, original, category, isBlank));
        }
        return parsedWords;
    }

    public ResultResponse mergeResult(List<ParsedWord> words) {
        StringBuilder completedHtml = new StringBuilder();
        StringBuilder originalHtml = new StringBuilder();
        int score = 0;
        int maxScore = 0;

        for (ParsedWord word : words) {
            // Heuristic spacing (don't space before punctuation)
            String spacing = word.getOriginal().matches("^[.,!?;:].*") ? "" : " ";
            String safeOriginal = HtmlUtils.htmlEscape(word.getOriginal());

            if (word.getIsBlank()) {
                maxScore++;
                String rawUserWord = word.getUserWord() != null && !word.getUserWord().trim().isEmpty() ? word.getUserWord() : "[blank]";
                String safeUserWord = HtmlUtils.htmlEscape(rawUserWord);
                
                // NLP Category validation (Score!)
                String userCategory = getCategoryForWord(rawUserWord);
                if (Objects.equals(word.getCategory(), userCategory)) {
                    score++;
                }

                String catClass = word.getCategory().toLowerCase();
                completedHtml.append(spacing).append("<span class='user-word highlight-").append(catClass).append("'>").append(safeUserWord).append("</span>");
                originalHtml.append(spacing).append("<span class='original-word highlight-").append(catClass).append("'>").append(safeOriginal).append("</span>");
            } else {
                completedHtml.append(spacing).append(safeOriginal);
                originalHtml.append(spacing).append(safeOriginal);
            }
        }

        return new ResultResponse(completedHtml.toString().trim(), originalHtml.toString().trim(), score, maxScore);
    }

    public String getCategoryForWord(String word) {
        CoreDocument document = new CoreDocument(word);
        pipeline.annotate(document);
        if (!document.tokens().isEmpty()) {
            return mapPosToCategory(document.tokens().get(0).tag());
        }
        return null;
    }

    private String mapPosToCategory(String pos) {
        if (pos == null) {
            return null;
        }
        if (pos.startsWith("NN")) return "NOUN";
        if (pos.startsWith("VB")) return "VERB";
        if (pos.startsWith("JJ")) return "ADJECTIVE";
        if (pos.startsWith("RB")) return "ADVERB";
        if (pos.matches("PRP\\$?|WP\\$?")) return "PRONOUN";
        if (pos.equals("IN")) return "PREPOSITION";
        if (pos.equals("CC")) return "CONJUNCTION";
        if (pos.equals("DT")) return "ARTICLE";
        return null;
    }
}