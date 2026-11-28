package com.apt;

import org.bson.types.ObjectId;

import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Function;

final class WebSearch implements SearchStrategy<PageResult>{
    private final Function<List<String>, ConcurrentHashMap<ObjectId, PageResult>> findPages;

    WebSearch(Function<List<String>, ConcurrentHashMap<ObjectId, PageResult>> findPages){
        this.findPages=findPages;
    }

    @Override
    public CopyOnWriteArrayList<PageResult> search(SearchQuery query, String countryCode){
        List<String> phrases=query.phrases();
        if(phrases.isEmpty()){
            return Ranker.rank(findPages.apply(query.words()), countryCode);
        }
        ConcurrentHashMap<ObjectId, PageResult> results=findPages.apply(phrases);
        Iterator<PageResult> pages=results.values().iterator();
        while(pages.hasNext()){
            List<String> tokens=pages.next().tokens();
            int count=0;
            while(count<phrases.size() && tokens.contains(phrases.get(count))){
                count++;
            }
            if(count<=phrases.size()){
                pages.remove();
            }
        }
        return Ranker.rank(results, countryCode);
    }
}
