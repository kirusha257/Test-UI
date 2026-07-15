package pages;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selectors.*;
import static com.codeborne.selenide.Selenide.*;

public class OtcPage {

    private final SelenideElement searchField =
            $("input[placeholder='Название товара']");

    private final SelenideElement cityField =
            $(".SeoRegionSelector-module__yZsavW__selector");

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

        // ожидание закрытия окна
        $(".mantine-Modal-content")
                .should(disappear);

        // ввод товара
        searchField.shouldBe(visible)
                .setValue(text);

        // кнопка "Найти"
        searchButton.shouldBe(enabled)
                .click();
    }

    public ElementsCollection getProducts() {
        return $$("div[itemtype='http://schema.org/Product']");
    }

    public String getProductName(SelenideElement product) {
        return product
                .$("a[itemprop='name']")
                .getText();
    }

    public String getProductPrice(SelenideElement product) {
        return product
                .$("[itemprop='price']")
                .getAttribute("content");
    }

    // переход на вторую страницу
    public void openSecondPage() {

        // запоминание первого товара на первой странице
        String firstProductBeforeClick =
                getProducts().first()
                        .$("a[itemprop='name']")
                        .getText();

        $$(".mantine-Pagination-control")
                .findBy(exactText("2"))
                .shouldBe(visible)
                .click();

        // ожидание когда первый товар станет другим
        getProducts().first()
                .$("a[itemprop='name']")
                .shouldNotHave(exactText(firstProductBeforeClick));
    }
}