package com.apt;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoCursor;
import com.mongodb.client.model.Filters;
import org.bson.Document;

import java.util.ArrayList;
import java.util.regex.Pattern;

final class MongoSuggestionStore implements SuggestionStore{
    private final MongoCollection<Document> collection;

    MongoSuggestionStore(MongoCollection<Document> collection){
        this.collection=collection;
    }

    @Override
    public void addSuggestion(String query){
        try{
            collection.insertOne(new Document("_id", query).append("q", query));
        }catch (Exception ignored){
        }
    }

    @Override
    public ArrayList<String> getSuggestions(String input){
        ArrayList<String> suggestions=new ArrayList<>();
        Pattern pattern=SuggestionStore.matchingPattern(input);
        try (MongoCursor<Document> cursor=collection.find(Filters.regex("q", pattern)).iterator()){
            while (cursor.hasNext()){
                suggestions.add(cursor.next().getString("q"));
            }
        }
        return suggestions;
    }
}
