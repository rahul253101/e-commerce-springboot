package com.ecommerce.project.repository;

import com.ecommerce.project.model.Categories;
import com.ecommerce.project.model.Products;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Products,Long> {
    Page<Products> findByProductCategoryOrderByProductPrice(Categories result1, Pageable pageDetails);

    Page<Products> findByProductNameLikeIgnoreCase(String keyword, Pageable pageDetails);

}
