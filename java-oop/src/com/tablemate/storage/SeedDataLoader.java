package com.tablemate.storage;

import com.tablemate.enums.MenuCategory;
import com.tablemate.enums.TableStatus;
import com.tablemate.model.AdminUser;
import com.tablemate.model.Customer;
import com.tablemate.model.DiningTable;
import com.tablemate.model.MenuItem;
import com.tablemate.model.PartnerOwner;
import com.tablemate.model.Restaurant;
import com.tablemate.util.SecurityUtil;

/**
 * Seeds the 11 South Indian Bengaluru restaurants, 47 floorplan tables,
 * authentic dishes, and 5 role-based demo accounts into DataStore.
 */
public final class SeedDataLoader {
    private SeedDataLoader() {}

    public static void seed(DataStore store) {
        // 1. Seed 11 South Indian Restaurants (Basavanagudi & Surrounding Bengaluru)
        addRest(store, "Vidyarthi Bhavan", "32, Gandhi Bazaar Main Road, Basavanagudi, Bengaluru",
                12.9450, 77.5714, "https://images.unsplash.com/photo-1610192244261-3f33de3f55e4?w=600", "06:30", "20:30");
        addRest(store, "Brahmin's Coffee Bar", "Ranga Rao Road, Near Shankar Mutt, Shankarapura, Basavanagudi, Bengaluru",
                12.9539, 77.5687, "https://images.unsplash.com/photo-1589301760014-d929f3979dbc?w=600", "06:00", "19:00");
        addRest(store, "Hotel Dwaraka", "64, 1st Cross, NR Colony, Basavanagudi, Bengaluru",
                12.9372, 77.5675, "https://images.unsplash.com/photo-1668236543090-82eba5ee5976?w=600", "07:00", "21:30");
        addRest(store, "Upahara Darshini", "128, DVG Road, Netkallappa Circle, Basavanagudi, Bengaluru",
                12.9415, 77.5720, "https://images.unsplash.com/photo-1630383249896-424e482df921?w=600", "07:00", "22:00");
        addRest(store, "Kamat Bugle Rock", "Bugle Rock Road, Bull Temple Circle, Basavanagudi, Bengaluru",
                12.9418, 77.5689, "https://images.unsplash.com/photo-1610057099443-fde8c4d50f91?w=600", "07:30", "22:30");
        addRest(store, "SLV Corner Restaurant", "40, Vanivilas Road, Basavanagudi, Bengaluru",
                12.9482, 77.5772, "https://images.unsplash.com/photo-1601050690597-df0568f70950?w=600", "07:00", "22:00");
        addRest(store, "MTR (Mavalli Tiffin Rooms)", "14, Lalbagh Road, Mavalli, Bengaluru",
                12.9552, 77.5855, "https://images.unsplash.com/photo-1668236543090-82eba5ee5976?w=600", "06:30", "21:00");
        addRest(store, "Taaza Thindi", "1004, 26th Main Road, 4th T Block, Jayanagar, Bengaluru",
                12.9249, 77.5936, "https://images.unsplash.com/photo-1589301760014-d929f3979dbc?w=600", "07:00", "21:30");
        addRest(store, "CTR (Shri Sagar)", "7th Cross Road, Margosa Road, Malleshwaram, Bengaluru",
                13.0031, 77.5694, "https://images.unsplash.com/photo-1610192244261-3f33de3f55e4?w=600", "07:30", "21:30");
        addRest(store, "Nagarjuna Restaurant", "44/1, Residency Road, Ashok Nagar, Bengaluru",
                12.9698, 77.6054, "https://images.unsplash.com/photo-1610057099443-fde8c4d50f91?w=600", "12:00", "22:45");
        addRest(store, "The Rameshwaram Cafe", "2984, 12th Main Road, HAL 2nd Stage, Indiranagar, Bengaluru",
                12.9718, 77.6412, "https://images.unsplash.com/photo-1630383249896-424e482df921?w=600", "06:30", "23:30");

        // 2. Seed Tables across the 11 venues
        addTable(store, 1, "T1", 2, 25, 25); addTable(store, 1, "T2", 4, 75, 25);
        addTable(store, 1, "T3", 4, 25, 75); addTable(store, 1, "T4", 4, 75, 75);

        addTable(store, 2, "T1", 2, 20, 30); addTable(store, 2, "T2", 2, 50, 30);
        addTable(store, 2, "T3", 4, 80, 30); addTable(store, 2, "T4", 4, 50, 75);

        addTable(store, 3, "T1", 2, 25, 25); addTable(store, 3, "T2", 4, 75, 25);
        addTable(store, 3, "T3", 4, 25, 75); addTable(store, 3, "T4", 6, 75, 75);

        addTable(store, 4, "T1", 2, 20, 30); addTable(store, 4, "T2", 4, 50, 30);
        addTable(store, 4, "T3", 4, 80, 30); addTable(store, 4, "T4", 6, 50, 75);

        addTable(store, 5, "T1", 2, 20, 25); addTable(store, 5, "T2", 4, 50, 25);
        addTable(store, 5, "T3", 4, 25, 75); addTable(store, 5, "T4", 6, 75, 75);
        addTable(store, 5, "T5", 8, 80, 30);

        addTable(store, 6, "T1", 2, 25, 30); addTable(store, 6, "T2", 4, 75, 30);
        addTable(store, 6, "T3", 4, 25, 70); addTable(store, 6, "T4", 4, 75, 70);

        addTable(store, 7, "T1", 2, 20, 25); addTable(store, 7, "T2", 4, 50, 25);
        addTable(store, 7, "T3", 4, 20, 75); addTable(store, 7, "T4", 6, 55, 75);
        addTable(store, 7, "T5", 8, 82, 50);

        addTable(store, 8, "T1", 2, 25, 25); addTable(store, 8, "T2", 2, 75, 25);
        addTable(store, 8, "T3", 4, 25, 75); addTable(store, 8, "T4", 4, 75, 75);

        addTable(store, 9, "T1", 2, 20, 30); addTable(store, 9, "T2", 4, 50, 30);
        addTable(store, 9, "T3", 4, 80, 30); addTable(store, 9, "T4", 6, 50, 70);

        addTable(store, 10, "T1", 2, 25, 30); addTable(store, 10, "T2", 4, 75, 30);
        addTable(store, 10, "T3", 6, 25, 70); addTable(store, 10, "T4", 8, 75, 70);

        addTable(store, 11, "T1", 2, 20, 25); addTable(store, 11, "T2", 4, 50, 25);
        addTable(store, 11, "T3", 4, 80, 25); addTable(store, 11, "T4", 4, 35, 75);
        addTable(store, 11, "T5", 6, 70, 75);

        // 3. Seed South Indian Menu Dishes
        seedMenus(store);

        // 4. Seed Role-Based Demo Users (Admin, 3 Partners, Customer)
        String adminPass = SecurityUtil.hashPassword("admin123");
        String partnerPass = SecurityUtil.hashPassword("partner123");
        String userPass = SecurityUtil.hashPassword("user123");

        int adminId = store.allocateUserId();
        AdminUser admin = new AdminUser(adminId, "System Administrator", "admin@tablemate.com", adminPass, "+91 99000 11223");
        store.getUsers().save(adminId, admin);
        store.getRegisteredEmails().add(admin.getEmail());

        int vbOwnerId = store.allocateUserId();
        PartnerOwner vbOwner = new PartnerOwner(vbOwnerId, "Adamya (Vidyarthi Bhavan)", "vidyarthi@tablemate.com",
                partnerPass, 1, "+91 98888 11111");
        store.getUsers().save(vbOwnerId, vbOwner);
        store.getRegisteredEmails().add(vbOwner.getEmail());
        store.getRestaurants().findById(1).setOwnerId(vbOwnerId);

        int bcbOwnerId = store.allocateUserId();
        PartnerOwner bcbOwner = new PartnerOwner(bcbOwnerId, "Hithaish (Brahmin's Coffee Bar)", "brahmins@tablemate.com",
                partnerPass, 2, "+91 98888 22222");
        store.getUsers().save(bcbOwnerId, bcbOwner);
        store.getRegisteredEmails().add(bcbOwner.getEmail());
        store.getRestaurants().findById(2).setOwnerId(bcbOwnerId);

        int mtrOwnerId = store.allocateUserId();
        PartnerOwner mtrOwner = new PartnerOwner(mtrOwnerId, "Abhishek (MTR)", "mtr@tablemate.com",
                partnerPass, 7, "+91 98888 33333");
        store.getUsers().save(mtrOwnerId, mtrOwner);
        store.getRegisteredEmails().add(mtrOwner.getEmail());
        store.getRestaurants().findById(7).setOwnerId(mtrOwnerId);

        int custId = store.allocateUserId();
        Customer cust = new Customer(custId, "Aadesh", "aadesh@tablemate.com", userPass, "+91 98450 12345");
        store.getUsers().save(custId, cust);
        store.getRegisteredEmails().add(cust.getEmail());
    }

    private static void addRest(DataStore store, String name, String address, double lat, double lng,
                                String img, String open, String close) {
        int id = store.allocateRestaurantId();
        Restaurant r = new Restaurant(id, null, name, address, lat, lng, img, open, close);
        store.getRestaurants().save(id, r);
    }

    private static void addTable(DataStore store, int restId, String num, int cap, double x, double y) {
        int id = store.allocateTableId();
        DiningTable t = new DiningTable(id, restId, num, cap, x, y, TableStatus.AVAILABLE);
        store.getTables().save(id, t);
    }

    private static void addDish(DataStore store, int restId, String name, double price, MenuCategory cat,
                                String desc, String img) {
        int id = store.allocateMenuId();
        MenuItem m = new MenuItem(id, restId, name, price, cat, desc, img);
        store.getMenuItems().save(id, m);
        store.getMenuCategories().add(m.getCategory());
    }

    private static void seedMenus(DataStore s) {
        // 1. Vidyarthi Bhavan
        addDish(s, 1, "Crispy Rava Vada (2 pcs)", 65, MenuCategory.APPETIZERS, "Crunchy semolina donut fritters flavored with ginger and curry leaves", "https://images.unsplash.com/photo-1601050690597-df0568f70950?w=500");
        addDish(s, 1, "Legendary VB Crispy Butter Masala Dosa", 105, MenuCategory.MAIN_COURSE, "Basavanagudi's 80-year-old heritage thick golden crust dosa with rich potato bhaji", "https://images.unsplash.com/photo-1610192244261-3f33de3f55e4?w=500");
        addDish(s, 1, "Khara Bath (Traditional Upma)", 60, MenuCategory.MAIN_COURSE, "Savory roasted rava cooked with fresh vegetables and fragrant spices", "https://images.unsplash.com/photo-1589301760014-d929f3979dbc?w=500");
        addDish(s, 1, "Poori Saagu", 90, MenuCategory.MAIN_COURSE, "Fluffy golden whole-wheat pooris served with Bengaluru mixed vegetable saagu", "https://images.unsplash.com/photo-1626777552726-4a6b54c97e46?w=500");
        addDish(s, 1, "Pineapple Kesari Bath", 70, MenuCategory.DESSERTS, "Sweet semolina pudding enriched with fresh pineapple and pure ghee", "https://images.unsplash.com/photo-1593701461250-d7b22dfd3a77?w=500");
        addDish(s, 1, "Heritage Degree Filter Kaapi", 40, MenuCategory.BEVERAGES, "Piping hot freshly brewed South Indian filter coffee with frothy milk", "https://images.unsplash.com/photo-1514432324607-a09d9b4aefdd?w=500");

        // 2. Brahmin's Coffee Bar
        addDish(s, 2, "Crispy Uddina Vada", 35, MenuCategory.APPETIZERS, "Golden fried black-gram lentil doughnut crispy outside and fluffy inside", "https://images.unsplash.com/photo-1601050690597-df0568f70950?w=500");
        addDish(s, 2, "Idli Vada Dip Combo", 70, MenuCategory.MAIN_COURSE, "Two pillowy steamed rice idlis and a crisp vada with Shankarapura chutney", "https://images.unsplash.com/photo-1589301760014-d929f3979dbc?w=500");
        addDish(s, 2, "Vangi Bath & Khara Bath", 65, MenuCategory.MAIN_COURSE, "Classic aromatic brinjal spiced rice or savory semolina upma", "https://images.unsplash.com/photo-1563379091339-03b21ab4a4f8?w=500");
        addDish(s, 2, "Ghee Kesari Bath", 50, MenuCategory.DESSERTS, "Melt-in-mouth saffron and pure ghee semolina sweet with cashews", "https://images.unsplash.com/photo-1593701461250-d7b22dfd3a77?w=500");
        addDish(s, 2, "Classic Brass Tumbler Filter Coffee", 35, MenuCategory.BEVERAGES, "Strong frothy traditional South Indian filter coffee", "https://images.unsplash.com/photo-1514432324607-a09d9b4aefdd?w=500");

        // 3. Hotel Dwaraka
        addDish(s, 3, "Goli Baje (Mangalore Bajji)", 60, MenuCategory.APPETIZERS, "Warm fluffy spiced fritters served with coconut-green chilli chutney", "https://images.unsplash.com/photo-1601050690597-df0568f70950?w=500");
        addDish(s, 3, "Dwaraka Special Khali Dosa", 85, MenuCategory.MAIN_COURSE, "NR Colony favorite — soft spongy set-style dosa served with sagu", "https://images.unsplash.com/photo-1668236543090-82eba5ee5976?w=500");
        addDish(s, 3, "Crisp Onion Masala Dosa", 100, MenuCategory.MAIN_COURSE, "Golden roasted dosa stuffed with caramelized onions and potato palya", "https://images.unsplash.com/photo-1610192244261-3f33de3f55e4?w=500");
        addDish(s, 3, "Bisi Bele Bath", 80, MenuCategory.MAIN_COURSE, "Hearty Karnataka hot lentil rice simmered with vegetables and ghee", "https://images.unsplash.com/photo-1589302168068-964664d93dc0?w=500");
        addDish(s, 3, "Ghee Mysore Pak", 65, MenuCategory.DESSERTS, "Rich gram-flour fudge prepared in generous pure cow ghee", "https://images.unsplash.com/photo-1593701461250-d7b22dfd3a77?w=500");
        addDish(s, 3, "Badam Milk (Hot / Cold)", 60, MenuCategory.BEVERAGES, "Slow-simmered saffron almond milk topped with pistachio slivers", "https://images.unsplash.com/photo-1513558161293-cdaf765ed2fd?w=500");

        // 4. Upahara Darshini
        addDish(s, 4, "Maddur Vada (2 pcs)", 55, MenuCategory.APPETIZERS, "Crunchy Karnataka specialty onion-semolina patties", "https://images.unsplash.com/photo-1601050690597-df0568f70950?w=500");
        addDish(s, 4, "Ghee Roast Plain Dosa", 95, MenuCategory.MAIN_COURSE, "Paper-thin crisp golden crepe brushed with pure aromatic ghee", "https://images.unsplash.com/photo-1668236543090-82eba5ee5976?w=500");
        addDish(s, 4, "Thatte Idli with Pudi & Ghee", 75, MenuCategory.MAIN_COURSE, "Large plate-sized steamed idli dusted with spicy podi and ghee", "https://images.unsplash.com/photo-1589301760014-d929f3979dbc?w=500");
        addDish(s, 4, "South Indian Executive Meals", 145, MenuCategory.MAIN_COURSE, "Wholesome platter with rice, sambar, rasam, curries, curd and sweet", "https://images.unsplash.com/photo-1610057099443-fde8c4d50f91?w=500");
        addDish(s, 4, "Rava Kesari", 55, MenuCategory.DESSERTS, "Warm cardamom-scented semolina dessert garnished with cashews", "https://images.unsplash.com/photo-1593701461250-d7b22dfd3a77?w=500");
        addDish(s, 4, "Masala Buttermilk (Majjige)", 40, MenuCategory.BEVERAGES, "Cooling spiced buttermilk tempered with curry leaves and ginger", "https://images.unsplash.com/photo-1513558161293-cdaf765ed2fd?w=500");

        // 5. Kamat Bugle Rock
        addDish(s, 5, "Sabudana Vada & Mirchi Bajji", 85, MenuCategory.APPETIZERS, "Crisp sago fritters and spiced green chilli bajji with chutney", "https://images.unsplash.com/photo-1601050690597-df0568f70950?w=500");
        addDish(s, 5, "North Karnataka Jolada Rotti Meal", 220, MenuCategory.MAIN_COURSE, "Authentic jowar bhakri with enne-gai stuffed brinjal, jhunka and rice", "https://images.unsplash.com/photo-1610057099443-fde8c4d50f91?w=500");
        addDish(s, 5, "Traditional Banana Leaf Oota", 240, MenuCategory.MAIN_COURSE, "Festive Karnataka vegetarian feast served on fresh plantain leaf", "https://images.unsplash.com/photo-1610057099443-fde8c4d50f91?w=500");
        addDish(s, 5, "Akki Rotti with Chutney", 110, MenuCategory.MAIN_COURSE, "Traditional rice-flour flatbread griddled with onions and dill leaves", "https://images.unsplash.com/photo-1668236543090-82eba5ee5976?w=500");
        addDish(s, 5, "Obbattu (Holige) with Ghee", 80, MenuCategory.DESSERTS, "Sweet lentil-jaggery stuffed flatbread drizzled with pure ghee", "https://images.unsplash.com/photo-1593701461250-d7b22dfd3a77?w=500");
        addDish(s, 5, "Kokum Sherbet", 55, MenuCategory.BEVERAGES, "Tangy coastal South Indian kokum cooler spiced with cumin", "https://images.unsplash.com/photo-1513558161293-cdaf765ed2fd?w=500");

        // 6. SLV Corner Restaurant
        addDish(s, 6, "Masala Bonda (3 pcs)", 55, MenuCategory.APPETIZERS, "Crisp golden potato-stuffed gram flour fritters", "https://images.unsplash.com/photo-1601050690597-df0568f70950?w=500");
        addDish(s, 6, "Rava Masala Dosa", 100, MenuCategory.MAIN_COURSE, "Lacy crispy semolina crepe studded with peppercorns and cashews", "https://images.unsplash.com/photo-1668236543090-82eba5ee5976?w=500");
        addDish(s, 6, "Chow Chow Bath", 80, MenuCategory.MAIN_COURSE, "Classic Basavanagudi breakfast duo of Khara Bath and Kesari Bath", "https://images.unsplash.com/photo-1589301760014-d929f3979dbc?w=500");
        addDish(s, 6, "Curd Vada (Mosaru Vade)", 70, MenuCategory.MAIN_COURSE, "Soft lentil vada soaked in tempered creamy spiced yogurt", "https://images.unsplash.com/photo-1589301760014-d929f3979dbc?w=500");
        addDish(s, 6, "Vermicelli Payasam", 65, MenuCategory.DESSERTS, "Milk kheer with roasted vermicelli, cardamom and raisins", "https://images.unsplash.com/photo-1593701461250-d7b22dfd3a77?w=500");
        addDish(s, 6, "Strong South Indian Filter Coffee", 35, MenuCategory.BEVERAGES, "Freshly brewed Chickmagalur roast coffee with frothed milk", "https://images.unsplash.com/photo-1514432324607-a09d9b4aefdd?w=500");

        // 7. MTR
        addDish(s, 7, "MTR Heritage Rava Idli", 95, MenuCategory.APPETIZERS, "World-famous steamed semolina idli garnished with cashews and saagu", "https://images.unsplash.com/photo-1589301760014-d929f3979dbc?w=500");
        addDish(s, 7, "MTR Pure Ghee Masala Dosa", 145, MenuCategory.MAIN_COURSE, "Thick crisp golden dosa roasted in pure ghee with potato palya", "https://images.unsplash.com/photo-1610192244261-3f33de3f55e4?w=500");
        addDish(s, 7, "Traditional MTR Lunch Thali", 320, MenuCategory.MAIN_COURSE, "Iconic multi-course South Indian vegetarian meals", "https://images.unsplash.com/photo-1610057099443-fde8c4d50f91?w=500");
        addDish(s, 7, "Chandrahara", 85, MenuCategory.DESSERTS, "Signature MTR flaky layered pastry drenched in saffron syrup", "https://images.unsplash.com/photo-1593701461250-d7b22dfd3a77?w=500");
        addDish(s, 7, "MTR Silver Cup Filter Coffee", 55, MenuCategory.BEVERAGES, "Rich Chickmagalur-Coorg blend filter coffee in signature silver tumbler", "https://images.unsplash.com/photo-1514432324607-a09d9b4aefdd?w=500");

        // 8. Taaza Thindi
        addDish(s, 8, "Crisp Medu Vada", 40, MenuCategory.APPETIZERS, "Piping hot golden lentil vada served with coconut chutney", "https://images.unsplash.com/photo-1601050690597-df0568f70950?w=500");
        addDish(s, 8, "Taaza Butter Masala Dosa", 75, MenuCategory.MAIN_COURSE, "Jayanagar's beloved crisp golden dosa layered with red garlic chutney", "https://images.unsplash.com/photo-1668236543090-82eba5ee5976?w=500");
        addDish(s, 8, "2 Idli & 1 Vada Plate", 60, MenuCategory.MAIN_COURSE, "Soft steamed rice cakes paired with crisp vada and warm sambar", "https://images.unsplash.com/photo-1589301760014-d929f3979dbc?w=500");
        addDish(s, 8, "Kesari Bath", 45, MenuCategory.DESSERTS, "Fragrant saffron ghee rava halwa studded with cashews", "https://images.unsplash.com/photo-1593701461250-d7b22dfd3a77?w=500");
        addDish(s, 8, "Jayanagar Filter Kaapi", 30, MenuCategory.BEVERAGES, "Aromatic freshly brewed South Indian filter coffee", "https://images.unsplash.com/photo-1514432324607-a09d9b4aefdd?w=500");

        // 9. CTR
        addDish(s, 9, "Mangalore Bajji (4 pcs)", 70, MenuCategory.APPETIZERS, "Golden crispy fried maida fritters served piping hot with chutney", "https://images.unsplash.com/photo-1601050690597-df0568f70950?w=500");
        addDish(s, 9, "Famous Benne Masala Dosa", 110, MenuCategory.MAIN_COURSE, "Iconic Malleshwaram crispy dosa roasted in pure white butter", "https://images.unsplash.com/photo-1668236543090-82eba5ee5976?w=500");
        addDish(s, 9, "Steamed Idli Vada Combo", 90, MenuCategory.MAIN_COURSE, "Two fluffy steamed rice cakes and a crispy medu vada with sambar", "https://images.unsplash.com/photo-1589301760014-d929f3979dbc?w=500");
        addDish(s, 9, "Poori with Potato Saagu", 85, MenuCategory.MAIN_COURSE, "Fluffy puffed whole wheat breads with mild spiced saagu", "https://images.unsplash.com/photo-1626777552726-4a6b54c97e46?w=500");
        addDish(s, 9, "Ghee Kesari Bath", 65, MenuCategory.DESSERTS, "Aromatic semolina sweet infused with saffron, ghee and cashews", "https://images.unsplash.com/photo-1593701461250-d7b22dfd3a77?w=500");
        addDish(s, 9, "Traditional Filter Coffee", 45, MenuCategory.BEVERAGES, "Authentic strong decoction South Indian coffee in a brass tumbler", "https://images.unsplash.com/photo-1514432324607-a09d9b4aefdd?w=500");

        // 10. Nagarjuna
        addDish(s, 10, "Nagarjuna Signature Roast Chicken", 360, MenuCategory.APPETIZERS, "Tender chicken pan-roasted dry with shallots and curry leaves", "https://images.unsplash.com/photo-1565557623262-b51c2513a641?w=500");
        addDish(s, 10, "Chilly Paneer Andhra Style", 280, MenuCategory.APPETIZERS, "Cottage cheese tossed in spicy and tangy green chilli reduction", "https://images.unsplash.com/photo-1589302168068-964664d93dc0?w=500");
        addDish(s, 10, "Authentic Andhra Meals Thali", 340, MenuCategory.MAIN_COURSE, "Unlimited rice with Gongura pickle, gunpowder podi, ghee, pappu and curd", "https://images.unsplash.com/photo-1610057099443-fde8c4d50f91?w=500");
        addDish(s, 10, "Guntur Mutton Curry", 460, MenuCategory.MAIN_COURSE, "Slow cooked tender mutton simmered in fiery red chilli gravy", "https://images.unsplash.com/photo-1544025162-d76694265947?w=500");
        addDish(s, 10, "Paan Flavoured Kulfi", 140, MenuCategory.DESSERTS, "Dense frozen dairy dessert infused with sweet betel leaf and gulkand", "https://images.unsplash.com/photo-1571877227200-a0d98ea607e9?w=500");
        addDish(s, 10, "Spicy Andhra Chaas", 70, MenuCategory.BEVERAGES, "Chilled spiced buttermilk with tempered mustard seeds", "https://images.unsplash.com/photo-1513558161293-cdaf765ed2fd?w=500");

        // 11. The Rameshwaram Cafe
        addDish(s, 11, "Ghee Pudi Idli (2 pcs)", 95, MenuCategory.APPETIZERS, "Soft steamed idlis generously coated in spicy roasted podi and ghee", "https://images.unsplash.com/photo-1589301760014-d929f3979dbc?w=500");
        addDish(s, 11, "Ghee Pudi Masala Dosa", 155, MenuCategory.MAIN_COURSE, "Extra-crisp golden dosa smeared with gunpowder podi and pure ghee", "https://images.unsplash.com/photo-1610192244261-3f33de3f55e4?w=500");
        addDish(s, 11, "Ven Pongal with Ghee & Cashews", 115, MenuCategory.MAIN_COURSE, "Creamy pepper-cumin spiced rice and moong dal cooked with ghee", "https://images.unsplash.com/photo-1589302168068-964664d93dc0?w=500");
        addDish(s, 11, "Garlic Roast Dosa", 160, MenuCategory.MAIN_COURSE, "Crisp dosa layered with fiery roasted garlic chutney and ghee", "https://images.unsplash.com/photo-1668236543090-82eba5ee5976?w=500");
        addDish(s, 11, "Sakkarai Pongal", 90, MenuCategory.DESSERTS, "Temple-style sweet jaggery rice pudding with cardamom and cashews", "https://images.unsplash.com/photo-1593701461250-d7b22dfd3a77?w=500");
        addDish(s, 11, "Rameshwaram Special Filter Coffee", 60, MenuCategory.BEVERAGES, "Bold South Indian filter coffee topped with velvety milk froth", "https://images.unsplash.com/photo-1514432324607-a09d9b4aefdd?w=500");
    }
}
