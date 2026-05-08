package com.mohak.project.server.service;

import com.mohak.project.server.model.Food;
import com.mohak.project.server.repository.FoodRepository;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class FoodService {

    @Autowired
    private FoodRepository foodRepository;

    @Autowired
    private Cloudinary cloudinary;

    public Food addFood(Food food, String supplierEmail) {

        try {

            // upload image to cloudinary
            Map uploadResult = cloudinary.uploader().upload(
                    food.getImageUrl(),
                    ObjectUtils.emptyMap()
            );

            String imageUrl = uploadResult.get("secure_url").toString();

            food.setImageUrl(imageUrl);
            food.setSupplierEmail(supplierEmail);
            food.setFeatured(false);
            food.setInStock(true);

            return foodRepository.save(food);

        } catch (Exception e) {
            throw new RuntimeException("Image upload failed");
        }
    }

    public List<Food> getSupplierFoods(String email) {
        return foodRepository.findBySupplierEmail(email);
    }

    public Food getFoodById(Long id) {
    return foodRepository.findById(id).orElseThrow();
}

public Food save(Food food) {
    return foodRepository.save(food);
}

public void deleteFood(Long id) {
    foodRepository.deleteById(id);
}
public List<Food> getAvailableFoods() {
    return foodRepository.findByInStockTrue();
}
}