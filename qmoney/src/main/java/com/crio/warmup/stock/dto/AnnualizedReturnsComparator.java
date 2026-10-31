package com.crio.warmup.stock.dto;

import java.util.Comparator;
import java.util.List;

public class AnnualizedReturnsComparator implements Comparator<AnnualizedReturn>{

    @Override
    public int compare(AnnualizedReturn a, AnnualizedReturn b) {
        // TODO Auto-generated method stub
        Double a1=a.getAnnualizedReturn();
        Double a2=b.getAnnualizedReturn();
        if(a1>a2){
            return -1;
        }
        else if(a1<a2){
            return 1;
        }
        else{
            return 0;
        }
    }
    
    
}
