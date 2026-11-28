package com.apt;

import java.util.List;

@FunctionalInterface
interface SearchStrategy<T>{
    List<T> search(SearchQuery query, String countryCode);
}
