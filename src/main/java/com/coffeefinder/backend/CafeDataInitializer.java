package com.coffeefinder.backend;

import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class CafeDataInitializer implements CommandLineRunner {

    private final CafeRepository cafeRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final MenuItemRepository menuItemRepository;

    public CafeDataInitializer(CafeRepository cafeRepository, UserRepository userRepository,
                               PasswordEncoder passwordEncoder, MenuItemRepository menuItemRepository) {
        this.menuItemRepository = menuItemRepository;
        this.cafeRepository = cafeRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        // The owner role was removed: delete the old owner account (and its link on cafes) if it still exists
        userRepository.findByEmail("owner@cafe.com").ifPresent(userRepository::delete);
        for (Cafe old : cafeRepository.findAll()) {
            if ("owner@cafe.com".equals(old.ownerEmail)) {
                old.ownerEmail = null;
                cafeRepository.save(old);
            }
        }

        if (userRepository.count() == 0) {
            userRepository.save(new User("Admin User", "admin@cafe.com",
            passwordEncoder.encode(System.getenv().getOrDefault("ADMIN_PASSWORD", "admin123")), "ADMIN"));
            System.out.println("Seeded default users.");
        }

        if (cafeRepository.count() == 0) {
            cafeRepository.saveAll(starterCafes());
            System.out.println("Inserted fresh starter cafes (3 verified + 1 pending).");
        }

        List<Cafe> existing = cafeRepository.findAll();
        for (Cafe c : panaboCafes()) {
            boolean exists = existing.stream().anyMatch(x -> c.name.equals(x.name));
            if (!exists) {
                cafeRepository.save(c);
                System.out.println("Added cafe: " + c.name);
            }
        }

        if (menuItemRepository.count() == 0) {
            seedMenus();
        }
    }

    private void seedMenus() {
        for (Cafe c : cafeRepository.findAll()) {
            if ("Cafe De Panabo".equals(c.name)) {
                addItem(c, "Iced Americano", 95, "Coffee");
                addItem(c, "Caramel Latte", 130, "Coffee");
                addItem(c, "Blueberry Muffin", 85, "Pastry");
            } else if ("Brew & Bites".equals(c.name)) {
                addItem(c, "Cappuccino", 120, "Coffee");
                addItem(c, "Chicken Pesto Panini", 185, "Brunch");
            } else if ("Local Beans".equals(c.name)) {
                addItem(c, "Pour Over", 140, "Coffee");
                addItem(c, "Matcha Latte", 150, "Tea");
            }
        }
        System.out.println("Seeded demo menu items.");
    }

    private void addItem(Cafe cafe, String name, double price, String category) {
        MenuItem m = new MenuItem();
        m.cafeId = cafe.id;
        m.name = name;
        m.price = price;
        m.category = category;
        menuItemRepository.save(m);
    }

    private Cafe makeCafe(String name, boolean hasWifi, boolean hasOutlet, double lat, double lon, double rating, int reviews, String about,
                          String address, String phone, String openingHours) {
        Cafe c = new Cafe(name, lat, lon, hasWifi, hasOutlet,
            "https://images.unsplash.com/photo-1445116572660-236099ec97a0?w=400&q=80",
            rating, true, reviews, about);
        c.address = address;
        c.phone = phone;               // null when unknown
        c.openingHours = openingHours; // closing time as seen on Google Maps
        c.isVerified = true;
        return c;
    }

    // NEW: real cafes in Panabo
    // (name, hasWifi, hasOutlet, lat, lon, rating, reviews, about, address, phone, openingHours)
    private List<Cafe> panaboCafes() {
        return List.of(
            makeCafe("1998 Cafe", true, true, 7.30381, 125.67844, 3.0, 4,
                "Coffee shop in Brgy. San Francisco, Panabo. Dine-in and takeout.",
                "Door 7 Trica, Purok 3-A, Brgy. San Francisco, Panabo, Davao del Norte", null, "Closes 12 AM"),
            makeCafe("CN Cafe", false, false, 7.30506, 125.67594, 4.7, 19,
                "Coffee shop on Quirino St, Panabo. Dine-in and curbside pickup.",
                "Quirino St, Panabo, 8105 Davao del Norte", "0995 468 4675", "Closes 11 PM"),
            makeCafe("Christianitea Panabo", false, false, 7.29356, 125.67744, 4.0, 4,
                "Cafe at Silvia Square Bldg, Rizal St., Brgy. Gredu, Panabo.",
                "Unit 4, Silvia Square Bldg, Rizal St., Brgy. Gredu, Panabo, 8105 Davao del Norte", "0936 953 4665", "Closes 10 PM"),
            makeCafe("Freakspot Panabo", false, false, 7.29044, 125.68181, 4.6, 7,
                "Cafe in Panabo. Price range PHP 1-500 per person.",
                "7MRJ+5PJ, Panabo, Davao del Norte", null, null),
            makeCafe("Bug & Mug Cafe", false, false, 7.2827, 125.6732, 4.4, 58,
                "Cafe inside Rivera Petron Station, Panabo. Dine-in and takeout.",
                "Hall within Rivera Petron Station, Fronting, Panabo, 8105 Davao del Norte", null, "Closes 9 PM"),
            makeCafe("NABo II", false, false, 7.2786, 125.6682, 4.1, 21,
                "Cafe at Dakudao Country Homes 2, Brgy. JP Laurel, Panabo.",
                "Dakudao Country Homes 2, B1 L3 Bypass Road, Brgy. J P Laurel, Panabo, 8105 Davao del Norte", null, "Closes 4 AM"),
            makeCafe("Roadside Bakery + Cafe", false, false, 7.31106, 125.68544, 4.1, 39,
                "Bakery and cafe in Panabo. Dine-in and takeout.",
                "8M6P+C5F, AH26, Panabo, Davao del Norte", null, "Closes 10 PM"),
            makeCafe("Rookie Cafe Panabo", false, false, 7.31244, 125.67456, 4.6, 16,
                "Coffee shop on Tadeco Rd, Panabo, near Davao del Norte State College.",
                "8M6F+XRQ, Tadeco Rd, Panabo, Davao del Norte", null, "Closes 10 PM"),
            makeCafe("Benie by Psalms Coffee", false, false, 7.30131, 125.67981, 4.4, 15,
                "Coffee shop inside Save for Less, Lauron, Brgy. Gredu, Panabo. Dine-in and takeout. PHP 1-1000 per person.",
                "8M2H+GW5, Lauron, Brgy. Gredu, Panabo, Davao del Norte", null, "Closes 3 AM"),
            makeCafe("Ice & Cups Coffee", false, false, 7.28444, 125.67819, 5.0, 2,
                "Coffee shop at Nartatez Village, Purok Manansanas, Panabo. Dine-in and takeout.",
                "Blk1 Lot 30 Nartatez Village, Purok Manansanas, Panabo, Davao del Norte", "0926 532 2465", "Closes 10 PM"),
            withCategory(makeCafe("Exoduz Internet Cafe", false, false, 7.30356, 125.67906, 5.0, 4,
                "Internet cafe on Quirino St, Brgy. San Francisco, Panabo. Open 24 hours.",
                "8M3H+CJ6, Quirino St., Brgy. San Francisco, Panabo, Davao del Norte", "(084) 823 2707", "Open 24 hours"),
                "Internet Cafe"),
            makeCafe("Cyntful Sweets Cafe", false, false, 7.30469, 125.67581, 4.8, 4,
                "Cafe on Quirino St, New Visayas, Panabo. Dine-in, takeout and delivery.",
                "Quirino St, New Visayas, Panabo, 8105 Davao del Norte", null, "Closes 10 PM"),
            makeCafe("Annex Coffee Roaster", false, false, 7.3020, 125.6798, 4.7, 9,
                "Coffee roaster and coffee shop on Lauron Street, Brgy. Gredu, Panabo. Dine-in, drive-through and delivery.",
                "Lauron Street, Brgy. Gredu, Panabo, 8105 Davao del Norte", "0976 053 4528", "Closes 8 PM"),
            makeCafe("Panabo Dink House", false, false, 7.30044, 125.67181, 4.7, 3,
                "Coffee shop on Cabaluna Street, Panabo.",
                "8M2C+5P2, Cabaluna Street, Panabo, Davao del Norte", null, "Closes 11 PM")
        );
    }

    private Cafe withCategory(Cafe c, String category) {
        c.category = category;
        return c;
    }

    private List<Cafe> starterCafes() {
        Cafe c1 = new Cafe("Cafe De Panabo", 7.3080, 125.6847, true, true,
            "https://images.unsplash.com/photo-1554118811-1e0d58224f24?w=400&q=80", 4.8, true, 412,
            "Cozy local spot known for its artisan coffee and relaxing ambiance.");
        c1.isVerified = true;
        c1.hasAC = true;
        c1.isStudyFriendly = true;

        Cafe c2 = new Cafe("Brew & Bites", 7.3125, 125.6890, true, true,
            "https://images.unsplash.com/photo-1497935586351-b67a49e012bf?w=400&q=80", 4.5, true, 287,
            "Great place for brunch, pastries, and catching up with friends.");
        c2.isVerified = true;
        c2.hasAC = true;

        Cafe c3 = new Cafe("Highlands Coffee", 7.3010, 125.6780, false, true,
            "https://images.unsplash.com/photo-1509042239860-f550ce710b93?w=400&q=80", 4.2, false, 156,
            "Popular chain offering Vietnamese coffee and quick snacks.");
        c3.isVerified = true;

        Cafe c4 = new Cafe("Local Beans", 7.3150, 125.6750, true, false,
            "https://images.unsplash.com/photo-1445116572660-236099ec97a0?w=400&q=80", 4.9, true, 634,
            "A quiet, minimalist cafe perfect for studying and remote work.");
        c4.isVerified = true;
        c4.isStudyFriendly = true;


        return List.of(c1, c2, c3, c4);
    }
}