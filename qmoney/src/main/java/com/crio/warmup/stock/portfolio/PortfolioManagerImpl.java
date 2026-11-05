
package com.crio.warmup.stock.portfolio;

import static java.time.temporal.ChronoUnit.DAYS;
import static java.time.temporal.ChronoUnit.SECONDS;

import com.crio.warmup.stock.dto.AnnualizedReturn;
import com.crio.warmup.stock.dto.Candle;
import com.crio.warmup.stock.dto.PortfolioTrade;
import com.crio.warmup.stock.dto.TiingoCandle;
import com.crio.warmup.stock.quotes.StockQuotesService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import org.springframework.web.client.RestTemplate;

public class PortfolioManagerImpl implements PortfolioManager {


  StockQuotesService stockQuotesService;


  private RestTemplate restTemplate;

  public PortfolioManagerImpl(StockQuotesService stockQuotesService) {
    this.stockQuotesService = stockQuotesService;
  }


  // Caution: Do not delete or modify the constructor, or else your build will break!
  // This is absolutely necessary for backward compatibility
  protected PortfolioManagerImpl(RestTemplate restTemplate, StockQuotesService stockQuotesService) {
    this.restTemplate = restTemplate;
    this.stockQuotesService=stockQuotesService;
  }


  //TODO: CRIO_TASK_MODULE_REFACTOR
  // 1. Now we want to convert our code into a module, so we will not call it from main anymore.
  //    Copy your code from Module#3 PortfolioManagerApplication#calculateAnnualizedReturn
  //    into #calculateAnnualizedReturn function here and ensure it follows the method signature.
  // 2. Logic to read Json file and convert them into Objects will not be required further as our
  //    clients will take care of it, going forward.

  // Note:
  // Make sure to exercise the tests inside PortfolioManagerTest using command below:
  // ./gradlew test --tests PortfolioManagerTest

  //CHECKSTYLE:OFF






  private Comparator<AnnualizedReturn> getComparator() {
    return Comparator.comparing(AnnualizedReturn::getAnnualizedReturn).reversed();
  }

  //CHECKSTYLE:OFF

  // TODO: CRIO_TASK_MODULE_REFACTOR
  //  Extract the logic to call Tiingo third-party APIs to a separate function.
  //  Remember to fill out the buildUri function and use that.


  public List<Candle> getStockQuote(String symbol, LocalDate from, LocalDate to)
      throws JsonProcessingException {
        return stockQuotesService.getStockQuote(symbol, from, to);
        
  }

  protected String buildUri(String symbol, LocalDate startDate, LocalDate endDate) {
    String token="7c2e998a1c32b8226c58bdcaf8f808c97afc3606";
       String uriTemplate = "https://api.tiingo.com/tiingo/daily/"+symbol+"/prices?"
            + "startDate="+startDate+"&endDate="+endDate+"&token="+token;
      return uriTemplate;
  }


  @Override
  public List<AnnualizedReturn> calculateAnnualizedReturn(List<PortfolioTrade> portfolioTrades, LocalDate endDate) throws JsonProcessingException {
    // TODO Auto-generated method stub
    List<AnnualizedReturn> annualizedReturns=new ArrayList<>();
    for(PortfolioTrade trade:portfolioTrades){
      List<Candle> candles=getStockQuote(trade.getSymbol(), trade.getPurchaseDate(), endDate);
      if(candles==null||candles.isEmpty()){
        continue;
      }
      Candle closingCandle=null;
      for(Candle candle:candles){
        if(!candle.getDate().isAfter(endDate)){
          closingCandle=candle;
        }
      }
      Candle openingCandle=null;
      for(Candle candle:candles){
        if(!candle.getDate().isBefore(trade.getPurchaseDate())){
          openingCandle=candle;
          break;
        }
      }
      if (closingCandle == null || openingCandle == null) {
        continue;
      }
      LocalDate actualEndDate=closingCandle.getDate();
      double buyPrice = openingCandle.getOpen();
      double sellPrice = closingCandle.getClose();
      AnnualizedReturn annualizedReturn = calculateAnnualizedReturns(actualEndDate, trade, buyPrice, sellPrice);
      annualizedReturns.add(annualizedReturn);
    }

    annualizedReturns.sort(getComparator());
    return annualizedReturns;
  }

  public static AnnualizedReturn calculateAnnualizedReturns(LocalDate endDate,
      PortfolioTrade trade, Double buyPrice, Double sellPrice) {
        Double totalReturns = (sellPrice-buyPrice)/buyPrice;
        long days=ChronoUnit.DAYS.between(trade.getPurchaseDate(), endDate);
        Double years=days/365.0;
        Double annualized_returns = Math.pow(1+totalReturns,1.0/years)-1;


      return new AnnualizedReturn(trade.getSymbol(), annualized_returns, totalReturns);
  }




  // ¶TODO: CRIO_TASK_MODULE_ADDITIONAL_REFACTOR
  //  Modify the function #getStockQuote and start delegating to calls to
  //  stockQuoteService provided via newly added constructor of the class.
  //  You also have a liberty to completely get rid of that function itself, however, make sure
  //  that you do not delete the #getStockQuote function.

}
