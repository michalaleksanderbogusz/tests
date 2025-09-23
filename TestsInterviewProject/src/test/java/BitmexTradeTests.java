import java.time.Instant;
import java.util.List;

import helpingObjects.Trade;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.core.AnyOf.anyOf;
import static org.junit.jupiter.api.Assertions.*;

public class BitmexTradeTests {

    @BeforeAll
    static void setup() {
        RestAssured.baseURI = "https://www.bitmex.com";
        RestAssured.basePath = "/api/v1";
    }

    @Test
    void shouldReturnEthTradesCorrectly() {
        List<Trade> trades = getTrades(5, true);

        assertFalse(trades.isEmpty());
        assertTrue(trades.size() <= 5);

        for (Trade t : trades) {
            assertEquals("ETHU25", t.symbol);
            assertNotNull(t.timestamp);
            assertNotNull(t.trdMatchID);
        }
    }

    @Test
    void reverseFalse_shouldTradesInProperOrder() {
        List<Trade> trades = getTrades(5, false);

        assertFalse(trades.isEmpty());
        assertTrue(trades.size() <= 5);

        Instant first = Instant.parse(trades.get(0).timestamp);
        Instant last = Instant.parse(trades.get(trades.size() - 1).timestamp);

        assertFalse(first.isAfter(last));
    }

    @Test
    void countZero_shouldReturnEmptyList() {
        List<Trade> trades = getTrades(0, true);
        assertEquals(0, trades.size());
    }

    @Test
    void invalidSymbol_shouldReturnEmptyOrError() {
        List<Trade> trades =
                List.of(given()
                        .queryParam("symbol", "INVALID")
                        .queryParam("count", 5)
                        .queryParam("reverse", true)
                        .when()
                        .get("/trade")
                        .then()
                        .statusCode(anyOf(equalTo(200), equalTo(400), equalTo(404)))
                        .extract()
                        .as(Trade[].class));

        assertTrue(trades.isEmpty());
    }

    @Test
    void noParams_shouldUseDefault() {
        List<Trade> trades =
                List.of(given()
                        .queryParam("symbol", "ETH")
                        .queryParam("reverse", true)
                        .when()
                        .get("/trade")
                        .then()
                        .statusCode(200)
                        .extract()
                        .as(Trade[].class));

        assertFalse(trades.isEmpty());
        assertTrue(trades.size() <= 1000);
    }

    private List<Trade> getTrades(int count, boolean reverse) {
        return Arrays.asList(
                given()
                        .queryParam("symbol", "ETH")
                        .queryParam("count", count)
                        .queryParam("reverse", reverse)
                        .when()
                        .get("/trade")
                        .then()
                        .statusCode(200)
                        .contentType(ContentType.JSON)
                        .extract()
                        .as(Trade[].class)
        );
    }
}