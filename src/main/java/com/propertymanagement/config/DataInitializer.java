package com.propertymanagement.config;

import com.propertymanagement.user.*;
import com.propertymanagement.unittype.*;
import com.propertymanagement.unit.*;
import com.propertymanagement.resident.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {
    @Bean
    CommandLineRunner seed(UserRepository users, UnitTypeRepository types, UnitRepository units,
            ResidentRepository residents, PasswordEncoder encoder,
            @Value("${app.bootstrap.username}") String username, @Value("${app.bootstrap.password}") String password,
            @Value("${app.bootstrap.first-name}") String first, @Value("${app.bootstrap.last-name}") String last) {
        return args -> {
            if (password == null || password.length() < 12)
                throw new IllegalStateException(
                        "Set APP_BOOTSTRAP_PASSWORD to a unique password of at least 12 characters.");
            if (!users.existsByUsername(username))
                users.save(new AppUser(first, last, username, encoder.encode(password), true));
            String[] names = { "Studio", "1BR", "2BR", "3BR", "Penthouse" };
            for (String n : names)
                if (!types.existsByNameIgnoreCase(n))
                    types.save(new UnitType(n));
            createUnit(units, types, "1000", "Studio");
            createUnit(units, types, "1001", "1BR");
            createUnit(units, types, "1002", "2BR");
            if (!residents.existsByEmailIgnoreCase("john.doe@email.com"))
                residents.save(new Resident("John", "Doe", "123-123-1234", "john.doe@email.com",
                        units.findAll().stream().filter(u -> u.getName().equals("1000")).findFirst().orElse(null)));
        };
    }

    private void createUnit(UnitRepository units, UnitTypeRepository types, String name, String type) {
        if (!units.existsByNameIgnoreCase(name)) {
            var t = types.findAll().stream().filter(x -> x.getName().equals(type)).findFirst().orElseThrow();
            units.save(new Unit(name, t));
        }
    }
}
