package com.oursour.backend.config;

import com.oursour.backend.model.*;
import com.oursour.backend.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

@Configuration
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final IngredientRepository ingredientRepository;
    private final ProductRepository productRepository;
    private final RecipeRepository recipeRepository;
    private final SearchMetricRepository searchMetricRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserRepository userRepository,
                      IngredientRepository ingredientRepository,
                      ProductRepository productRepository,
                      RecipeRepository recipeRepository,
                      SearchMetricRepository searchMetricRepository,
                      PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.ingredientRepository = ingredientRepository;
        this.productRepository = productRepository;
        this.recipeRepository = recipeRepository;
        this.searchMetricRepository = searchMetricRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) return;

        User userConsumer = new User("cliente@oursour.cl", passwordEncoder.encode("123456"), "Juan Serna", Role.ROLE_CONSUMIDOR);
        User userAdmin = new User("admin@oursour.cl", passwordEncoder.encode("admin123"), "Administrador Our Sour", Role.ROLE_ADMIN);
        userRepository.saveAll(List.of(userConsumer, userAdmin));

        Product p1 = new Product("Our Sour Limón Clásico", "Mezcla artesanal de limón de pica, azúcar de caña y clara pasteurizada. Lista para preparar el sour perfecto.", 12990.0, 50, 1000, "https://images.unsplash.com/photo-1514362545857-3bc16c4c7d1b");
        Product p2 = new Product("Our Sour Maracuyá Exótico", "Pulpa 100% natural de maracuyá ecuatoriano con el balance cítrico característico de Our Sour.", 13990.0, 35, 1000, "https://images.unsplash.com/photo-1551024709-8f23befc6f87");
        Product p3 = new Product("Our Sour Jengibre & Menta", "Mezcla refrescante con extracto de jengibre fresco, hierbabuena y notas cítricas.", 14490.0, 25, 1000, "https://images.unsplash.com/photo-1546171753-97d7676e4602");
        Product p4 = new Product("Our Sour Berries Silvestres", "Infusión de arándanos, moras y frambuesas con limón sutil.", 13490.0, 30, 1000, "https://images.unsplash.com/photo-1556881286-fc6915169721");
        Product p5 = new Product("Set Coctelera Premium Boston", "Coctelera de acero inoxidable pulido, jigger doble graduado y colador de gusanillo profesional.", 24990.0, 15, null, "https://images.unsplash.com/photo-1574056067299-a11c5b576e69");
        productRepository.saveAll(List.of(p1, p2, p3, p4, p5));

        Ingredient ingPisco = ingredientRepository.save(new Ingredient("Pisco Chileno 40°", Category.DESTILADO, "oz", "Pisco de uva moscatel o Pedro Jiménez"));
        Ingredient ingGin = ingredientRepository.save(new Ingredient("Gin London Dry", Category.DESTILADO, "oz", "Gin clásico con notas de enebro"));
        Ingredient ingWhisky = ingredientRepository.save(new Ingredient("Whisky Bourbon", Category.DESTILADO, "oz", "Whisky añejado en roble"));
        Ingredient ingVodka = ingredientRepository.save(new Ingredient("Vodka Neutro", Category.DESTILADO, "oz", "Vodka destilado de grano neutro"));
        Ingredient ingRon = ingredientRepository.save(new Ingredient("Ron Blanco", Category.DESTILADO, "oz", "Ron caribeño liviano"));
        Ingredient ingTequila = ingredientRepository.save(new Ingredient("Tequila Blanco", Category.DESTILADO, "oz", "Tequila 100% de agave"));

        Ingredient ingLimon = ingredientRepository.save(new Ingredient("Limón Sutil / Pica", Category.FRUTA, "unidad", "Cítrico fresco recién exprimido"));
        Ingredient ingMenta = ingredientRepository.save(new Ingredient("Hojas de Menta Fresca", Category.FRUTA, "hojas", "Menta o hierbabuena aromática"));
        Ingredient ingFrutilla = ingredientRepository.save(new Ingredient("Frutillas Frescas", Category.FRUTA, "unidad", "Frutillas maduras trozadas"));
        Ingredient ingNaranja = ingredientRepository.save(new Ingredient("Rodaja de Naranja", Category.FRUTA, "rodaja", "Cítrico para aromatizar y decorar"));

        Ingredient ingTonica = ingredientRepository.save(new Ingredient("Agua Tónica", Category.MIXER, "ml", "Bebida gasificada con quinina"));
        Ingredient ingGingerBeer = ingredientRepository.save(new Ingredient("Ginger Beer", Category.MIXER, "ml", "Refresco artesanal de jengibre fermentado"));
        Ingredient ingSoda = ingredientRepository.save(new Ingredient("Soda / Sparkling Water", Category.MIXER, "ml", "Agua mineral con gas neutro"));
        Ingredient ingGoma = ingredientRepository.save(new Ingredient("Jarabe de Goma / Almíbar", Category.MIXER, "oz", "Endulzante para coctelería"));

        Ingredient ingOurSourLimon = ingredientRepository.save(new Ingredient("Our Sour Limón Clásico", Category.PRODUCTO_OUR_SOUR, "oz", "Base sour Our Sour lista"));
        Ingredient ingOurSourMaracuya = ingredientRepository.save(new Ingredient("Our Sour Maracuyá", Category.PRODUCTO_OUR_SOUR, "oz", "Base sour Our Sour Maracuyá"));
        Ingredient ingOurSourJengibre = ingredientRepository.save(new Ingredient("Our Sour Jengibre Menta", Category.PRODUCTO_OUR_SOUR, "oz", "Base sour Our Sour Jengibre & Menta"));
        Ingredient ingOurSourBerries = ingredientRepository.save(new Ingredient("Our Sour Berries", Category.PRODUCTO_OUR_SOUR, "oz", "Base sour Our Sour Berries"));

        Ingredient ingHielo = ingredientRepository.save(new Ingredient("Hielo en Cubos", Category.OTRO, "cubos", "Hielo macizo para coctelera"));
        Ingredient ingAngostura = ingredientRepository.save(new Ingredient("Amargo de Angostura", Category.OTRO, "gotas", "Gotas aromáticas tradicionales"));

        Recipe r1 = new Recipe(
                "Pisco Sour Tradicional",
                "El rey indiscutido de los cócteles chilenos, elevado con la mezcla artesanal equilibrada Our Sour.",
                "Fácil",
                3,
                "1. En una coctelera agregar 4 a 5 cubos de hielo macizo.\n2. Servir 2.5 oz de Pisco Chileno 40°.\n3. Agregar 3 oz de Our Sour Limón Clásico.\n4. Batir enérgicamente durante 15 segundos.\n5. Servir colado en copa flauta o vaso sour y terminar con 2 gotas de Amargo de Angostura.",
                p1.getId(),
                "https://images.unsplash.com/photo-1514362545857-3bc16c4c7d1b"
        );
        r1.addIngredient(new RecipeIngredient(ingPisco, 2.5, "oz", false));
        r1.addIngredient(new RecipeIngredient(ingOurSourLimon, 3.0, "oz", false));
        r1.addIngredient(new RecipeIngredient(ingHielo, 5.0, "cubos", false));
        r1.addIngredient(new RecipeIngredient(ingAngostura, 2.0, "gotas", true));
        recipeRepository.save(r1);

        Recipe r2 = new Recipe(
                "Gin Sour Botánico",
                "Fresco, aromático y elegante. La perfecta fusión entre las notas herbales del gin y la acidez perfecta Our Sour.",
                "Fácil",
                4,
                "1. Añadir 2 oz de Gin London Dry en la coctelera con hielo.\n2. Incorporar 2.5 oz de Our Sour Limón Clásico y unas hojas de menta fresca.\n3. Batir con fuerza durante 12 segundos.\n4. Servir con doble colado en copa coupé bien fría.",
                p1.getId(),
                "https://images.unsplash.com/photo-1551024709-8f23befc6f87"
        );
        r2.addIngredient(new RecipeIngredient(ingGin, 2.0, "oz", false));
        r2.addIngredient(new RecipeIngredient(ingOurSourLimon, 2.5, "oz", false));
        r2.addIngredient(new RecipeIngredient(ingMenta, 4.0, "hojas", false));
        r2.addIngredient(new RecipeIngredient(ingHielo, 4.0, "cubos", false));
        recipeRepository.save(r2);

        Recipe r3 = new Recipe(
                "Maracuyá Sour Exótico",
                "Una explosión tropical de dulzor y acidez cremosa que cautiva en cualquier celebración.",
                "Fácil",
                3,
                "1. Añadir en coctelera 2.5 oz de Pisco y 3.5 oz de Our Sour Maracuyá.\n2. Agregar hielo abundante.\n3. Agitar durante 15 segundos hasta obtener una espuma compacta y densa.\n4. Servir en vaso corto con un cubo de hielo.",
                p2.getId(),
                "https://images.unsplash.com/photo-1546171753-97d7676e4602"
        );
        r3.addIngredient(new RecipeIngredient(ingPisco, 2.5, "oz", false));
        r3.addIngredient(new RecipeIngredient(ingOurSourMaracuya, 3.5, "oz", false));
        r3.addIngredient(new RecipeIngredient(ingHielo, 5.0, "cubos", false));
        recipeRepository.save(r3);

        Recipe r4 = new Recipe(
                "Gin Tonic Clásico",
                "La bebida británica por excelencia: burbujas crujientes y perfume a corteza de cítricos.",
                "Fácil",
                2,
                "1. Llenar una copa balón con abundante hielo.\n2. Verter 2 oz de Gin London Dry.\n3. Completar lentamente con 200 ml de Agua Tónica fría.\n4. Aromatizar con una rodaja de limón sutil.",
                null,
                "https://images.unsplash.com/photo-1527661591475-527312dd65f5"
        );
        r4.addIngredient(new RecipeIngredient(ingGin, 2.0, "oz", false));
        r4.addIngredient(new RecipeIngredient(ingTonica, 200.0, "ml", false));
        r4.addIngredient(new RecipeIngredient(ingLimon, 1.0, "rodaja", false));
        r4.addIngredient(new RecipeIngredient(ingHielo, 6.0, "cubos", false));
        recipeRepository.save(r4);

        Recipe r5 = new Recipe(
                "Mojito Tradicional",
                "Refrescante combinación caribeña de ron blanco, menta machacada y efervescencia.",
                "Media",
                5,
                "1. En vaso largo macerar suavemente 8 hojas de menta con limón sutil y 1 oz de jarabe de goma.\n2. Llenar el vaso de hielo picado.\n3. Agregar 2 oz de Ron Blanco y completar con Soda.\n4. Revolver con cuchara de bar y decorar con rama de menta.",
                null,
                "https://images.unsplash.com/photo-1551538827-9c037cb4f32a"
        );
        r5.addIngredient(new RecipeIngredient(ingRon, 2.0, "oz", false));
        r5.addIngredient(new RecipeIngredient(ingMenta, 8.0, "hojas", false));
        r5.addIngredient(new RecipeIngredient(ingLimon, 1.0, "unidad", false));
        r5.addIngredient(new RecipeIngredient(ingSoda, 150.0, "ml", false));
        r5.addIngredient(new RecipeIngredient(ingGoma, 1.0, "oz", false));
        r5.addIngredient(new RecipeIngredient(ingHielo, 5.0, "cubos", false));
        recipeRepository.save(r5);

        Recipe r6 = new Recipe(
                "Moscow Mule Clásico",
                "El legendario cóctel servido en jarro de cobre, especiado con jengibre picante y cítrico.",
                "Fácil",
                3,
                "1. Llenar el jarro de cobre con hielo.\n2. Servir 2 oz de Vodka Neutro y 1/2 oz de jugo de limón.\n3. Rellenar con Ginger Beer bien helada.\n4. Decorar con una rodaja de limón y hojas de menta.",
                null,
                "https://images.unsplash.com/photo-1541544741938-0af808871cc0"
        );
        r6.addIngredient(new RecipeIngredient(ingVodka, 2.0, "oz", false));
        r6.addIngredient(new RecipeIngredient(ingGingerBeer, 180.0, "ml", false));
        r6.addIngredient(new RecipeIngredient(ingLimon, 0.5, "unidad", false));
        r6.addIngredient(new RecipeIngredient(ingMenta, 3.0, "hojas", true));
        r6.addIngredient(new RecipeIngredient(ingHielo, 5.0, "cubos", false));
        recipeRepository.save(r6);

        searchMetricRepository.save(new SearchMetric("Gin London Dry", "INGREDIENT", 42L));
        searchMetricRepository.save(new SearchMetric("Limón Sutil / Pica", "INGREDIENT", 58L));
        searchMetricRepository.save(new SearchMetric("Our Sour Limón Clásico", "INGREDIENT", 64L));
        searchMetricRepository.save(new SearchMetric("Pisco Chileno 40°", "INGREDIENT", 71L));
        searchMetricRepository.save(new SearchMetric("Pisco Sour Tradicional", "RECIPE", 89L));
        searchMetricRepository.save(new SearchMetric("Maracuyá Sour Exótico", "RECIPE", 53L));
    }
}
