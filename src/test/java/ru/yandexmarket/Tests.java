package ru.yandexmarket;

import org.junit.jupiter.api.Test;
import pages.YandexMarket;

import java.util.Arrays;

import static com.codeborne.selenide.Selenide.open;
import static helpers.Properties.*;

public class Tests {

    @Test
    public void checkYM() {
        open(testProperties.yandexMarketUrl(), YandexMarket.class)
                .openCatalog()
                .chooseCategory("Электроника")
                .chooseSubcategory("Мобильные телефоны")
                .setFilterBrands(Arrays.asList("Apple"));

    }
}
