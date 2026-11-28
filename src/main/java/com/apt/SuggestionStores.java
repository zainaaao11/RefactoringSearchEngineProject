package com.apt;

import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.servlet.ServletConfig;
import javax.servlet.ServletContext;
import javax.sql.DataSource;

final class SuggestionStores{
    private static final String BACKEND="searchengine.suggestions.backend";
    private static final String STORE_ATTRIBUTE=SuggestionStores.class.getName();
    private static final String DATA_SOURCE="java:comp/env/jdbc/SearchSuggestions";

    private SuggestionStores(){
    }

    static void initialize(ServletContext context){
        String backend=context.getInitParameter(BACKEND);
        if(backend==null || backend.equals("mongodb")){
            return;
        }
        if(!backend.equals("mysql")){
            throw new IllegalStateException(BACKEND+" must be mongodb or mysql");
        }
        try{
            DataSource dataSource=InitialContext.doLookup(DATA_SOURCE);
            context.setAttribute(STORE_ATTRIBUTE, new MySqlSuggestionStore(dataSource));
        }catch(NamingException | ClassCastException error){
            throw new IllegalStateException("Configure "+DATA_SOURCE+" to use MySQL suggestions", error);
        }
    }

    static SuggestionStore get(ServletConfig config){
        if(config!=null){
            SuggestionStore store=(SuggestionStore)config.getServletContext().getAttribute(STORE_ATTRIBUTE);
            if(store!=null){
                return store;
            }
        }
        return DBManager.getSuggestionStore();
    }
}
