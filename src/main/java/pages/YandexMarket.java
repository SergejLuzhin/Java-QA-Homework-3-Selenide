package pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import java.util.List;

import static com.codeborne.selenide.Selenide.*;
import static helpers.Properties.*;
import static org.openqa.selenium.support.ui.ExpectedConditions.visibilityOfElementLocated;

public class YandexMarket {

    @Step("Открываем каталог на Яндекс Маркете")
    public YandexMarket openCatalog() {
        $x(xpathProperties.ymCatalogButtonXpath()).click();
        return this;
    }

    @Step("Наводимся на категорию {category} в каталоге")
    public YandexMarket chooseCategory (String category) {
        String xpath = xpathProperties.ymCatalogCategoryXpath().replace("*category*", category);
        $x(xpath).hover();
        return this;
    }

    @Step("Выбираем подктатегорию {subcategory}")
    public YandexMarket chooseSubcategory(String subcategory) {
        String xpath = xpathProperties.ymCatalogSubcategoryXpath().replace("*subcategory*", subcategory);
        $x(xpath).click();
        return this;
    }

    @Step("Устанавливаем фильтр минимальной цены в {minPrice} рублей")
    public YandexMarket setFilterPriceMin(int minPrice) {
        $x(xpathProperties.ymFilterPriceMinXpath())
                .setValue(Integer.toString(minPrice))
                .pressEnter();
        return this;
    }

    @Step("Устанавливаем фильтр максимальной цены в {maxPrice} рублей")
    public YandexMarket setFilterPriceMax(int maxPrice) {
        $x(xpathProperties.ymFilterPriceMaxXpath())
                .setValue(Integer.toString(maxPrice))
                .pressEnter();
        return this;
    }

    @Step("Выбираем бренды {brands} в фильтре")
    public YandexMarket setFilterBrands(List<String> brands) {
        for (String brand : brands) {
            String xpath = xpathProperties.ymFilterBrandXpath().replace("*brand*", brand);
            $x(xpath).click();
        }
        return this;
    }
}
