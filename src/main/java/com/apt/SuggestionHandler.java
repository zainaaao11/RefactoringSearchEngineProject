package com.apt;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLDecoder;
import java.util.List;
import java.util.function.Supplier;

public class SuggestionHandler extends HttpServlet {
    private final Supplier<SuggestionStore> suggestionStore;

    public SuggestionHandler(){
        suggestionStore=() -> SuggestionStores.get(getServletConfig());
    }

    SuggestionHandler(Supplier<SuggestionStore> suggestionStore){
        this.suggestionStore=suggestionStore;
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


    public static String convertToJson(List<String> results) {

        String jsonResult = "[";

        for (int i = 0; i < results.size(); i++) {
            jsonResult += "\"" + escape(results.get(i)) + "\"";

            if(i+1 < results.size()){
                jsonResult += ",";
            }
        }

        jsonResult += "]";
        return jsonResult;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String currentInput;
        resp.setHeader("Access-Control-Allow-Origin", "*");
        resp.setHeader("Access-Control-Allow-Methods", "*");
        resp.setHeader("Access-Control-Allow-Headers", "*");
        try {
            //Decode the query to get the actual string the user has used.
            //Since in the request is url encoded.
            currentInput = URLDecoder.decode(req.getParameter("input"), "UTF-8");
            if(currentInput == null || currentInput.length() == 0){
                throw new Exception();
            }
        }catch (Exception e){
            resp.getWriter().println(respErrorWriter("Couldn't parse the query"));
            return;
        }

        List<String> suggestions=suggestionStore.get().getSuggestions(currentInput);
        resp.getWriter().println(convertToJson(suggestions));

    }



}

