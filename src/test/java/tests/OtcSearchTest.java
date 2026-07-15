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

import static com.codeborne.selenide.Condition.visible;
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


        List<Map<String,String>> result =
                new ArrayList<>();


        collectProducts(result);



        page.openSecondPage();


        collectProducts(result);



        FileWriterUtil.write(result);


    }



    private void collectProducts(List<Map<String, String>> list) {

        // Сайт продолжает перерисовывать список товаров (React)
        // ещё какое-то время после того, как страница выглядит
        // загруженной (подгрузка картинок/цен). Из-за этого снимок
        // элементов, снятый в начале сбора, может "протухнуть"
        // (StaleElementReferenceException) прямо посреди чтения.
        // Поэтому весь сбор оборачиваем в повторные попытки: если
        // страница перерисовалась во время чтения — просто берём
        // свежий снимок и пробуем ещё раз.
        int maxAttempts = 5;

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {

            try {

                List<Map<String, String>> collected = new ArrayList<>();

                // ElementsCollection реализует только
                // Iterable<SelenideElement> (не List), поэтому
                // копируем снимок через for-each.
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
            }
        }
    }
}