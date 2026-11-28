package com.apt;

import java.util.List;
import java.util.regex.Pattern;

interface SuggestionStore{
    void addSuggestion(String query);

    List<String> getSuggestions(String input);

    static Pattern matchingPattern(String input){
        return Pattern.compile(".*"+input+".*", Pattern.CASE_INSENSITIVE);
    }
}
