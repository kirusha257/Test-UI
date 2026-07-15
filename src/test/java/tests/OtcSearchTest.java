package tests;

import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.SelenideElement;
import com.codeborne.selenide.ex.UIAssertionError;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.StaleElementReferenceException;
import pages.OtcPage;
import utils.ConfigReader;
import utils.FileWriterUtil;

import java.util.*;
import java.util.stream.Collectors;

import static com.codeborne.selenide.Condition.visible;
import static org.junit.jupiter.api.Assertions.*;

public class OtcSearchTest {

    OtcPage page = new OtcPage();

    @BeforeAll
    static void setup() {
        Configuration.browser = "chrome";
        Configuration.timeout = 10000;
    }

    @Test
    void searchPrinterTest() {
        page.openSite();

        page.search(
                ConfigReader.get("search.text"),
                ConfigReader.get("search.city"),
                ConfigReader.get("search.capital")
        );

        assertTrue(page.getProducts().size() > 0);

        // Собираем товары со всех страниц
        List<Map<String, String>> allProducts = new ArrayList<>();

        // Получаем общее количество страниц
        int totalPages = page.getTotalPages();
        System.out.println("Всего страниц: " + totalPages);

        // Собираем товары с каждой страницы
        for (int currentPage = 1; currentPage <= totalPages; currentPage++) {
            System.out.println("Сбор товаров со страницы " + currentPage + " из " + totalPages);

            // Если это не первая страница, переходим на нужную
            if (currentPage > 1) {
                page.goToPage(currentPage);
            }

            // Собираем товары с текущей страницы
            List<Map<String, String>> pageProducts = new ArrayList<>();
            collectProducts(pageProducts);
            allProducts.addAll(pageProducts);

            System.out.println("Собрано товаров со страницы " + currentPage + ": " + pageProducts.size());
        }

        // Проверяем, что собрали хотя бы один товар
        assertTrue(allProducts.size() > 0, "Не удалось собрать товары");
        System.out.println("Всего собрано товаров: " + allProducts.size());

        // Сохраняем результаты
        FileWriterUtil.write(allProducts);
    }

    // Альтернативная версия с более надежной пагинацией
    @Test
    void searchPrinterTestWithNextButton() {
        page.openSite();

        page.search(
                ConfigReader.get("search.text"),
                ConfigReader.get("search.city"),
                ConfigReader.get("search.capital")
        );

        assertTrue(page.getProducts().size() > 0);

        List<Map<String, String>> allProducts = new ArrayList<>();
        int pageCounter = 1;

        do {
            System.out.println("Сбор товаров со страницы " + pageCounter);

            // Собираем товары с текущей страницы
            List<Map<String, String>> pageProducts = new ArrayList<>();
            collectProducts(pageProducts);
            allProducts.addAll(pageProducts);

            System.out.println("Собрано товаров: " + pageProducts.size());

            // Проверяем наличие следующей страницы
            if (page.hasNextPage()) {
                // Переходим на следующую страницу
                int currentPage = page.getCurrentPage();
                page.goToPage(currentPage + 1);
                pageCounter++;
            } else {
                break;
            }

        } while (pageCounter < 100); // Защита от бесконечного цикла

        // Проверяем, что собрали хотя бы один товар
        assertTrue(allProducts.size() > 0, "Не удалось собрать товары");
        System.out.println("Всего собрано товаров с " + pageCounter + " страниц: " + allProducts.size());

        // Сохраняем результаты
        FileWriterUtil.write(allProducts);
    }

    private void collectProducts(List<Map<String, String>> list) {
        int maxAttempts = 5;

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                List<Map<String, String>> collected = new ArrayList<>();

                // Копируем снимок элементов
                List<SelenideElement> products = new ArrayList<>();
                for (SelenideElement product : page.getProducts()) {
                    products.add(product);
                }

                for (SelenideElement product : products) {
                    Map<String, String> item = new HashMap<>();

                    String name = page.getProductName(product);
                    String price = page.getProductPrice(product);

                    // Пропускаем пустые или некорректные записи
                    if (name != null && !name.trim().isEmpty() &&
                            price != null && !price.trim().isEmpty()) {
                        item.put("name", name.trim());
                        item.put("price", price.trim());
                        collected.add(item);
                    }
                }

                list.addAll(collected);
                return; // успешно собрали — выходим

            } catch (StaleElementReferenceException | UIAssertionError e) {
                if (attempt == maxAttempts) {
                    throw new RuntimeException(
                            "Не удалось собрать данные о товарах: "
                                    + "страница постоянно перерисовывается",
                            e
                    );
                }
                // иначе просто пробуем ещё раз со свежим снимком
                try {
                    Thread.sleep(500); // небольшая пауза перед повторной попыткой
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                }
            }
        }
    }
}