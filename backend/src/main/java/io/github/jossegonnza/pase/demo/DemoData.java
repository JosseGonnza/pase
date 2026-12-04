package io.github.jossegonnza.pase.demo;

import io.github.jossegonnza.pase.auth.UserAccount;
import io.github.jossegonnza.pase.auth.UserAccountRepository;
import io.github.jossegonnza.pase.costing.Allergen;
import io.github.jossegonnza.pase.costing.BaseUnit;
import io.github.jossegonnza.pase.costing.Category;
import io.github.jossegonnza.pase.costing.CategoryRepository;
import io.github.jossegonnza.pase.costing.Component;
import io.github.jossegonnza.pase.costing.Dish;
import io.github.jossegonnza.pase.costing.DishRecipeLine;
import io.github.jossegonnza.pase.costing.DishRepository;
import io.github.jossegonnza.pase.costing.Ingredient;
import io.github.jossegonnza.pase.costing.IngredientRepository;
import io.github.jossegonnza.pase.costing.Preparation;
import io.github.jossegonnza.pase.costing.PreparationRepository;
import io.github.jossegonnza.pase.costing.RecipeLine;
import io.github.jossegonnza.pase.restaurant.Restaurant;
import io.github.jossegonnza.pase.restaurant.RestaurantRepository;
import io.github.jossegonnza.pase.tenancy.TenantScope;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.util.List;

@org.springframework.stereotype.Component
@Profile("demo")
public class DemoData implements ApplicationRunner {

    private final RestaurantRepository restaurants;
    private final UserAccountRepository users;
    private final IngredientRepository ingredients;
    private final PreparationRepository preparations;
    private final CategoryRepository categories;
    private final DishRepository dishes;
    private final TenantScope tenantScope;
    private final PasswordEncoder passwords;
    private final String password;

    public DemoData(RestaurantRepository restaurants, UserAccountRepository users, IngredientRepository ingredients,
                    PreparationRepository preparations, CategoryRepository categories, DishRepository dishes,
                    TenantScope tenantScope, PasswordEncoder passwords,
                    @Value("${pase.demo.password}") String password) {
        this.restaurants = restaurants;
        this.users = users;
        this.ingredients = ingredients;
        this.preparations = preparations;
        this.categories = categories;
        this.dishes = dishes;
        this.tenantScope = tenantScope;
        this.passwords = passwords;
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments arguments) {
        if (restaurants.findBySlug("brunch-club").isPresent()) {
            return;
        }
        long brunchClub = restaurant("Brunch Club", "brunch-club", "30", "chef@brunch-club.example");
        tenantScope.inRestaurant(brunchClub, this::brunchClub);
        long menuHouse = restaurant("Menu House", "menu-house", "32", "cocina@menu-house.example");
        tenantScope.inRestaurant(menuHouse, this::menuHouse);
    }

    private long restaurant(String name, String slug, String targetFoodCost, String email) {
        Restaurant restaurant = restaurants.save(
                new Restaurant(name, slug, new BigDecimal("10"), new BigDecimal(targetFoodCost)));
        users.save(new UserAccount(restaurant.getId(), email, passwords.encode(password)));
        return restaurant.getId();
    }

    private Void brunchClub() {
        Ingredient bread = ingredient("Pan de masa madre", "🍞", BaseUnit.G, "Hogaza", "1", "1000", "5.00", "100",
                Allergen.GLUTEN);
        Ingredient glutenFreeBread = ingredient("Pan sin gluten", "🍞", BaseUnit.G, "Barra", "1", "500", "6.00",
                "100");
        Ingredient avocado = ingredient("Aguacate", "🥑", BaseUnit.G, "Caja", "1", "1000", "6.00", "60");
        Ingredient egg = ingredient("Huevo", "🥚", BaseUnit.UNIT, "Bandeja", "30", "1", "7.50", "100",
                Allergen.EGGS);
        Ingredient bacon = ingredient("Bacon", "🥓", BaseUnit.G, "Paquete", "1", "1000", "19.00", "100");
        Ingredient oil = ingredient("Aceite de girasol", "🌻", BaseUnit.ML, "Garrafa", "1", "5000", "12.50", "100");
        Ingredient tuna = ingredient("Atún en lata", "🐟", BaseUnit.G, "Lata", "1", "900", "9.00", "100",
                Allergen.FISH);
        Ingredient onion = ingredient("Cebolla roja", "🧅", BaseUnit.G, "Malla", "1", "1000", "2.00", "80");
        Ingredient cheddar = ingredient("Queso cheddar", "🧀", BaseUnit.G, "Bloque", "1", "1000", "14.00", "100",
                Allergen.MILK);
        Ingredient tomato = ingredient("Tomate", "🍅", BaseUnit.G, "Caja", "1", "5000", "12.50", "90");
        Ingredient salmon = ingredient("Salmón ahumado", "🐟", BaseUnit.G, "Sobre", "1", "500", "16.00", "100",
                Allergen.FISH);
        Ingredient creamCheese = ingredient("Queso crema", "🧀", BaseUnit.G, "Tarrina", "1", "1500", "9.75", "100",
                Allergen.MILK);
        Ingredient lemon = ingredient("Limón", "🍋", BaseUnit.G, "Malla", "1", "1000", "2.40", "45");
        Ingredient mustard = ingredient("Mostaza de Dijon", "🥫", BaseUnit.G, "Tarro", "1", "370", "3.20", "100",
                Allergen.MUSTARD);
        Ingredient rocket = ingredient("Rúcula", "🥬", BaseUnit.G, "Bolsa", "1", "500", "4.50", "85");

        Preparation mayonnaise = preparation("Mayonesa casera", "250",
                "Emulsionar el aceite poco a poco sobre el huevo, la mostaza y el limón.",
                new RecipeLine(oil, quantity("200")), new RecipeLine(egg, quantity("2")),
                new RecipeLine(lemon, quantity("10")), new RecipeLine(mustard, quantity("10")));
        Preparation tunaMix = preparation("Mezcla de atún", "500",
                "Escurrir el atún y mezclarlo con la mayonesa y la cebolla picada fina.",
                new RecipeLine(mayonnaise, quantity("100")), new RecipeLine(tuna, quantity("350")),
                new RecipeLine(onion, quantity("50")));

        Category toasts = category("Tostas", 0);
        Category sandwiches = category("Sándwiches", 1);
        Category salads = category("Ensaladas", 2);

        dish("Tosta de aguacate, huevo y bacon", "Aguacate machacado, huevo frito y bacon crujiente.", "12.10",
                toasts, true,
                fixedWithSubstitute(bread, "80", glutenFreeBread, "60"), line(avocado, "60"), line(egg, "1"),
                line(bacon, "50"));
        dish("Tosta de salmón y queso crema", "Salmón ahumado, queso crema y rúcula.", "13.50", toasts, true,
                fixedWithSubstitute(bread, "80", glutenFreeBread, "60"), line(creamCheese, "40"),
                line(salmon, "60"), line(rocket, "10"));
        dish("Tuna melt", "Mezcla de atún casera y cheddar fundido.", "9.90", sandwiches, true,
                fixedWithSubstitute(bread, "100", glutenFreeBread, "75"), line(tunaMix, "120"),
                line(cheddar, "30"));
        dish("Sándwich de bacon y huevo", "El clásico de la casa.", "4.40", sandwiches, true,
                fixedWithSubstitute(bread, "100", glutenFreeBread, "75"), line(bacon, "80"), line(egg, "1"));
        dish("Ensalada de tomate", "Tomate de temporada, cebolla roja y rúcula.", "8.80", salads, true,
                line(tomato, "250"), line(onion, "40"), line(rocket, "30"), line(oil, "15"));
        dish("Huevos benedictinos", "En pruebas.", "13.20", toasts, false);
        return null;
    }

    private Void menuHouse() {
        Ingredient lentils = ingredient("Lentejas pardinas", null, BaseUnit.G, "Saco", "1", "5000", "11.00", "100");
        Ingredient chorizo = ingredient("Chorizo", "🌭", BaseUnit.G, "Sarta", "1", "1000", "9.50", "100",
                Allergen.SULPHITES);
        Ingredient carrot = ingredient("Zanahoria", "🥕", BaseUnit.G, "Malla", "1", "1000", "1.20", "85");
        Ingredient onion = ingredient("Cebolla", "🧅", BaseUnit.G, "Malla", "1", "1000", "1.10", "85");
        Ingredient garlic = ingredient("Ajo", "🧄", BaseUnit.G, "Malla", "1", "1000", "4.00", "80");
        Ingredient paprika = ingredient("Pimentón", "🌶️", BaseUnit.G, "Lata", "1", "750", "6.90", "100");
        Ingredient potato = ingredient("Patata", "🥔", BaseUnit.G, "Saco", "1", "10000", "6.00", "80");
        Ingredient hake = ingredient("Merluza", "🐟", BaseUnit.G, "Pieza", "1", "1000", "11.50", "65",
                Allergen.FISH);
        Ingredient flour = ingredient("Harina de trigo", "🌾", BaseUnit.G, "Paquete", "1", "1000", "0.90", "100",
                Allergen.GLUTEN);
        Ingredient egg = ingredient("Huevo", "🥚", BaseUnit.UNIT, "Bandeja", "30", "1", "6.90", "100",
                Allergen.EGGS);
        Ingredient oliveOil = ingredient("Aceite de oliva", "🫒", BaseUnit.ML, "Garrafa", "1", "5000", "32.00",
                "100");
        Ingredient rice = ingredient("Arroz", "🍚", BaseUnit.G, "Paquete", "1", "1000", "1.60", "100");
        Ingredient milk = ingredient("Leche entera", "🥛", BaseUnit.ML, "Brik", "1", "1000", "0.95", "100",
                Allergen.MILK);
        Ingredient sugar = ingredient("Azúcar", "🍬", BaseUnit.G, "Paquete", "1", "1000", "1.10", "100");
        Ingredient cinnamon = ingredient("Canela en rama", "🌿", BaseUnit.G, "Bote", "1", "100", "2.50", "100");

        Preparation sofrito = preparation("Sofrito", "400", "Pochar la cebolla y el ajo, y añadir el pimentón.",
                new RecipeLine(onion, quantity("300")), new RecipeLine(garlic, quantity("20")),
                new RecipeLine(oliveOil, quantity("60")), new RecipeLine(paprika, quantity("5")));

        Category starters = category("Primeros", 0);
        Category mains = category("Segundos", 1);
        Category desserts = category("Postres", 2);

        dish("Lentejas estofadas", "Con chorizo y verduras.", "7.50", starters, true,
                line(lentils, "90"), line(chorizo, "40"), line(carrot, "30"), line(sofrito, "40"),
                line(potato, "60"));
        dish("Merluza a la romana", "Rebozada al momento.", "9.90", mains, true,
                line(hake, "180"), line(flour, "20"), line(egg, "1"), line(oliveOil, "40"));
        dish("Arroz con leche", "Receta de la abuela.", "4.40", desserts, true,
                line(rice, "40"), line(milk, "200"), line(sugar, "25"), line(cinnamon, "1"));
        return null;
    }

    private Ingredient ingredient(String name, String emoji, BaseUnit baseUnit, String format, String packCount,
                                  String packSize, String price, String yieldPercent, Allergen... allergens) {
        Ingredient ingredient = new Ingredient(name, baseUnit, quantity(packCount), quantity(packSize),
                quantity(price), quantity(yieldPercent));
        ingredient.describePurchaseFormat(format);
        if (emoji != null) {
            ingredient.chooseEmoji(emoji);
        }
        for (Allergen allergen : allergens) {
            ingredient.addAllergen(allergen);
        }
        return ingredients.save(ingredient);
    }

    private Preparation preparation(String name, String yieldQuantity, String method, RecipeLine... lines) {
        Preparation preparation = new Preparation(name, BaseUnit.G, quantity(yieldQuantity));
        preparation.describeMethod(method);
        preparation.replaceLines(List.of(lines));
        return preparations.save(preparation);
    }

    private Category category(String name, int position) {
        Category category = new Category(name);
        category.moveTo(position);
        return categories.save(category);
    }

    private void dish(String name, String description, String price, Category category, boolean published,
                      DishRecipeLine... lines) {
        Dish dish = new Dish(name, quantity(price));
        dish.describe(description);
        dish.setCategory(category);
        dish.replaceLines(List.of(lines));
        if (published) {
            dish.publish();
        }
        dishes.save(dish);
    }

    private static DishRecipeLine line(Component component, String quantity) {
        return new DishRecipeLine(component, quantity(quantity), null, null, null);
    }

    private static DishRecipeLine fixedWithSubstitute(Component component, String quantity, Component substitute,
                                                      String substituteQuantity) {
        return new DishRecipeLine(component, quantity(quantity), false, substitute, quantity(substituteQuantity));
    }

    private static BigDecimal quantity(String value) {
        return new BigDecimal(value);
    }
}
