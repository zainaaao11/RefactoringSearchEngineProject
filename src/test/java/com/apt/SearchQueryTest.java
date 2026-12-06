package com.apt;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SearchQueryTest{
    @Test
    void keepsQuotedPhrasesInTheirOriginalOrderAndCase(){
        String text="astronomy \"Night Sky\" \"Deep Field\"";

        SearchQuery query=new SearchQuery(text);

        assertEquals(text, query.text());
        assertEquals(List.of("Night Sky", "Deep Field"), query.phrases());
    }

    @Test
    void normalizesSearchTermsAndDropsSingleLetterTokens(){
        SearchQuery query=new SearchQuery("A Astronomy \"Galaxies\"");

        assertEquals(List.of("astronomi", "galaxi"), query.words());
    }

    @Test
    void unmatchedQuoteLeavesSearchTermsAvailable(){
        SearchQuery query=new SearchQuery("\"astronomy");

        assertEquals(List.of(), query.phrases());
        assertEquals(List.of("astronomi"), query.words());
    }
}
