package com.apt;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

final class MySqlSuggestionStore implements SuggestionStore{
    private static final System.Logger LOGGER=System.getLogger(MySqlSuggestionStore.class.getName());
    private static final int DUPLICATE_KEY=1062;
    private static final String INSERT="INSERT INTO search_suggestions (query_text) VALUES (?)";
    private static final String SELECT="SELECT query_text FROM search_suggestions " +"WHERE REGEXP_LIKE(query_text, ?, 'i') ORDER BY id";
    private final DataSource dataSource;

    MySqlSuggestionStore(DataSource dataSource){
        this.dataSource=dataSource;
    }

    @Override
    public void addSuggestion(String query){
        try(Connection connection=dataSource.getConnection();
            PreparedStatement statement=connection.prepareStatement(INSERT)){
            statement.setString(1, query);
            statement.executeUpdate();
        }catch(SQLException error){
            if(error.getErrorCode()!=DUPLICATE_KEY){
                LOGGER.log(System.Logger.Level.WARNING, "Could not save a search suggestion", error);
            }
        }
    }

    @Override
    public List<String> getSuggestions(String input){
        String pattern=SuggestionStore.matchingPattern(input).pattern();
        List<String> suggestions=new ArrayList<>();
        try(Connection connection=dataSource.getConnection();
            PreparedStatement statement=connection.prepareStatement(SELECT)){
            statement.setString(1, pattern);
            try(ResultSet results=statement.executeQuery()){
                while(results.next()){
                    suggestions.add(results.getString("query_text"));
                }
            }
        }catch(SQLException error){
            throw new IllegalStateException("Could not load search suggestions from MySQL", error);
        }
        return suggestions;
    }
}
