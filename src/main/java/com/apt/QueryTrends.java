package com.apt;

import edu.stanford.nlp.ling.CoreLabel;
import edu.stanford.nlp.pipeline.CoreDocument;
import edu.stanford.nlp.pipeline.StanfordCoreNLP;
import edu.stanford.nlp.util.Pair;

import java.util.ArrayList;
import java.util.Properties;
import java.util.function.Consumer;

final class QueryTrends{
    private final Consumer<ArrayList<Pair<String, String>>> saveNames;

    QueryTrends(Consumer<ArrayList<Pair<String, String>>> saveNames){
        this.saveNames=saveNames;
    }

    void record(String query, String countryCode){
        Properties properties=new Properties();
        properties.setProperty("annotators", "tokenize,ssplit,pos,lemma,ner");
        StanfordCoreNLP pipeline=new StanfordCoreNLP(properties);
        CoreDocument document=new CoreDocument(query);
        pipeline.annotate(document);
        ArrayList<Pair<String, String>> names=new ArrayList<>();
        boolean wasPreviousAPerson=false;
        int i=0;
        for(CoreLabel label:document.tokens()){
            if(!label.ner().equals("PERSON")){
                wasPreviousAPerson=false;
                continue;
            }
            if(wasPreviousAPerson){
                Pair<String, String> previous=names.get(i-1);
                previous.setFirst(previous.first+" "+label.word());
                wasPreviousAPerson=false;
            }else{
                names.add(new Pair<>(label.word(), countryCode));
                wasPreviousAPerson=true;
            }
            i++;
        }
        saveNames.accept(names);
    }
}
