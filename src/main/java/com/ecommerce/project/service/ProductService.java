package com.ecommerce.project.service;

import com.ecommerce.project.payload.ProductDTO;
import com.ecommerce.project.payload.ProductsResponse;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface ProductService {
    ProductsResponse getAllProducts(int pageNumber, int pageSize, String sortBy, String sortOrder);

    ProductDTO createProduct(ProductDTO productDTO, Long categoryId);

    ProductsResponse getProductsByCategory(int pageNumber, int pageSize, String sortBy, String sortOrder, Long categoryId);

    ProductsResponse getAllProductsByKeyword(int pageNumber, int pageSize, String sortBy, String sortOrder, String keyword);

    ProductDTO deleteProduct(Long productId);

    ProductDTO updateProduct(ProductDTO productDTO, Long productId);

    ProductDTO updateProductImage(Long productId, MultipartFile file) throws IOException;
}
