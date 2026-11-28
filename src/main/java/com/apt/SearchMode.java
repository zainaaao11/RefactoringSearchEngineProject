package com.apt;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;

final class SearchMode<T>{
    private final Map<String, List<T>> cache=new LinkedHashMap<>();
    private final SearchPagination<T> pagination=new SearchPagination<>();
    private final BiFunction<String, String, String> cacheKey;
    private final SearchStrategy<T> strategy;
    private final Formatter<T> formatter;

    SearchMode(BiFunction<String, String, String> cacheKey, SearchStrategy<T> strategy, Formatter<T> formatter){
        this.cacheKey=cacheKey;
        this.strategy=strategy;
        this.formatter=formatter;
    }

    String key(String query, String countryCode){
        return cacheKey.apply(query, countryCode);
    }

    boolean isCached(String key){
        return cache.containsKey(key);
    }

    String cachedPage(String key){
        int idx=pagination.add(cache.get(key));
        return page(idx);
    }

    String firstPage(String key, SearchQuery query, String countryCode){
        List<T> results=strategy.search(query, countryCode);
        int idx=pagination.add(results);
        cache.put(key, new ArrayList<>(results));
        return page(idx);
    }

    String page(int idx){
        SearchPagination.Page<T> page=pagination.read(idx);
        return formatter.format(page.results(), page.isLast(), idx);
    }

    @FunctionalInterface
    interface Formatter<T>{
        String format(List<T> results, boolean last, int idx);
    }
}
