package pages;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;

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

    // Карточки товаров.
    // Используем стандартную микроразметку schema.org/Product, а не хэшированные
    // CSS-классы Mantine (они генерируются при сборке и могут меняться между
    // релизами сайта), поэтому такой локатор устойчивее.
    public ElementsCollection getProducts() {
        return $$("div[itemtype='http://schema.org/Product']");
    }

    // Название товара — ищем ссылку с itemprop='name' внутри карточки
    public String getProductName(SelenideElement product) {
        return product
                .$("a[itemprop='name']")
                .getText();
    }

    // Цена товара — читаем атрибут content у элемента с itemprop='price'.
    // Там уже лежит "чистое" число (например, "9600"), без "₽" и пробелов,
    // поэтому дополнительный парсинг текста не нужен.
    public String getProductPrice(SelenideElement product) {
        return product
                .$("[itemprop='price']")
                .getAttribute("content");
    }

    // Переход на вторую страницу
    public void openSecondPage() {

        $$("a")
                .findBy(text("2"))
                .shouldBe(visible)
                .click();
    }
}