package pages;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;

import java.util.List;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selectors.*;
import static com.codeborne.selenide.Selenide.*;

public class OtcPage {

    private final SelenideElement searchField =
            $("input[placeholder='Название товара']");

    // Выбор города
    private final SelenideElement cityField =
            $(".SeoRegionSelector-module__yZsavW__selector");

    // Кнопка "Найти"
    private final SelenideElement searchButton =
            $(byText("Найти"));

    public void openSite() {
        open("https://otc.ru/search/catalog/");
        searchField.shouldBe(visible);
    }

    public void search(String text, String city, String capital) {

        // открыть выбор региона
        cityField.shouldBe(visible).click();

        // выбрать Краснодар
        $(byText("г. " + city))
                .closest("label")
                .shouldBe(visible)
                .click();

        // убрать Москву
        $(byText("г. " + capital))
                .closest("label")
                .shouldBe(visible)
                .click();

        // кнопка "Применить"
        SelenideElement applyButton = $$("button")
                .findBy(text("Применить"));

        executeJavaScript("arguments[0].click();", applyButton);

        // дождаться закрытия окна
        $(".mantine-Modal-content")
                .should(disappear);

        // ввод товара
        searchField.shouldBe(visible)
                .setValue(text);

        // поиск
        searchButton.shouldBe(enabled)
                .click();
    }

    // Карточки товаров
    public ElementsCollection getProducts() {
        return $$("div[itemtype='http://schema.org/Product']");
    }

    // Название товара
    public String getProductName(SelenideElement product) {
        return product
                .$("a[itemprop='name']")
                .getText();
    }

    // Цена товара
    public String getProductPrice(SelenideElement product) {
        return product
                .$("[itemprop='price']")
                .getAttribute("content");
    }

    // Все названия товаров
    public List<String> getProductNames() {
        return $$("div[itemtype='http://schema.org/Product'] a[itemprop='name']")
                .texts();
    }

    // Все цены товаров
    public List<String> getProductPrices() {
        return $$("div[itemtype='http://schema.org/Product'] [itemprop='price']")
                .attributes("content");
    }

    // Получить общее количество страниц
    public int getTotalPages() {
        // Ищем последнюю страницу в пагинации
        ElementsCollection pageLinks = $$(".mantine-Pagination-control");

        // Находим последнюю цифру среди всех ссылок пагинации
        int maxPage = 1;
        for (SelenideElement link : pageLinks) {
            try {
                String text = link.getText().trim();
                if (text.matches("\\d+")) {
                    int pageNum = Integer.parseInt(text);
                    if (pageNum > maxPage) {
                        maxPage = pageNum;
                    }
                }
            } catch (Exception e) {
                // Игнорируем элементы без текста
            }
        }
        return maxPage;
    }

    // Переход на следующую страницу
    public void goToPage(int pageNumber) {
        // Найти кнопку с номером страницы
        SelenideElement pageLink = $$(".mantine-Pagination-control")
                .findBy(exactText(String.valueOf(pageNumber)));

        if (pageLink.exists()) {
            pageLink.shouldBe(visible).click();
            waitForPageLoad(pageNumber);
        } else {
            // Если кнопка с номером не найдена, возможно это кнопка с точками
            // Тогда ищем последнюю доступную страницу
            SelenideElement lastPageLink = $$(".mantine-Pagination-control")
                    .filterBy(matchText("\\d+"))
                    .last();

            if (lastPageLink.exists()) {
                lastPageLink.shouldBe(visible).click();
                waitForPageLoad(pageNumber);
            }
        }
    }

    // Ожидание загрузки страницы
    private void waitForPageLoad(int expectedPage) {
        // Ждем пока текущая страница не станет активной
        $(".mantine-Pagination-control[data-active='true']")
                .shouldHave(text(String.valueOf(expectedPage)));

        // Дополнительная задержка для React перерисовки
        sleep(1000);
    }

    // Проверка наличия следующей страницы
    public boolean hasNextPage() {
        // Проверяем есть ли активная страница и есть ли после нее еще страницы
        SelenideElement activePage = $(".mantine-Pagination-control[data-active='true']");
        if (!activePage.exists()) {
            return false;
        }

        int currentPage = Integer.parseInt(activePage.getText().trim());
        int totalPages = getTotalPages();

        return currentPage < totalPages;
    }

    // Получить текущий номер страницы
    public int getCurrentPage() {
        SelenideElement activePage = $(".mantine-Pagination-control[data-active='true']");
        if (activePage.exists()) {
            return Integer.parseInt(activePage.getText().trim());
        }
        return 1;
    }

    // Переход на следующую страницу (для обратной совместимости)
    public void openSecondPage() {
        goToPage(2);
    }
}