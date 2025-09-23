import helpingObjects.GooglePage;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.*;

public class GoogleParallelTest {

    private static final String GOOGLE_URL = "https://www.google.com";
    private static final Duration WAIT_TIMEOUT = Duration.ofSeconds(10);

    @Test
    public void searchInParallelBrowsers() throws InterruptedException {
        WebDriverManager.chromedriver().setup();

        List<String> searchTerms = Arrays.asList("wyden", "bitcoin", "ethereum");

        ExecutorService executor = Executors.newFixedThreadPool(searchTerms.size());

        List<? extends Future<?>> futures = searchTerms.stream()
                .map(term -> executor.submit(() -> runSearch(term)))
                .toList();

        for (Future<?> future : futures) {
            try {
                future.get();
            } catch (ExecutionException e) {
                e.printStackTrace();
            }
        }

        executor.shutdown();
    }

    private void runSearch(String query) {
        WebDriver driver = new ChromeDriver();
        try {
            GooglePage google = new GooglePage(driver, WAIT_TIMEOUT);
            google.open(GOOGLE_URL);
            google.acceptCookiesIfPresent();
            google.clickBodyButtonIfPresent();
            google.search(query);
            String header = google.getFirstResultHeader();
            System.out.println("Search term: " + query + " -> First result header: " + header);
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            driver.quit();
        }
    }
}
