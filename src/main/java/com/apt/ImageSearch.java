package com.apt;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BiConsumer;
import java.util.function.Function;

final class ImageSearch implements SearchStrategy<ImageResult>{
    private final Function<List<String>, ConcurrentHashMap<String, ImageResult>> findImages;
    private final BiConsumer<String, String> recordTrend;

    ImageSearch(Function<List<String>, ConcurrentHashMap<String, ImageResult>> findImages,
                BiConsumer<String, String> recordTrend){
        this.findImages=findImages;
        this.recordTrend=recordTrend;
    }

    @Override
    public CopyOnWriteArrayList<ImageResult> search(SearchQuery query, String countryCode){
        recordTrend.accept(query.text(), countryCode);
        return new ImageRanker(findImages.apply(query.words())).getResultsList();
    }
}
