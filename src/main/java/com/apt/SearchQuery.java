package com.apt;

import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class SearchQuery{
    private static final Pattern QUOTED_PHRASE=Pattern.compile("\"[^\"]*\"");
    private final String text;
    private final List<String> phrases;
    private final List<String> words;

    SearchQuery(String text){
        this.text=text;
        List<String> quotedPhrases=new LinkedList<>();
        Matcher matcher=QUOTED_PHRASE.matcher(text);
        while(matcher.find()){
            quotedPhrases.add(matcher.group().replace("\"", ""));
        }
        phrases=List.copyOf(quotedPhrases);
        List<String> stemmedWords=new LinkedList<>(Arrays.asList(text.replace("\"", "").split(" ")));
        Indexer.preprocessStemWordList(stemmedWords);
        words=List.copyOf(stemmedWords);
    }

    String text(){
        return text;
    }

    List<String> phrases(){
        return phrases;
    }

    List<String> words(){
        return words;
    }
}
