package com.apt;

import org.bson.BsonArray;
import org.bson.BsonString;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SuggestionHandlerTest{
    @Test
    void suggestionsPreserveOrderAndText(){
        List<String> suggestions=List.of("astronomy", "\"night sky\"", "moon\\earth\b\f\n\r\t");
        BsonArray expected=new BsonArray(List.of(
                new BsonString(suggestions.get(0)),
                new BsonString(suggestions.get(1)),
                new BsonString(suggestions.get(2))));

        BsonArray response=BsonArray.parse(SuggestionHandler.convertToJson(suggestions));

        assertEquals(expected, response);
    }

    @Test
    void noSuggestionsReturnAnEmptyArray(){
        assertEquals("[]", SuggestionHandler.convertToJson(List.of()));
    }
}
