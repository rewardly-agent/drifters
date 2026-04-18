package com.reward.platform.init;

import com.reward.platform.entity.VoucherCatalogItem;
import com.reward.platform.repository.VoucherCatalogItemRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Slf4j
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final VoucherCatalogItemRepository catalogRepository;

    @Override
    public void run(String... args) {
        if (catalogRepository.count() > 0) {
            log.info("Voucher catalog already seeded, skipping.");
            return;
        }

        log.info("Seeding default voucher catalog...");

        List<VoucherCatalogItem> items = List.of(
                catalog("AMZN-100", "Amazon Gift Card", 100, "USD", "Shopping",
                        "Shop millions of items on Amazon with this gift card."),
                catalog("AMZN-500", "Amazon Gift Card", 500, "USD", "Shopping",
                        "Shop millions of items on Amazon with this gift card."),
                catalog("FLIP-200", "Flipkart Gift Card", 200, "INR", "Shopping",
                        "Use on Flipkart for electronics, fashion, groceries and more."),
                catalog("FLIP-1000", "Flipkart Gift Card", 1000, "INR", "Shopping",
                        "Use on Flipkart for electronics, fashion, groceries and more."),
                catalog("SWGY-150", "Swiggy Food Voucher", 150, "INR", "Food & Dining",
                        "Order food from your favorite restaurants on Swiggy."),
                catalog("ZOMA-150", "Zomato Food Voucher", 150, "INR", "Food & Dining",
                        "Discover great restaurants and order online with Zomato."),
                catalog("NFLX-499", "Netflix Subscription", 499, "INR", "Entertainment",
                        "1-month Netflix subscription — stream movies and shows."),
                catalog("SPOT-119", "Spotify Premium", 119, "INR", "Entertainment",
                        "1-month ad-free music streaming on Spotify."),
                catalog("UBER-200", "Uber Ride Credits", 200, "INR", "Travel",
                        "Ride credits redeemable on Uber for your next trip."),
                catalog("MEDI-300", "MediBuddy Health Voucher", 300, "INR", "Healthcare",
                        "Online doctor consultations and health checkup discounts.")
        );

        catalogRepository.saveAll(items);
        log.info("Seeded {} vouchers into the catalog.", items.size());
    }

    private VoucherCatalogItem catalog(String productId, String name, int denomination,
                                       String currency, String category, String description) {
        return new VoucherCatalogItem(productId, name, denomination, currency, category, description);
    }
}
