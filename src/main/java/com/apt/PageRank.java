package com.apt;

import org.bson.types.ObjectId;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

final class PageRank{
    private PageRank(){
    }

    static void compute(Map<ObjectId, PageResult> graph, Function<String, List<ObjectId>> incoming){
        PageResult[] pages=graph.values().toArray(PageResult[]::new);
        for(PageResult page:pages){
            page.setPR((double)1/pages.length);
        }
        for(int iteration=0;iteration<5;iteration++){
            for(PageResult page:pages){
                double rank=0;
                for(ObjectId id:incoming.apply(page.getLink())){
                    PageResult source=graph.get(id);
                    rank+=source.getPR()/source.getPointingToHashMap().size();
                }
                page.setPR(rank);
            }
        }
    }
}
