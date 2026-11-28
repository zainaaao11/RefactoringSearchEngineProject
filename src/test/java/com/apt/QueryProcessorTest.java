package com.apt;

import org.bson.Document;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class QueryProcessorTest{
    @Test
    void webResultsIncludePageFieldsAndPagination(){
        String link="https://example.com/astronomy";
        String title="Astronomy \"demo\"";
        String content="First line\nSecond line\twith a backslash \\";
        com.apt.PageResult page=new PageResult(new ObjectId(), 1.0);
        page.setDocument(new Document("pageLink", link)
                .append("pageTitle", title)
                .append("pageContent", content)
                .append("pageLinks", List.of()));
        Document expectedPage=new Document("link", link)
                .append("content", content)
                .append("title", title);
        Document expected=new Document("idx", 7)
                .append("isLast", false)
                .append("data", List.of(expectedPage));

        Document response=Document.parse(QueryProcessor.convertToJson(List.of(page), false, 7));

        assertEquals(expected, response);
    }

    @Test
    void emptyWebResultsKeepPagination(){
        Document expected=new Document("idx", 0)
                .append("isLast", true)
                .append("data", List.of());

        Document response=Document.parse(QueryProcessor.convertToJson(List.of(), true, 0));

        assertEquals(expected, response);
    }

    @Test
    void imageResultsIncludeDescriptionAndPagination(){
        String link="https://example.com/moon.png";
        String description="The \"moon\"\nseen from Earth";
        ImageResult image=new ImageResult("moon", 1.0);
        image.setDocument(new Document("src", link).append("description", description));
        Document expectedImage=new Document("link", link).append("description", description);
        Document expected=new Document("idx", 3)
                .append("isLast", true)
                .append("data", List.of(expectedImage));

        Document response=Document.parse(QueryProcessor.imageConvertToJson(List.of(image), true, 3));

        assertEquals(expected, response);
    }

    @Test
    void emptyImageResultsKeepPagination(){
        Document expected=new Document("idx", 2)
                .append("isLast", true)
                .append("data", List.of());

        Document response=Document.parse(QueryProcessor.imageConvertToJson(List.of(), true, 2));

        assertEquals(expected, response);
    }
}
