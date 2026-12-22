package com.foodzie.restaurant.service;

import com.foodzie.auth.repository.UserAccountRepository;
import com.foodzie.restaurant.domain.MenuItem;
import com.foodzie.restaurant.domain.Restaurant;
import com.foodzie.restaurant.repository.MenuItemRepository;
import com.foodzie.restaurant.repository.RestaurantRepository;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class MenuCsvService {
    private static final int MAX_ROWS = 1000;
    private static final long MAX_BYTES = 5 * 1024 * 1024;
    private final RestaurantRepository restaurants;
    private final MenuItemRepository menuItems;
    private final UserAccountRepository users;

    public record ImportResult(int imported, List<String> errors) {}

    @Transactional
    public ImportResult importMenu(String restaurantId, String email, MultipartFile file) {
        Restaurant restaurant = ownedRestaurant(restaurantId, email);
        if (file == null || file.isEmpty() || file.getSize() > MAX_BYTES) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Upload a CSV file up to 5 MB");
        }
        List<MenuItem> parsed = new ArrayList<>();
        List<String> errors = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            String headerLine = reader.readLine();
            if (headerLine == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "CSV is empty");
            List<String> headers = parseLine(headerLine);
            int name = headers.indexOf("name");
            int description = headers.indexOf("description");
            int price = headers.indexOf("price");
            int category = headers.indexOf("category");
            int imageUrl = headers.indexOf("imageUrl");
            int isVeg = headers.indexOf("isVeg");
            if (name < 0 || price < 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "CSV must contain name and price columns");
            }
            String line;
            int rowNumber = 1;
            while ((line = reader.readLine()) != null) {
                rowNumber++;
                if (line.isBlank()) continue;
                if (parsed.size() + errors.size() >= MAX_ROWS) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "CSV cannot exceed 1000 data rows");
                }
                try {
                    List<String> values = parseLine(line);
                    String itemName = value(values, name);
                    BigDecimal itemPrice = new BigDecimal(value(values, price));
                    if (itemName.isBlank() || itemName.length() > 180 || itemPrice.signum() <= 0
                            || itemPrice.scale() > 2 || itemPrice.precision() > 12) {
                        throw new IllegalArgumentException("name must be 1-180 chars and price must be positive with up to 2 decimals");
                    }
                    String itemDescription = value(values, description);
                    String itemCategory = value(values, category);
                    String itemImage = value(values, imageUrl);
                    if (itemDescription.length() > 5000 || itemCategory.length() > 100 || itemImage.length() > 1000) {
                        throw new IllegalArgumentException("description, category or imageUrl is too long");
                    }
                    boolean veg = Boolean.parseBoolean(value(values, isVeg));
                    parsed.add(MenuItem.builder().restaurant(restaurant).name(itemName)
                            .description(itemDescription).price(itemPrice).category(itemCategory)
                            .imageUrl(itemImage.isBlank() ? null : itemImage).veg(veg).available(true).build());
                } catch (Exception ex) {
                    errors.add("Row " + rowNumber + ": " + ex.getMessage());
                }
            }
        } catch (IOException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Could not read CSV file");
        }
        if (!errors.isEmpty()) return new ImportResult(0, errors);
        menuItems.saveAll(parsed);
        return new ImportResult(parsed.size(), List.of());
    }

    @Transactional(readOnly = true)
    public byte[] exportMenu(String restaurantId, String email) {
        ownedRestaurant(restaurantId, email);
        StringBuilder csv = new StringBuilder("name,description,price,category,imageUrl,isVeg,available\r\n");
        for (MenuItem item : menuItems.findAllByRestaurantId(restaurantId)) {
            csv.append(escape(item.getName())).append(',')
                    .append(escape(item.getDescription())).append(',')
                    .append(item.getPrice().toPlainString()).append(',')
                    .append(escape(item.getCategory())).append(',')
                    .append(escape(item.getImageUrl())).append(',')
                    .append(item.isVeg()).append(',')
                    .append(item.isAvailable()).append("\r\n");
        }
        return csv.toString().getBytes(StandardCharsets.UTF_8);
    }

    private Restaurant ownedRestaurant(String restaurantId, String email) {
        var user = users.findByEmailIgnoreCaseAndDeletedAtIsNull(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        Restaurant restaurant = restaurants.findById(restaurantId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Restaurant not found"));
        if (!restaurant.getOwnerUserId().equals(user.getId()) && !user.getRole().name().equals("ROLE_ADMIN")) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You do not own this restaurant");
        }
        return restaurant;
    }

    private String value(List<String> values, int index) {
        return index < 0 || index >= values.size() || values.get(index) == null ? "" : values.get(index).trim();
    }

    private List<String> parseLine(String line) {
        List<String> values = new ArrayList<>();
        StringBuilder value = new StringBuilder();
        boolean quoted = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                if (quoted && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    value.append('"');
                    i++;
                } else {
                    quoted = !quoted;
                }
            } else if (c == ',' && !quoted) {
                values.add(value.toString());
                value.setLength(0);
            } else {
                value.append(c);
            }
        }
        if (quoted) throw new IllegalArgumentException("unterminated quoted CSV value");
        values.add(value.toString());
        return values;
    }

    private String escape(String input) {
        if (input == null) return "";
        return "\"" + input.replace("\"", "\"\"") + "\"";
    }
}