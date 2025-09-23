package instrumentsSummary;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

public class BitmexWeeklySummary {

    private static final String BASE_URL = "https://www.bitmex.com/api/v1";
    private static final int PAGE_SIZE = 1000;
    private static final int MAX_RETRIES = 5;
    private static final long RETRY_DELAY_MS = 1000;

    @FunctionalInterface
    interface RequestSupplier {
        Response get() throws Exception;
    }

    public static void main(String[] args) throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule());

        // Download all instruments
        Response instrumentsResponse = executeWithRetry(() ->
                RestAssured.given().get(BASE_URL + "/instrument/active")
        );

        Instrument[] allInstruments = mapper.readValue(instrumentsResponse.asString(), Instrument[].class);

        // Choose top 10 according to volume
        List<Instrument> top10 = Arrays.stream(allInstruments)
                .sorted(Comparator.comparingDouble(Instrument::getVolume).reversed())
                .limit(10)
                .toList();

        // Timespan last week
        Instant weekAgo = Instant.now().minus(7, ChronoUnit.DAYS);

        for (Instrument instrument : top10) {
            String symbol = instrument.getSymbol();
            System.out.println("Instrument: " + symbol);

            List<TradeBucketed> allTrades = new ArrayList<>();
            Instant endTime = Instant.now();

            // Pagination – downloading of 1000 records at once
            while (endTime.isAfter(weekAgo)) {
                Instant finalEndTime = endTime;
                Response tradesResponse = executeWithRetry(() ->
                        RestAssured.given()
                                .queryParam("binSize", "1m")
                                .queryParam("partial", "false")
                                .queryParam("count", PAGE_SIZE)
                                .queryParam("reverse", "true")
                                .queryParam("symbol", symbol)
                                .queryParam("endTime", finalEndTime.toString())
                                .get(BASE_URL + "/trade/bucketed")
                );

                TradeBucketed[] tradesPage = mapper.readValue(tradesResponse.asString(), TradeBucketed[].class);
                if (tradesPage.length == 0) break;

                allTrades.addAll(Arrays.asList(tradesPage));

                // Set endTime to the oldest record minus 1ms
                endTime = Arrays.stream(tradesPage)
                        .map(TradeBucketed::getTimestamp)
                        .min(Instant::compareTo)
                        .orElse(weekAgo)
                        .minusMillis(1);

                if (!endTime.isAfter(weekAgo)) break;
            }

            if (allTrades.isEmpty()) {
                System.out.println("  Lack of data");
                continue;
            }

            // Aggregation per day and putting to the table
            Map<LocalDate, List<TradeBucketed>> tradesByDay = allTrades.stream()
                    .collect(Collectors.groupingBy(t -> t.getTimestamp().atZone(ZoneOffset.UTC).toLocalDate()));

            System.out.printf("%-12s | %-15s | %-15s | %-15s%n", "Date", "Volume Sum", "Average High", "Min Low");
            System.out.println("---------------------------------------------------------------");

            for (LocalDate date : tradesByDay.keySet().stream().sorted().toList()) {
                List<TradeBucketed> dayTrades = tradesByDay.get(date);

                double volumeSum = dayTrades.stream().mapToDouble(TradeBucketed::getVolume).sum();
                double avgHigh = dayTrades.stream().mapToDouble(TradeBucketed::getHigh).average().orElse(0);
                double minLow = dayTrades.stream().mapToDouble(TradeBucketed::getLow).min().orElse(0);

                System.out.printf("%-12s | %-15.2f | %-15.2f | %-15.2f%n",
                        date, volumeSum, avgHigh, minLow);
            }
            System.out.println("---------------------------------------------------------------");
        }
    }

    // Retry withing 429 code
    private static Response executeWithRetry(RequestSupplier request) throws Exception {
        int attempt = 0;
        while (true) {
            attempt++;
            Response response = request.get();
            if (response.getStatusCode() != 429) {
                return response;
            }
            if (attempt >= MAX_RETRIES) {
                throw new RuntimeException("Too many 429 responses, giving up.");
            }
            System.out.println("Rate limit hit, retrying in " + RETRY_DELAY_MS + "ms...");
            Thread.sleep(RETRY_DELAY_MS);
        }
    }

    // Mapping of the single instrument
    @JsonIgnoreProperties(ignoreUnknown = true)
    static class Instrument {
        private String symbol;
        private double volume;

        public String getSymbol() { return symbol; }
        public double getVolume() { return volume; }
    }

    // Mapping single bucket trade
    @JsonIgnoreProperties(ignoreUnknown = true)
    static class TradeBucketed {
        private double volume;
        private double high;
        private double low;
        private Instant timestamp;

        public double getVolume() { return volume; }
        public double getHigh() { return high; }
        public double getLow() { return low; }
        public Instant getTimestamp() { return timestamp; }
    }
}