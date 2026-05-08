package com.mohak.project.server.repository;

import com.mohak.project.server.model.Food;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FoodRepository extends JpaRepository<Food, Long> {

    List<Food> findBySupplierEmail(String supplierEmail); //for suppliers to view their own foods

     List<Food> findByInStockTrue(); //for customers to view only in-stock foods

}