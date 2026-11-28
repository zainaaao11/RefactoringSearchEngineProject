package com.apt;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SearchPaginationTest{
    @ParameterizedTest
    @CsvSource({"19,19,true", "20,20,false", "21,20,false"})
    void keepsPageSizeOrderAndLastFlag(int total, int firstSize, boolean last){
        List<Integer> items=IntStream.range(0,total).boxed().collect(Collectors.toList());
        SearchPagination<Integer> pagination=new SearchPagination<>();
        int idx=pagination.add(items);

        SearchPagination.Page<Integer> first=pagination.read(idx);

        assertEquals(0, idx);
        assertEquals(items.subList(0, firstSize), first.results());
        assertEquals(last, first.isLast());
        if(!last){
            SearchPagination.Page<Integer> second=pagination.read(idx);
            assertEquals(items.subList(firstSize, total), second.results());
            assertTrue(second.isLast());
        }
        assertThrows(IndexOutOfBoundsException.class, () -> pagination.read(idx));
    }
}
