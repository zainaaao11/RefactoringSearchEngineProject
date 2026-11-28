package com.apt;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

final class SearchPagination<T>{
    private static final int PAGE_SIZE=20;
    private final List<CopyOnWriteArrayList<T>> searches=new CopyOnWriteArrayList<>();

    int add(List<T> results){
        searches.add(new CopyOnWriteArrayList<>(results));
        return searches.size()-1;
    }

    Page<T> read(int idx){
        CopyOnWriteArrayList<T> remaining=searches.get(idx);
        boolean last=remaining.size()<PAGE_SIZE;
        List<T> results=new ArrayList<>();
        if(last){
            results.addAll(remaining);
            searches.remove(idx);
        }else{
            Iterator<T> iterator=remaining.iterator();
            while(results.size()<PAGE_SIZE && iterator.hasNext()){
                results.add(iterator.next());
                remaining.remove(0);
            }
        }
        return new Page<>(results, last);
    }

    static final class Page<T>{
        private final List<T> results;
        private final boolean last;

        private Page(List<T> results, boolean last){
            this.results=results;
            this.last=last;
        }

        List<T> results(){
            return results;
        }

        boolean isLast(){
            return last;
        }
    }
}
