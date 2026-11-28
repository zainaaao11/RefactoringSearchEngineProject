package com.apt;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLDecoder;
import java.util.List;
import java.util.function.Supplier;

public class QueryProcessor extends HttpServlet {
    private static final MongoSearchIndex SEARCH_INDEX=new MongoSearchIndex(DBManager::getInstance);
    private static final QueryTrends TRENDS=new QueryTrends(names -> DBManager.getInstance().saveNERs(names));
    private static final SearchMode<PageResult> WEB_SEARCH=new SearchMode<>(
            (query, countryCode) -> query+countryCode,
            new WebSearch(SEARCH_INDEX::findPages),
            SearchResponseJson::pages);
    private static final SearchMode<ImageResult> IMAGE_SEARCH=new SearchMode<>(
            (query, countryCode) -> query,
            new ImageSearch(SEARCH_INDEX::findImages, TRENDS::record),
            SearchResponseJson::images);

    private final SearchService searchService;

    public QueryProcessor(){
        searchService=createSearchService(() -> SuggestionStores.get(getServletConfig()));
    }

    QueryProcessor(Supplier<SuggestionStore> suggestionStore){
        searchService=createSearchService(suggestionStore);
    }

    private static SearchService createSearchService(Supplier<SuggestionStore> suggestionStore){
        return new SearchService(TRENDS::record,
                query -> suggestionStore.get().addSuggestion(query));
    }

    private String respErrorWriter(String errMsg){
        return "{" +
                "\"status\": \"error\","+
                "\"msg\":\""+ errMsg + "\"" +
                "}";
    }
    public static String escape(String str){
        return JsonText.escape(str);
    }

    public static String imageConvertToJson(List<ImageResult> results, boolean isLast, int idx){
        return SearchResponseJson.images(results, isLast, idx);
    }

    public static String convertToJson(List<PageResult> results, boolean isLast, int idx){
        return SearchResponseJson.pages(results, isLast, idx);
    }

    public static void handleNer(String query, String countryCode){
        TRENDS.record(query, countryCode);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String query;
        String countryCode;
        boolean isImgSearch;
        int idx = -1;
        resp.setHeader("Access-Control-Allow-Origin", "*");
        resp.setHeader("Access-Control-Allow-Methods", "*");
        resp.setHeader("Access-Control-Allow-Headers", "*");
        try {
            //Decode the query to get the actual string the user has used.
            //Since in the request is url encoded.
            query = URLDecoder.decode(req.getParameter("q"), "UTF-8");
            if(req.getParameter("idx") != null){
                idx = Integer.parseInt(req.getParameter("idx"));
            }
            countryCode = req.getParameter("cc");
            if(countryCode == null){
                countryCode = "";
            }
            String imgParam = req.getParameter("img");
            isImgSearch = imgParam != null && imgParam.equals("on");
            if(query.trim().length() <= 0){
                throw new Exception();
            }
        }catch (Exception e){
            resp.getWriter().println(respErrorWriter("Couldn't parse the query"));
            return;
        }
        SearchMode<?> mode=isImgSearch?IMAGE_SEARCH:WEB_SEARCH;
        String response=searchService.search(mode, query, countryCode, idx);
        resp.getWriter().println(response);
    }
}

