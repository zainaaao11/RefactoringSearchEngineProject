package com.apt;

import org.bson.Document;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PageRankTest{
    @Test
    void updatesRanksInGraphOrderUsingDistinctOutgoingLinks(){
        PageResult first=createPage("first", List.of("first", "second", "second"));
        PageResult second=createPage("second", List.of("first"));
        Map<ObjectId, PageResult> graph=new LinkedHashMap<>();
        graph.put(first.getDocumentID(), first);
        graph.put(second.getDocumentID(), second);
        Map<String, List<ObjectId>> incoming=Map.of(
                "first", List.of(first.getDocumentID(), second.getDocumentID()),
                "second", List.of(first.getDocumentID()));

        PageRank.compute(graph, incoming::get);

        assertEquals(0.75, first.getPR());
        assertEquals(0.375, second.getPR());
    }

    @Test
    void combinesRelevancePopularityCountryAndPublicationDate(){
        PageResult page=createPage("first", List.of());
        page.setPR(2);

        double score=PageScoring.score(page, "MA", () -> 1000L);

        assertEquals(121205000, score, 0.000001);
    }

    private PageResult createPage(String link, List<String> links){
        PageResult page=new PageResult(new ObjectId(), 2);
        page.setDocument(new Document("pageLink", link).append("pageLinks", links)
                .append("countryCode", "MA").append("pubDate", 500));
        return page;
    }
}
