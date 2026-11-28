package com.apt;

import edu.stanford.nlp.util.Pair;
import org.bson.BsonArray;
import org.bson.BsonDocument;
import org.bson.BsonInt32;
import org.bson.BsonString;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TrendsHandlerTest{
    @Test
    void trendsPreserveOrderNamesAndCounts(){
        String firstName="Ada \"Lovelace\"";
        String secondName="Marie Curie";
        List<Pair<String, Integer>> trends=List.of(new Pair<>(firstName, 8), new Pair<>(secondName, 3));
        BsonArray expected=new BsonArray(List.of(
                new BsonDocument("value", new BsonString(firstName)).append("count", new BsonInt32(8)),
                new BsonDocument("value", new BsonString(secondName)).append("count", new BsonInt32(3))));

        BsonArray response=BsonArray.parse(TrendsHandler.convertToJson(trends));

        assertEquals(expected, response);
    }

    @Test
    void noTrendsReturnAnEmptyArray(){
        assertEquals("[]", TrendsHandler.convertToJson(List.of()));
    }
}
