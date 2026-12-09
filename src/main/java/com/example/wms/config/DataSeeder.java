package com.example.wms.config;

import com.example.wms.domain.*;
import com.example.wms.repo.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.math.BigDecimal;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seed(AppUserRepository users, WarehouseRepository warehouses,
                           ItemRepository items, PasswordEncoder encoder) {
        return args -> {
            users.save(new AppUser("admin", encoder.encode("admin123"), Role.ADMIN));
            users.save(new AppUser("picker", encoder.encode("picker123"), Role.USER));
            warehouses.save(new Warehouse("ATL1", "Atlanta DC"));
            warehouses.save(new Warehouse("DAL1", "Dallas DC"));
            items.save(new Item("SKU-100", "Pallet jack", new BigDecimal("349.00")));
            items.save(new Item("SKU-200", "Shrink wrap roll", new BigDecimal("24.50")));
            items.save(new Item("SKU-300", "Barcode scanner", new BigDecimal("189.99")));
        };
    }
}
