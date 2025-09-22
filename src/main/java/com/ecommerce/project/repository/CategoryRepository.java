package com.ecommerce.project.repository;

import com.ecommerce.project.model.Categories;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.data.jpa.repository.JpaRepository;


public interface CategoryRepository extends JpaRepository<Categories,Long> {

    Categories findByCategoryName(@NotBlank @Size(min=3, message = "The value must atleast contain 3 characters!!") String categoryName);

    Categories findByCategoryNameIgnoreCase(String string);
}
