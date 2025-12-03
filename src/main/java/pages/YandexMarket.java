package pages;

import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.Selenide;
import helpers.AllureAssert;
import io.qameta.allure.Step;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static com.codeborne.selenide.Selenide.*;
import static helpers.Properties.*;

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

    @Step("Получаем названия всех товаров на странице")
    private List<String> getAllProductTitles() {
        Configuration.timeout = 500;

        List<String> titles = new ArrayList<>();
        int miniScrollStep = 500;
        int miniScrollsCount = 20;
        long timeoutMs = 60_000;
        long start = System.currentTimeMillis();
        int scrollCount = 0;

        while (System.currentTimeMillis() - start < timeoutMs) {
            // ------ 2. Получаем новые карточки ------
            List<String> newTitles = $$x(xpathProperties.ymCardsOnAllPagesXpath())
                    .stream()
                    .map(card -> card.$x(xpathProperties.ymCardTitleAddonXpath()).getText())
                    .filter(title -> !title.isEmpty())
                    .collect(Collectors.toList());

            // ------ 1. мини-скроллы внутри одного шага ------
            for (int j = 0; j < miniScrollsCount; j++) {
                Selenide.executeJavaScript("window.scrollBy(0, arguments[0]);", miniScrollStep);
                scrollCount++;
                System.out.println(scrollCount);
                Selenide.sleep(200); // ждём подгрузку контента
            }

            Selenide.sleep(1000);

            int before = titles.size();

            // Добавляем только уникальные названия
            newTitles.stream()
                    .filter(t -> !titles.contains(t))
                    .forEach(titles::add);

            int after = titles.size();

            // ------ 3. Проверяем, появились ли новые товары ------
           /* if (after == before) {
                // ничего нового → достигли конца
                System.out.println("QUIT CAUSE - NO NEW PRODUCTS");
                break;
            } */

            // ------ 4. Дополнительная проверка: в самом низу? ------
            Number offset = Selenide.executeJavaScript("return window.pageYOffset;");
            Number window = Selenide.executeJavaScript("return window.innerHeight;");
            Number height = Selenide.executeJavaScript("return document.body.scrollHeight;");

            if (offset.doubleValue() + window.doubleValue() >= height.doubleValue() - 50) {
                System.out.println("QUIT CAUSE - END OF PAGE");
                break;
            }
        }

        System.out.println("QUIT CAUSE - END OF SCROLLS");

        System.out.println("AMOUNT: " + titles.size());
        return titles;
    }

    @Step("Проверяем, что найденные товары соответсвуют фильтрам товаров {brands} и {subbrands}")
    public YandexMarket checkThatProductsOnPageBelongTo(List<String> brands, List<String> subbrands) {
        List<String> productTitlesOnPage = getAllProductTitles();
        List<String> wrongTitles = new ArrayList<>();

        List<String> combinedBrandsAndSubbrands = new ArrayList<>(brands);
        combinedBrandsAndSubbrands.addAll(subbrands);
        System.out.println(combinedBrandsAndSubbrands);

        for (String productTitle : productTitlesOnPage) {
            boolean containsBrand = combinedBrandsAndSubbrands.stream()
                    .map(String::toLowerCase)
                    .anyMatch(brand -> productTitle.toLowerCase().contains(brand));

            if (!containsBrand) {
                wrongTitles.add(productTitle);
            }
        }

        AllureAssert.assertTrue(wrongTitles.isEmpty(), "Были найдены товары не соответствующие заданным брендам: " + wrongTitles);

        return this;
    }

}
