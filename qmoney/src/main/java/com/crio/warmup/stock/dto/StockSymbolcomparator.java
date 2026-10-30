package com.crio.warmup.stock.dto;

import java.util.Comparator;
import java.util.Map;

public class StockSymbolcomparator implements Comparator<String>{

    private Map<String,Double> closingPrices;
    public StockSymbolcomparator(Map<String,Double> closingPrices){
        this.closingPrices=closingPrices;
    }

    @Override
    public int compare(String s1, String s2) {
        // TODO Auto-generated method stub
        double price1=closingPrices.get(s1);
        double price2=closingPrices.get(s2);
        if(price1>price2){
            return 1;
        }
        else if(price1<price2){
            return -1;
        }
        else{
            return 0;
        }
    }
    
}
