package com.apt;

import com.mongodb.client.MongoCursor;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.function.Supplier;

final class MongoPageGraph{
    private final Supplier<DBManager> database;

    MongoPageGraph(Supplier<DBManager> database){
        this.database=database;
    }

    HashMap<ObjectId, PageResult> load(){
        HashMap<ObjectId, PageResult> pages=new HashMap<>();
        try(MongoCursor<Document> cursor=database.get().getAllPages()){
            while(cursor.hasNext()){
                Document entry=cursor.next();
                PageResult page=new PageResult(entry.getObjectId("_id"), -1);
                page.setDocument(entry);
                pages.put(page.getDocumentID(), page);
            }
        }
        return pages;
    }

    List<ObjectId> incoming(String link){
        List<ObjectId> ids=new ArrayList<>();
        try(MongoCursor<Document> cursor=database.get().getPagesPointingTo(link).iterator()){
            while(cursor.hasNext()){
                ids.add(cursor.next().getObjectId("_id"));
            }
        }
        return ids;
    }
}
