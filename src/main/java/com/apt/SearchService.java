package com.apt;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

final class SearchService{
    private final BiConsumer<String, String> recordTrend;
    private final Consumer<String> recordSuggestion;

    SearchService(BiConsumer<String, String> recordTrend, Consumer<String> recordSuggestion){
        this.recordTrend=recordTrend;
        this.recordSuggestion=recordSuggestion;
    }

    String search(SearchMode<?> mode, String query, String countryCode, int idx){
        if(idx>-1){
            return mode.page(idx);
        }
        String key=mode.key(query, countryCode);
        boolean cached=mode.isCached(key);
        recordTrend.accept(query, countryCode);
        if(cached){
            return mode.cachedPage(key);
        }
        recordSuggestion.accept(query);
        return mode.firstPage(key, new SearchQuery(query), countryCode);
    }
}
