package com.apt;

import java.util.List;
import java.util.function.Function;

final class SearchResponseJson{
    private SearchResponseJson(){
    }

    static String pages(List<PageResult> results, boolean last, int idx){
        return format(results, last, idx, page -> "{\"link\": \""+page.getLink()+"\","
                +"\"content\": \""+JsonText.escape(page.getPageContent())+"\","
                +"\"title\": \""+JsonText.escape(page.getPageTitle())+"\"}");
    }

    static String images(List<ImageResult> results, boolean last, int idx){
        return format(results, last, idx, image -> "{\"link\": \""+image.getLink()+"\","
                +"\"description\": \""+JsonText.escape(image.getDescription())+"\"}");
    }

    private static <T> String format(List<T> results, boolean last, int idx, Function<T, String> toJson){
        StringBuilder json=new StringBuilder("{\"idx\": ").append(idx)
                .append(", \"isLast\": ").append(last).append(", \"data\":[");
        for(int i=0;i<results.size();i++){
            if(i>0){
                json.append(",");
            }
            json.append(toJson.apply(results.get(i)));
        }
        return json.append("]}").toString();
    }
}
