package com.mohak.project.server.controller;

import com.mohak.project.server.model.Food;
import com.mohak.project.server.service.FoodService;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/food")
@CrossOrigin(origins = "http://localhost:5173")
public class FoodController {

    @Autowired
    private FoodService foodService;

    @Autowired
    private Cloudinary cloudinary;

    @PostMapping("/add")
    public Food addFood(
            @RequestParam("name") String name,
            @RequestParam("price") double price,
            @RequestParam("discount") double discount,
            @RequestParam("image") MultipartFile image,
            Authentication auth
    ) throws Exception {

        String supplierEmail = auth.getName();

        // Upload image to Cloudinary
        Map uploadResult = cloudinary.uploader().upload(
                image.getBytes(),
                ObjectUtils.emptyMap()
        );

        String imageUrl = uploadResult.get("secure_url").toString();

        Food food = new Food();

        food.setName(name);
        food.setPrice(price);
        food.setDiscount(discount);
        food.setImageUrl(imageUrl);
        food.setSupplierEmail(supplierEmail);
        food.setInStock(true);
        food.setFeatured(false);

        return foodService.addFood(food, supplierEmail);
    }

    @GetMapping("/my-foods")
    public List<Food> getMyFoods(Authentication auth) {

        String email = auth.getName();

        return foodService.getSupplierFoods(email);
    }

    @PutMapping("/feature/{id}")
public Food toggleFeatured(@PathVariable Long id) {
    Food food = foodService.getFoodById(id);
    food.setFeatured(!food.isFeatured());
    return foodService.save(food);
}

@PutMapping("/stock/{id}")
public Food toggleStock(@PathVariable Long id) {
    Food food = foodService.getFoodById(id);
    food.setInStock(!food.isInStock());
    return foodService.save(food);
}

@DeleteMapping("/delete/{id}")
public void deleteFood(@PathVariable Long id) {
    foodService.deleteFood(id);
}

//for customers to view all foods
@GetMapping("/available")
public List<Food> getAvailableFoods() {
    return foodService.getAvailableFoods();
}
}