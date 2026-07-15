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


import java.io.File;
import java.util.*;
import java.util.stream.Collectors;

import static com.codeborne.selenide.Condition.visible;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;



public class OtcSearchTest {


    OtcPage page = new OtcPage();


    @BeforeAll
    static void setup(){

        Configuration.browser="chrome";
        Configuration.timeout=10000;

    }



    @Test
    void searchPrinterTest(){


        page.openSite();


        page.search(
                ConfigReader.get("search.text"),
                ConfigReader.get("search.city"),
                ConfigReader.get("search.capital")
        );


        assertTrue(
                page.getProducts()
                        .size()>0
        );


        List<Map<String,String>> page1Products =
                new ArrayList<>();

        collectProducts(page1Products);


        page.openSecondPage();


        List<Map<String,String>> page2Products =
                new ArrayList<>();

        collectProducts(page2Products);


        // проверка, что вторая страница действительно отличаетсяот первой
        List<String> page1Names = page1Products.stream()
                .map(p -> p.get("name"))
                .collect(Collectors.toList());

        List<String> page2Names = page2Products.stream()
                .map(p -> p.get("name"))
                .collect(Collectors.toList());

        assertNotEquals(
                page1Names,
                page2Names,
                "Товары на второй странице совпадают с первой — "
                        + "похоже, переход на страницу 2 не сработал"
        );


        List<Map<String,String>> result = new ArrayList<>();
        result.addAll(page1Products);
        result.addAll(page2Products);


        FileWriterUtil.write(result);


        // проверка, что файл действительно создан и не пустой
        File outputFile = new File("products.txt");

        assertTrue(
                outputFile.exists(),
                "Файл products.txt не был создан"
        );

        assertTrue(
                outputFile.length() > 0,
                "Файл products.txt пустой"
        );

        // проверка, что количество строк в файле 24
        List<String> fileLines;
        try {
            fileLines = java.nio.file.Files.readAllLines(outputFile.toPath());
        } catch (java.io.IOException e) {
            throw new RuntimeException("Не удалось прочитать products.txt для проверки", e);
        }

        assertEquals(
                result.size(),
                fileLines.size(),
                "Количество строк в файле не совпадает с количеством собранных товаров"
        );

        assertEquals(
                24,
                fileLines.size(),
                "Ожидалось 24 строки (по 12 товаров с каждой из двух страниц), "
                        + "а получилось " + fileLines.size()
        );

    }



    private void collectProducts(List<Map<String, String>> list) {

        // ждем пока весь список карточек не перестанет меняться между двумя прочтениями
        int maxAttempts = 5;

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {

            try {

                waitForProductsStable();

                List<Map<String, String>> collected = new ArrayList<>();

                List<SelenideElement> products = new ArrayList<>();
                for (SelenideElement product : page.getProducts()) {
                    products.add(product);
                }

                for (SelenideElement product : products) {

                    Map<String, String> item = new HashMap<>();

                    item.put("name", page.getProductName(product));
                    item.put("price", page.getProductPrice(product));

                    collected.add(item);
                }

                list.addAll(collected);
                return;

            } catch (StaleElementReferenceException | UIAssertionError e) {

                if (attempt == maxAttempts) {
                    throw new RuntimeException(
                            "Не удалось собрать данные о товарах: "
                                    + "страница постоянно перерисовывается",
                            e
                    );
                }
            }
        }
    }

    // читает названия карточек через page.getProducts() несколько раз подряд
    private void waitForProductsStable() {

        List<String> previous = currentProductNames();

        for (int i = 0; i < 5; i++) {

            List<String> current = currentProductNames();

            if (current.equals(previous)) {
                return;
            }

            previous = current;
        }
    }
    // собирает список всех товаров на странице
    private List<String> currentProductNames() {

        List<String> names = new ArrayList<>();

        for (SelenideElement product : page.getProducts()) {
            names.add(page.getProductName(product));
        }

        return names;
    }
}