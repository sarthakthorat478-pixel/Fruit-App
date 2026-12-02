package com.fruitshop.config;

import com.fruitshop.model.Category;
import com.fruitshop.model.Coupon;
import com.fruitshop.model.DiscountType;
import com.fruitshop.model.Fruit;
import com.fruitshop.model.FruitImage;
import com.fruitshop.model.Role;
import com.fruitshop.model.User;
import com.fruitshop.repository.CategoryRepository;
import com.fruitshop.repository.CouponRepository;
import com.fruitshop.repository.FruitRepository;
import com.fruitshop.repository.RoleRepository;
import com.fruitshop.repository.UserRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seed(RoleRepository roleRepository,
                           UserRepository userRepository,
                           CategoryRepository categoryRepository,
                           FruitRepository fruitRepository,
                           CouponRepository couponRepository,
                           PasswordEncoder passwordEncoder,
                           @Value("${app.seed.enabled:true}") boolean enabled,
                           @Value("${app.seed.admin-username}") String adminUsername,
                           @Value("${app.seed.admin-email}") String adminEmail,
                           @Value("${app.seed.admin-password}") String adminPassword,
                           @Value("${app.seed.user-username}") String userUsername,
                           @Value("${app.seed.user-email}") String userEmail,
                           @Value("${app.seed.user-password}") String userPassword) {
        return args -> {
            if (!enabled) {
                return;
            }

            Role adminRole = roleRepository.findByName("ADMIN").orElseGet(() -> roleRepository.save(new Role("ADMIN")));
            Role userRole = roleRepository.findByName("USER").orElseGet(() -> roleRepository.save(new Role("USER")));

            if (!userRepository.existsByUsername(adminUsername)) {
                User admin = new User();
                admin.setFullName("Shop Admin");
                admin.setUsername(adminUsername);
                admin.setEmail(adminEmail);
                admin.setMobile("+91-9000000001");
                admin.setPassword(passwordEncoder.encode(adminPassword));
                admin.setActive(true);
                admin.addRole(adminRole);
                admin.addRole(userRole);
                userRepository.save(admin);
            }

            if (!userRepository.existsByUsername(userUsername)) {
                User user = new User();
                user.setFullName("Demo Customer");
                user.setUsername(userUsername);
                user.setEmail(userEmail);
                user.setMobile("+91-9000000002");
                user.setPassword(passwordEncoder.encode(userPassword));
                user.setActive(true);
                user.addRole(userRole);
                userRepository.save(user);
            }

            // ----- Categories (idempotent: created once, reused if already present) -----
            String[][] catDefs = {
                    {"Citrus", "Zesty, vitamin-C rich citrus fruits"},
                    {"Berries", "Sweet and antioxidant-packed berries"},
                    {"Tropical", "Exotic fruits from tropical climates"},
                    {"Melons", "Refreshing, juicy melons"},
                    {"Pome & Stone", "Apples, pears, peaches and more"},
                    {"Exotic", "Rare and specialty fruits from around the world"},
            };
            Map<String, Category> cats = new LinkedHashMap<>();
            for (String[] d : catDefs) {
                Category c = categoryRepository.findByNameIgnoreCase(d[0])
                        .orElseGet(() -> categoryRepository.save(category(d[0], d[1])));
                cats.put(d[0], c);
            }

            // ----- Fruits (idempotent by name: only missing ones are inserted) -----
            record Seed(String name, String desc, String cat, String price, int stock, String origin,
                        boolean featured, boolean bestSeller, boolean seasonal, String image) {}
            // Image URLs are verified to actually depict the named fruit. Unsplash photos were
            // hand-checked; the rest use Wikimedia Commons (stable, correctly-named files).
            java.util.List<Seed> seeds = java.util.List.of(
                    // Pome & Stone
                    new Seed("Red Apples", "Crisp and sweet hand-picked red apples.", "Pome & Stone",
                            "120.00", 120, "India", true, true, false,
                            "https://images.unsplash.com/photo-1568702846914-96b305d2aaeb?w=600&q=80"),
                    new Seed("Green Apples", "Tart and crunchy Granny Smith apples.", "Pome & Stone",
                            "130.00", 80, "India", false, false, false,
                            "https://upload.wikimedia.org/wikipedia/commons/thumb/d/d7/Granny_smith_and_cross_section.jpg/960px-Granny_smith_and_cross_section.jpg"),
                    new Seed("Pears", "Sweet and juicy ripe pears.", "Pome & Stone",
                            "140.00", 55, "India", false, false, false,
                            "https://images.unsplash.com/photo-1615484477778-ca3b77940c25?w=600&q=80"),
                    new Seed("Peaches", "Soft, juicy summer peaches.", "Pome & Stone",
                            "180.00", 30, "India", false, false, true,
                            "https://images.unsplash.com/photo-1629828874514-c1e5103f3f0d?w=600&q=80"),
                    new Seed("Plums", "Sweet-tart juicy plums.", "Pome & Stone",
                            "160.00", 40, "India", false, false, true,
                            "https://upload.wikimedia.org/wikipedia/commons/thumb/e/ec/Plums_African_Rose_-_whole%2C_halved_and_slice.jpg/960px-Plums_African_Rose_-_whole%2C_halved_and_slice.jpg"),
                    new Seed("Cherries", "Plump, dark, sweet cherries.", "Pome & Stone",
                            "500.00", 20, "India", true, false, true,
                            "https://images.unsplash.com/photo-1559181567-c3190ca9959b?w=600&q=80"),
                    new Seed("Apricots", "Velvety golden apricots.", "Pome & Stone",
                            "200.00", 25, "India", false, false, true,
                            "https://upload.wikimedia.org/wikipedia/commons/thumb/2/2a/Apricot_and_cross_section.jpg/960px-Apricot_and_cross_section.jpg"),

                    // Citrus
                    new Seed("Navel Oranges", "Juicy seedless oranges packed with vitamin C.", "Citrus",
                            "90.00", 95, "India", false, true, false,
                            "https://images.unsplash.com/photo-1547514701-42782101795e?w=600&q=80"),
                    new Seed("Lemons", "Tart and zesty lemons.", "Citrus",
                            "70.00", 70, "India", false, false, false,
                            "https://images.unsplash.com/photo-1590502593747-42a996133562?w=600&q=80"),
                    new Seed("Sweet Lime (Mosambi)", "Refreshing, mildly sweet mosambi.", "Citrus",
                            "85.00", 75, "India", false, false, false,
                            "https://upload.wikimedia.org/wikipedia/commons/7/7a/%28Citrus_limetta%29_Mosambi_at_a_market_in_Seethammadhara.jpg"),
                    new Seed("Grapefruit", "Tangy, pink-fleshed grapefruit.", "Citrus",
                            "130.00", 45, "India", false, false, false,
                            "https://upload.wikimedia.org/wikipedia/commons/thumb/8/8c/Grapefruits_-_whole-halved-segments.jpg/960px-Grapefruits_-_whole-halved-segments.jpg"),
                    new Seed("Limes", "Small, intensely tangy limes.", "Citrus",
                            "75.00", 65, "India", false, false, false,
                            "https://upload.wikimedia.org/wikipedia/commons/thumb/2/24/Citrus_%C3%97_aurantiifolia_%28Christm.%29_Swingle_%2851906868474%29.jpg/960px-Citrus_%C3%97_aurantiifolia_%28Christm.%29_Swingle_%2851906868474%29.jpg"),

                    // Berries
                    new Seed("Strawberries", "Fresh, fragrant strawberries from local farms.", "Berries",
                            "250.00", 40, "India", true, false, true,
                            "https://images.unsplash.com/photo-1464965911861-746a04b4bca6?w=600&q=80"),
                    new Seed("Green Grapes", "Sweet seedless green grapes.", "Berries",
                            "110.00", 60, "India", false, false, false,
                            "https://images.unsplash.com/photo-1599819177626-b50f0d7d2b4d?w=600&q=80"),
                    new Seed("Black Grapes", "Deep-sweet black grapes.", "Berries",
                            "120.00", 55, "India", false, true, false,
                            "https://upload.wikimedia.org/wikipedia/commons/d/df/ConcordGrapes.jpg"),
                    new Seed("Blueberries", "Antioxidant-rich plump blueberries.", "Berries",
                            "400.00", 8, "USA", true, false, false,
                            "https://images.unsplash.com/photo-1498557850523-fd3d118b962e?w=600&q=80"),
                    new Seed("Raspberries", "Delicate, tart-sweet raspberries.", "Berries",
                            "450.00", 12, "USA", false, false, true,
                            "https://images.unsplash.com/photo-1577069861033-55d04cec4ef5?w=600&q=80"),
                    new Seed("Blackberries", "Juicy, glossy blackberries.", "Berries",
                            "420.00", 10, "USA", false, false, true,
                            "https://upload.wikimedia.org/wikipedia/commons/thumb/7/78/Ripe%2C_ripening%2C_and_green_blackberries.jpg/960px-Ripe%2C_ripening%2C_and_green_blackberries.jpg"),

                    // Tropical
                    new Seed("Bananas", "Naturally ripened Cavendish bananas, rich in potassium.", "Tropical",
                            "60.00", 90, "India", true, false, true,
                            "https://images.unsplash.com/photo-1571771894821-ce9b6c11b08e?w=600&q=80"),
                    new Seed("Alphonso Mangoes", "The king of fruits, rich and aromatic.", "Tropical",
                            "300.00", 35, "India", true, true, true,
                            "https://images.unsplash.com/photo-1605027990121-cbae9e0642df?w=600&q=80"),
                    new Seed("Pineapple", "Golden sweet pineapple, ready to eat.", "Tropical",
                            "80.00", 25, "India", false, false, false,
                            "https://images.unsplash.com/photo-1550258987-190a2d41a8ba?w=600&q=80"),
                    new Seed("Avocado", "Creamy Hass avocados.", "Tropical",
                            "150.00", 6, "Mexico", true, false, false,
                            "https://images.unsplash.com/photo-1523049673857-eb18f1d7b578?w=600&q=80"),
                    new Seed("Papaya", "Sweet, soft, vitamin-rich papaya.", "Tropical",
                            "50.00", 50, "India", false, false, false,
                            "https://upload.wikimedia.org/wikipedia/commons/0/09/Papaya_-_longitudinal_section.jpg"),
                    new Seed("Guava", "Crunchy, fragrant green guava.", "Tropical",
                            "70.00", 60, "India", false, true, true,
                            "https://images.unsplash.com/photo-1536511132770-e5058c7e8c46?w=600&q=80"),
                    new Seed("Coconut", "Fresh tender coconut.", "Tropical",
                            "45.00", 40, "India", false, false, false,
                            "https://upload.wikimedia.org/wikipedia/commons/5/50/Coconut_4.jpg"),
                    new Seed("Lychee", "Sweet, floral, juicy lychees.", "Tropical",
                            "220.00", 22, "India", false, false, true,
                            "https://upload.wikimedia.org/wikipedia/commons/thumb/4/46/Litchi_chinensis_fruits.JPG/960px-Litchi_chinensis_fruits.JPG"),
                    new Seed("Passion Fruit", "Aromatic, tangy passion fruit.", "Tropical",
                            "260.00", 18, "India", false, false, false,
                            "https://images.unsplash.com/photo-1604495772376-9657f0035eb5?w=600&q=80"),

                    // Melons
                    new Seed("Watermelon", "Refreshing seedless watermelon.", "Melons",
                            "40.00", 18, "India", false, true, false,
                            "https://images.unsplash.com/photo-1587049352846-4a222e784d38?w=600&q=80"),
                    new Seed("Muskmelon", "Sweet, fragrant cantaloupe muskmelon.", "Melons",
                            "55.00", 30, "India", false, false, true,
                            "https://upload.wikimedia.org/wikipedia/commons/4/4c/Cucumis_melo_var._reticulatus_%28photo_by_Scott_Bauer%29.jpg"),
                    new Seed("Honeydew Melon", "Mellow, sweet honeydew melon.", "Melons",
                            "60.00", 24, "India", false, false, true,
                            "https://images.unsplash.com/photo-1571575173700-afb9492e6a50?w=600&q=80"),

                    // Exotic
                    new Seed("Dragon Fruit", "Striking pink dragon fruit, mildly sweet.", "Exotic",
                            "280.00", 20, "Vietnam", true, false, false,
                            "https://upload.wikimedia.org/wikipedia/commons/thumb/4/43/Pitaya_cross_section_ed2.jpg/960px-Pitaya_cross_section_ed2.jpg"),
                    new Seed("Kiwi", "Tangy, emerald-green kiwi.", "Exotic",
                            "180.00", 35, "New Zealand", false, true, false,
                            "https://images.unsplash.com/photo-1585059895524-72359e06133a?w=600&q=80"),
                    new Seed("Pomegranate", "Ruby-red, juicy pomegranate arils.", "Exotic",
                            "150.00", 45, "India", true, true, false,
                            "https://upload.wikimedia.org/wikipedia/commons/thumb/6/6a/Pomegranate_Juice_%282019%29.jpg/960px-Pomegranate_Juice_%282019%29.jpg"),
                    new Seed("Fig (Anjeer)", "Soft, honey-sweet fresh figs.", "Exotic",
                            "320.00", 15, "India", false, false, true,
                            "https://images.unsplash.com/photo-1601379760883-1bb497c558f0?w=600&q=80"),
                    new Seed("Star Fruit", "Crisp, tangy star-shaped carambola.", "Exotic",
                            "240.00", 18, "India", false, false, false,
                            "https://upload.wikimedia.org/wikipedia/commons/thumb/6/62/Averrhoa_carambola_ARS_k5735-7.jpg/960px-Averrhoa_carambola_ARS_k5735-7.jpg")
            );
            for (Seed s : seeds) {
                Fruit existing = fruitRepository.findByNameIgnoreCase(s.name()).orElse(null);
                if (existing == null) {
                    fruitRepository.save(fruit(s.name(), s.desc(), cats.get(s.cat()), s.price(), s.stock(),
                            s.origin(), s.featured(), s.bestSeller(), s.seasonal(), s.image()));
                } else if (!s.image().equals(primaryImageUrl(existing))) {
                    // Correct the picture if it doesn't already match the verified image.
                    setPrimaryImage(existing, s.image());
                    fruitRepository.save(existing);
                }
            }

            if (couponRepository.count() == 0) {
                couponRepository.saveAll(java.util.List.of(
                        coupon("FRESH10", "10% off your order (max ₹100)", DiscountType.PERCENT,
                                "10", "199", "100", 0, true),
                        coupon("WELCOME50", "Flat ₹50 off on orders above ₹299", DiscountType.FLAT,
                                "50", "299", "0", 0, true)
                ));
            }
        };
    }

    private Category category(String name, String description) {
        Category c = new Category();
        c.setName(name);
        c.setDescription(description);
        c.setActive(true);
        return c;
    }

    private Fruit fruit(String name, String desc, Category category, String price, int stock,
                        String origin, boolean featured, boolean bestSeller, boolean seasonal, String imageUrl) {
        Fruit f = new Fruit();
        f.setName(name);
        f.setDescription(desc);
        f.setCategory(category);
        f.setPricePerKg(new BigDecimal(price));
        f.setStockQuantity(BigDecimal.valueOf(stock));
        f.setAvailableQuantity(BigDecimal.valueOf(stock));
        f.setOriginCountry(origin);
        f.setFeatured(featured);
        f.setBestSeller(bestSeller);
        f.setSeasonal(seasonal);
        f.setActive(true);
        f.addImage(new FruitImage(imageUrl, true));
        return f;
    }

    /** URL of the fruit's primary image (or first image), or null when it has none. */
    private String primaryImageUrl(Fruit f) {
        return f.getImages().stream()
                .filter(FruitImage::isPrimaryImage)
                .findFirst()
                .or(() -> f.getImages().stream().findFirst())
                .map(FruitImage::getImageUrl)
                .orElse(null);
    }

    /** Point the fruit's primary image at the given URL, in place (keeps existing rows). */
    private void setPrimaryImage(Fruit f, String url) {
        FruitImage primary = f.getImages().stream()
                .filter(FruitImage::isPrimaryImage)
                .findFirst()
                .orElse(f.getImages().isEmpty() ? null : f.getImages().get(0));
        if (primary == null) {
            f.addImage(new FruitImage(url, true));
        } else {
            primary.setImageUrl(url);
            primary.setPrimaryImage(true);
        }
    }

    private Coupon coupon(String code, String desc, DiscountType type, String value,
                          String minOrder, String maxDiscount, int usageLimit, boolean active) {
        Coupon c = new Coupon();
        c.setCode(code);
        c.setDescription(desc);
        c.setDiscountType(type);
        c.setDiscountValue(new BigDecimal(value));
        c.setMinOrderAmount(new BigDecimal(minOrder));
        c.setMaxDiscount(new BigDecimal(maxDiscount));
        c.setUsageLimit(usageLimit);
        c.setActive(active);
        c.setValidFrom(LocalDateTime.now().minusDays(1));
        c.setValidTo(LocalDateTime.now().plusYears(1));
        return c;
    }
}
