package com.apt;

import com.mongodb.client.MongoCursor;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

final class MongoSearchIndex{
    private final Supplier<DBManager> database;

    MongoSearchIndex(Supplier<DBManager> database){
        this.database=database;
    }

    ConcurrentHashMap<ObjectId, PageResult> findPages(List<String> words){
        ConcurrentHashMap<ObjectId, PageResult> results=new ConcurrentHashMap<>();
        for(String word:words){
            DBManager db=database.get();
            try(MongoCursor<Document> cursor=db.getTokenEntries(word).iterator()){
                while(cursor.hasNext()){
                    Document entry=cursor.next();
                    ObjectId id=entry.getObjectId("DocumentId");
                    PageResult page=results.get(id);
                    if(page==null){
                        page=new PageResult(id, entry.getDouble("tfIdf"));
                        page.setDocument(db.getProcessedPage(id));
                        page.addToken(entry.getString("token"));
                        results.put(id, page);
                    }else{
                        page.addToken(word);
                        page.sumIDF(entry.getDouble("tfIdf"));
                    }
                }
            }
        }
        return results;
    }

    ConcurrentHashMap<String, ImageResult> findImages(List<String> words){
        ConcurrentHashMap<String, ImageResult> results=new ConcurrentHashMap<>();
        for(String word:words){
            DBManager db=database.get();
            try(MongoCursor<Document> cursor=db.getImageTokenEntries(word).iterator()){
                while(cursor.hasNext()){
                    Document entry=cursor.next();
                    String id=entry.getString("imageId");
                    ImageResult image=results.get(id);
                    if(image==null){
                        image=new ImageResult(id, entry.getDouble("tfIdf"));
                        image.setDocument(db.getProcessedImage(id));
                        image.addToken(entry.getString("token"));
                        results.put(id, image);
                    }else{
                        image.addToken(word);
                        image.sumIDF(entry.getDouble("tfIdf"));
                    }
                }
            }
        }
        return results;
    }
}
