package com.apt;

import java.util.function.LongSupplier;

final class PageScoring{
    private PageScoring(){
    }

    static double score(PageResult page, String countryCode, LongSupplier now){
        double combinedScore=(5*page.getTfIDF())+page.getPR();
        if(countryCode.equals(page.getCountryCode())){
            combinedScore+=0.01*combinedScore;
        }
        Object storedDate=page.getPubDate();
        long pubDate=storedDate.getClass()==Integer.class?((Integer)storedDate).longValue():(long)storedDate;
        if(pubDate>0){
            long currentTime=now.getAsLong();
            combinedScore+=(((double)currentTime-pubDate)/(currentTime*100))*0.1;
        }
        return combinedScore*10000000;
    }
}
