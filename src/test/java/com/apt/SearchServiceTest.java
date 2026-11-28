package com.apt;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SearchServiceTest{
    @Test
    void paginationAndCachedSearchPreserveOrderAndSideEffects(){
        List<String> calls=new ArrayList<>();
        SearchService service=new SearchService((query, country) -> calls.add("trend "+query+" "+country),
                query -> calls.add("suggestion "+query));
        List<String> results=IntStream.range(0,21).mapToObj(Integer::toString).collect(Collectors.toList());
        SearchMode<String> mode=new SearchMode<>((query, country) -> query+country,
                (query, country) -> {
                    calls.add("search "+query.text()+" "+country);
                    return results;
                }, (items, last, idx) -> idx+" "+last+" "+String.join(",",items));

        String first=service.search(mode, "astronomy", "MA", -1);
        String next=service.search(mode, "astronomy", "MA", 0);
        String cached=service.search(mode, "astronomy", "MA", -1);

        assertEquals("0 false "+String.join(",",results.subList(0,20)), first);
        assertEquals("0 true 20", next);
        assertEquals(first, cached);
        assertEquals(List.of("trend astronomy MA", "suggestion astronomy", "search astronomy MA",
                "trend astronomy MA"), calls);
    }

    @Test
    void imageSearchRecordsTrendBeforeLookingUpResults(){
        List<String> calls=new ArrayList<>();
        SearchService service=new SearchService((query, country) -> calls.add("trend "+query),
                query -> calls.add("suggestion "+query));
        ImageSearch images=new ImageSearch(words -> {
            calls.add("images "+words.get(0));
            return new java.util.concurrent.ConcurrentHashMap<>();
        }, (query, country) -> calls.add("image trend "+query));
        SearchMode<ImageResult> mode=new SearchMode<>((query, country) -> query,
                images, SearchResponseJson::images);

        String first=service.search(mode, "astronomy", "MA", -1);
        String cached=service.search(mode, "astronomy", "FR", -1);

        assertEquals("{\"idx\": 0, \"isLast\": true, \"data\":[]}", first);
        assertEquals(first, cached);
        assertEquals(List.of("trend astronomy", "suggestion astronomy", "image trend astronomy",
                "images astronomi", "trend astronomy"), calls);
    }
}
