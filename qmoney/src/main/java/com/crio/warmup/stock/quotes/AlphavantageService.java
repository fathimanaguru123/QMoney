package com.crio.warmup.stock.quotes;

import com.crio.warmup.stock.dto.AlphavantageCandle;
import com.crio.warmup.stock.dto.Candle;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import org.springframework.web.client.RestTemplate;

public class AlphavantageService implements StockQuotesService {

    private final RestTemplate restTemplate;

    private final ObjectMapper objectMapper;

    protected AlphavantageService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public List<Candle> getStockQuote(
            String symbol,
            LocalDate from,
            LocalDate to) throws JsonProcessingException {

        String url = buildUri(symbol);

        String response = restTemplate.getForObject(
            url, String.class);

        if (response == null || response.isEmpty()) {
            return Collections.emptyList();
        }

        JsonNode root = objectMapper.readTree(response);

        JsonNode timeSeries = root.get("Time Series (Daily)");

        if (timeSeries == null || !timeSeries.isObject()) {
            return Collections.emptyList();
        }

        List<Candle> candles = new ArrayList<>();

        Iterator<Map.Entry<String, JsonNode>> fields =
            timeSeries.fields();

        while (fields.hasNext()) {

            Map.Entry<String, JsonNode> entry = fields.next();

            LocalDate date = LocalDate.parse(entry.getKey());

            if (!date.isBefore(from) && !date.isAfter(to)) {

                AlphavantageCandle candle =
                    objectMapper.treeToValue(
                        entry.getValue(),
                        AlphavantageCandle.class);

                candle.setDate(date);

                candles.add(candle);
            }
        }

        candles.sort(Comparator.comparing(Candle::getDate));

        return candles;
    }

    protected String buildUri(String symbol) {

      String apiKey = "O9ZVDT4JBNLLSNR8";

        // String apiKey = System.getenv("ALPHAVANTAGE_API_KEY");

        // if (apiKey == null || apiKey.isEmpty()) {
        //     throw new IllegalStateException(
        //         "ALPHAVANTAGE_API_KEY environment variable is missing");
        // }

        return "https://www.alphavantage.co/query"
            + "?function=TIME_SERIES_DAILY"
            + "&symbol=" + symbol
            + "&outputsize=full"
            + "&apikey=" + apiKey;
    }
}