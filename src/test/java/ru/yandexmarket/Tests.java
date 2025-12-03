package ru.yandexmarket;

import io.qameta.allure.Feature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import pages.YandexMarket;
import java.util.List;

import static com.codeborne.selenide.Selenide.open;
import static helpers.Properties.*;

public class Tests extends BaseTests {

    @Feature("Проверка каталога яндекс маркета")
    @DisplayName("Проверка каталога по заданным параметрам: ")
    @ParameterizedTest(name = "{displayName}: {arguments}")
    @MethodSource("helpers.DataProvider#providerYMtestCatalog")
    public void checkYandexMarketCatalogSearch(String category, String subcategory, List<String> brands, List<String> subbrands) {
        open(testProperties.yandexMarketUrl(), YandexMarket.class)
                .openCatalog()
                .chooseCategory(category)
                .chooseSubcategory(subcategory)
                .setFilterBrands(brands)
                .checkThatProductsOnPageBelongTo(brands, subbrands);
    }
}
