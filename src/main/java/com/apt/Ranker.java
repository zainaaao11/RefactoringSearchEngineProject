package com.apt;

import org.bson.types.ObjectId;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class Ranker {
    private static HashMap<ObjectId, PageResult> staticNetwork;
    private ArrayList<PageResult> resultsList;

    public Ranker() {
        MongoPageGraph graph=new MongoPageGraph(DBManager::getInstance);
        System.out.println("Started initialization");
        staticNetwork=graph.load();
        System.out.println("Finished Initialization");
        System.out.println("Started PR computation, Will take around 5 minutes!");
        PageRank.compute(staticNetwork, graph::incoming);
        System.out.println("Finished PR computation");
    }

    public CopyOnWriteArrayList<PageResult> getResultsList() {
        CopyOnWriteArrayList<PageResult> copyOnWriteArrayList = new CopyOnWriteArrayList<>();
        for (PageResult result: resultsList) {
            copyOnWriteArrayList.add(result);
        }
        return copyOnWriteArrayList;
    }

    public static CopyOnWriteArrayList<PageResult> rank(ConcurrentHashMap<ObjectId, PageResult> pageResults, String countryCode){
        CopyOnWriteArrayList<PageResult> resultsList = new CopyOnWriteArrayList<>();
        Iterator<PageResult> iterator = pageResults.values().iterator();
        while(iterator.hasNext()){
            PageResult result = iterator.next();
            result.setPR(staticNetwork.get(result.getDocumentID()).getPR());
            resultsList.add(result);
        }
        for(PageResult result:resultsList){
            result.setCombinedScore(PageScoring.score(result, countryCode, System::currentTimeMillis));
        }
        try{
            Collections.sort(resultsList, new ScoreComparator());
        }catch (Exception e){
            Comparator<PageResult> comparator = new ScoreComparator();
            for (PageResult p1: resultsList) {
                for (PageResult p2: resultsList) {
                    if(comparator.compare(p1,p2) != -comparator.compare(p2,p1)){
                        System.out.println("Loooohl");
                    }
                }
            }
        }
        return resultsList;

    }

    private static class ScoreComparator implements Comparator<PageResult>{
        @Override
        public int compare(PageResult a, PageResult b){
            return Double.compare(a.getCombinedScore(), b.getCombinedScore());
        }
    }
}
