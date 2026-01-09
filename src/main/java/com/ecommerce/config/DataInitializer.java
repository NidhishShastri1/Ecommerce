package com.ecommerce.config;

import com.ecommerce.admin.repository.AdminRepository;
import com.ecommerce.product.entity.Category;
import com.ecommerce.product.entity.Product;
import com.ecommerce.product.entity.ProductImage;
import com.ecommerce.product.repository.CategoryRepository;
import com.ecommerce.product.repository.ProductRepository;
import com.ecommerce.user.entity.Role;
import com.ecommerce.user.entity.User;
import com.ecommerce.user.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initData(
            UserRepository userRepository,
            AdminRepository adminRepository,
            CategoryRepository categoryRepository,
            ProductRepository productRepository,
            PasswordEncoder passwordEncoder) {
        return args -> {
            // Create default admin
            if (adminRepository.count() == 0) {
                com.ecommerce.admin.entity.Admin admin = com.ecommerce.admin.entity.Admin.builder()
                        .username("admin")
                        .password(passwordEncoder.encode("admin123"))
                        .role("ADMIN")
                        .build();
                adminRepository.save(admin);
                System.out.println("✅ Default admin created: admin / admin123");
            }

            // Create test user
            if (userRepository.count() == 0) {
                User user = User.builder()
                        .name("Test User")
                        .mobileNumber("9876543210")
                        .role(Role.USER)
                        .isActive(true)
                        .build();
                userRepository.save(user);
                System.out.println("✅ Test user created: 9876543210");
            }

            // Create categories
            if (categoryRepository.count() == 0) {
                System.out.println("📦 Creating sample categories...");

                Category electronics = categoryRepository.save(Category.builder()
                        .name("Electronics")
                        .isActive(true)
                        .build());

                Category fashion = categoryRepository.save(Category.builder()
                        .name("Fashion")
                        .isActive(true)
                        .build());

                Category homeKitchen = categoryRepository.save(Category.builder()
                        .name("Home & Kitchen")
                        .isActive(true)
                        .build());

                Category sports = categoryRepository.save(Category.builder()
                        .name("Sports & Outdoors")
                        .isActive(true)
                        .build());

                Category books = categoryRepository.save(Category.builder()
                        .name("Books")
                        .isActive(true)
                        .build());

                // Sub-categories
                Category phones = categoryRepository.save(Category.builder()
                        .name("Smartphones")
                        .parentCategory(electronics)
                        .isActive(true)
                        .build());

                Category laptops = categoryRepository.save(Category.builder()
                        .name("Laptops")
                        .parentCategory(electronics)
                        .isActive(true)
                        .build());

                Category mensFashion = categoryRepository.save(Category.builder()
                        .name("Men's Clothing")
                        .parentCategory(fashion)
                        .isActive(true)
                        .build());

                Category womensFashion = categoryRepository.save(Category.builder()
                        .name("Women's Clothing")
                        .parentCategory(fashion)
                        .isActive(true)
                        .build());

                System.out.println("✅ Created 9 categories");

                // Create products
                if (productRepository.count() == 0) {
                    System.out.println("📦 Creating sample products...");

                    // Electronics - Smartphones
                    createProductWithImage(productRepository, Product.builder()
                            .name("iPhone 15 Pro Max")
                            .description(
                                    "The most powerful iPhone ever. Features A17 Pro chip, titanium design, and advanced camera system with 5x optical zoom.")
                            .price(new BigDecimal("1199.99"))
                            .discountPrice(new BigDecimal("1099.99"))
                            .sku("IPHONE-15PM-256")
                            .stockQuantity(50)
                            .category(phones)
                            .isActive(true)
                            .build(),
                            "https://images.unsplash.com/photo-1695048133142-1a20484d2569?w=800");

                    createProductWithImage(productRepository, Product.builder()
                            .name("Samsung Galaxy S24 Ultra")
                            .description(
                                    "Ultimate Android experience with S Pen, 200MP camera, and Snapdragon 8 Gen 3 processor.")
                            .price(new BigDecimal("1299.99"))
                            .discountPrice(new BigDecimal("1199.99"))
                            .sku("SAMSUNG-S24U-256")
                            .stockQuantity(35)
                            .category(phones)
                            .isActive(true)
                            .build(),
                            "https://images.unsplash.com/photo-1610945265064-0e34e5519bbf?w=800");

                    createProductWithImage(productRepository, Product.builder()
                            .name("Google Pixel 8 Pro")
                            .description(
                                    "Pure Android experience with AI-powered camera features and 7 years of updates.")
                            .price(new BigDecimal("999.00"))
                            .discountPrice(new BigDecimal("899.00"))
                            .sku("PIXEL-8PRO-128")
                            .stockQuantity(25)
                            .category(phones)
                            .isActive(true)
                            .build(),
                            "https://images.unsplash.com/photo-1598327105666-5b89351aff97?w=800");

                    // Electronics - Laptops
                    createProductWithImage(productRepository, Product.builder()
                            .name("MacBook Pro 16\" M3 Max")
                            .description(
                                    "Supercharged for pros. M3 Max chip delivers exceptional performance for demanding workflows.")
                            .price(new BigDecimal("3499.00"))
                            .discountPrice(new BigDecimal("3299.00"))
                            .sku("MBP-16-M3MAX")
                            .stockQuantity(15)
                            .category(laptops)
                            .isActive(true)
                            .build(),
                            "https://images.unsplash.com/photo-1517336714731-489689fd1ca8?w=800");

                    createProductWithImage(productRepository, Product.builder()
                            .name("Dell XPS 15")
                            .description("Stunning 15.6\" OLED display, Intel Core i9, 32GB RAM. Perfect for creators.")
                            .price(new BigDecimal("1899.99"))
                            .discountPrice(new BigDecimal("1699.99"))
                            .sku("DELL-XPS15-I9")
                            .stockQuantity(20)
                            .category(laptops)
                            .isActive(true)
                            .build(),
                            "https://images.unsplash.com/photo-1593642632559-0c6d3fc62b89?w=800");

                    // Fashion - Men's
                    createProductWithImage(productRepository, Product.builder()
                            .name("Premium Cotton Oxford Shirt")
                            .description(
                                    "Classic fit oxford shirt made from 100% premium cotton. Perfect for office or casual wear.")
                            .price(new BigDecimal("79.99"))
                            .discountPrice(new BigDecimal("59.99"))
                            .sku("SHIRT-OXF-BLU-M")
                            .stockQuantity(100)
                            .category(mensFashion)
                            .isActive(true)
                            .build(),
                            "https://images.unsplash.com/photo-1596755094514-f87e34085b2c?w=800");

                    createProductWithImage(productRepository, Product.builder()
                            .name("Slim Fit Chino Pants")
                            .description(
                                    "Comfortable stretch chinos with a modern slim fit. Available in multiple colors.")
                            .price(new BigDecimal("89.99"))
                            .discountPrice(new BigDecimal("69.99"))
                            .sku("CHINO-SLM-BEG-32")
                            .stockQuantity(75)
                            .category(mensFashion)
                            .isActive(true)
                            .build(),
                            "https://images.unsplash.com/photo-1473966968600-fa801b869a1a?w=800");

                    // Fashion - Women's
                    createProductWithImage(productRepository, Product.builder()
                            .name("Floral Summer Dress")
                            .description(
                                    "Beautiful floral print midi dress perfect for summer. Lightweight and breathable fabric.")
                            .price(new BigDecimal("129.99"))
                            .discountPrice(new BigDecimal("99.99"))
                            .sku("DRESS-FLR-SM")
                            .stockQuantity(60)
                            .category(womensFashion)
                            .isActive(true)
                            .build(),
                            "https://images.unsplash.com/photo-1572804013309-59a88b7e92f1?w=800");

                    createProductWithImage(productRepository, Product.builder()
                            .name("Designer Leather Handbag")
                            .description(
                                    "Elegant genuine leather handbag with gold hardware. Spacious interior with multiple compartments.")
                            .price(new BigDecimal("299.99"))
                            .discountPrice(new BigDecimal("249.99"))
                            .sku("BAG-LTH-BLK")
                            .stockQuantity(30)
                            .category(womensFashion)
                            .isActive(true)
                            .build(),
                            "https://images.unsplash.com/photo-1548036328-c9fa89d128fa?w=800");

                    // Home & Kitchen
                    createProductWithImage(productRepository, Product.builder()
                            .name("Smart Coffee Maker Pro")
                            .description(
                                    "WiFi-enabled coffee maker with app control. Programmable brewing and built-in grinder.")
                            .price(new BigDecimal("249.99"))
                            .discountPrice(new BigDecimal("199.99"))
                            .sku("COFFEE-SMART-01")
                            .stockQuantity(40)
                            .category(homeKitchen)
                            .isActive(true)
                            .build(),
                            "https://images.unsplash.com/photo-1495474472287-4d71bcdd2085?w=800");

                    createProductWithImage(productRepository, Product.builder()
                            .name("Luxury Bedding Set - King")
                            .description(
                                    "1000 thread count Egyptian cotton bedding set. Includes duvet cover, fitted sheet, and pillowcases.")
                            .price(new BigDecimal("399.99"))
                            .discountPrice(new BigDecimal("299.99"))
                            .sku("BED-LUX-KING")
                            .stockQuantity(25)
                            .category(homeKitchen)
                            .isActive(true)
                            .build(),
                            "https://images.unsplash.com/photo-1631049307264-da0ec9d70304?w=800");

                    // Sports
                    createProductWithImage(productRepository, Product.builder()
                            .name("Nike Air Zoom Running Shoes")
                            .description(
                                    "Lightweight running shoes with responsive cushioning and breathable mesh upper.")
                            .price(new BigDecimal("159.99"))
                            .discountPrice(new BigDecimal("129.99"))
                            .sku("NIKE-RUN-BLK-10")
                            .stockQuantity(80)
                            .category(sports)
                            .isActive(true)
                            .build(),
                            "https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=800");

                    createProductWithImage(productRepository, Product.builder()
                            .name("Professional Yoga Mat")
                            .description(
                                    "Extra thick 6mm eco-friendly yoga mat with alignment lines. Non-slip surface.")
                            .price(new BigDecimal("79.99"))
                            .discountPrice(new BigDecimal("59.99"))
                            .sku("YOGA-MAT-PRO")
                            .stockQuantity(100)
                            .category(sports)
                            .isActive(true)
                            .build(),
                            "https://images.unsplash.com/photo-1601925260368-ae2f83cf8b7f?w=800");

                    // Books
                    createProductWithImage(productRepository, Product.builder()
                            .name("The Art of Programming")
                            .description(
                                    "Comprehensive guide to software development best practices. Perfect for beginners and professionals.")
                            .price(new BigDecimal("49.99"))
                            .discountPrice(new BigDecimal("39.99"))
                            .sku("BOOK-PROG-001")
                            .stockQuantity(200)
                            .category(books)
                            .isActive(true)
                            .build(),
                            "https://images.unsplash.com/photo-1532012197267-da84d127e765?w=800");

                    createProductWithImage(productRepository, Product.builder()
                            .name("Mindfulness for Beginners")
                            .description(
                                    "A practical guide to meditation and mindfulness. Start your journey to inner peace.")
                            .price(new BigDecimal("24.99"))
                            .discountPrice(new BigDecimal("19.99"))
                            .sku("BOOK-MIND-001")
                            .stockQuantity(150)
                            .category(books)
                            .isActive(true)
                            .build(),
                            "https://images.unsplash.com/photo-1544947950-fa07a98d237f?w=800");

                    System.out.println("✅ Created 15 sample products");
                }
            }
        };
    }

    private void createProductWithImage(ProductRepository productRepository, Product product, String imageUrl) {
        ProductImage image = ProductImage.builder()
                .imageUrl(imageUrl)
                .product(product)
                .build();
        product.getImages().add(image);
        productRepository.save(product);
    }
}
