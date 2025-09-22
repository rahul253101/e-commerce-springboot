package com.ecommerce.project.service;

import com.ecommerce.project.exception.ApiException;
import com.ecommerce.project.exception.ResourcesNotFoundException;
import com.ecommerce.project.model.Cart;
import com.ecommerce.project.model.CartItem;
import com.ecommerce.project.model.Categories;
import com.ecommerce.project.model.Products;
import com.ecommerce.project.payload.ProductDTO;
import com.ecommerce.project.payload.ProductsResponse;
import com.ecommerce.project.repository.CartItemRepository;
import com.ecommerce.project.repository.CartRepository;
import com.ecommerce.project.repository.CategoryRepository;
import com.ecommerce.project.repository.ProductRepository;
import jakarta.transaction.Transactional;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
public class ProductServiceImp implements ProductService{

    @Autowired
    ProductRepository productRepository;
    @Autowired
    ModelMapper modelMapper;
    @Autowired
    CartItemRepository cartItemRepository;
    @Autowired
    CategoryRepository categoryRepository;
    @Autowired
    CartRepository cartRepository;
    @Autowired
    FileService fileService;
    @Value("${product.image}")
    String path;
    @Override
    public ProductsResponse getAllProducts(int pageNumber, int pageSize, String sortBy, String sortOrder) {
//        List<Products> result1 = productRepository.findAll();
        Sort sortByAndOrder = sortOrder.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageDetails = PageRequest.of(pageNumber, pageSize, sortByAndOrder);

        Page<Products> contents1 = productRepository.findAll(pageDetails);

        List<Products> contents2 = contents1.getContent();


        List<ProductDTO> result2 = contents2.stream().map(product -> modelMapper.map(product,ProductDTO.class)).toList();
        if(result2.isEmpty()){
            throw new ApiException("Empty!!");
        }
        ProductsResponse productsResponse = new ProductsResponse();
        productsResponse.setProducts(result2);
        productsResponse.setPageNumber(contents1.getNumber());
        productsResponse.setPageSize(contents1.getSize());
        productsResponse.setTotalElements(contents1.getTotalElements());
        productsResponse.setTotalPages(contents1.getTotalPages());
        productsResponse.setLastPage(contents1.isLast());
        return productsResponse;
    }

    @Override
    public ProductDTO createProduct(ProductDTO productDTO, Long categoryId) {

        Categories result1 = categoryRepository.findById(categoryId).orElseThrow(()->new ResourcesNotFoundException("category","categoryId", String.valueOf(categoryId)));
        boolean isProductPresent = false;

        List<Products> products = result1.getProducts();

        for(Products res: products){
            if (res.getProductName().equals(productDTO.getProductName())) {
                isProductPresent = true;
                break;
            }
        }
        if(!isProductPresent){
            Products result2 = modelMapper.map(productDTO,Products.class);
            result2.setProductSpecialPrice(result2.getProductPrice(), result2.getProductDiscount());
            result2.setProductCategory(result1);
            productRepository.save(result2);
            return modelMapper.map(result2,ProductDTO.class);
        }
        throw new ApiException("This product exists");

    }

    @Override
    public ProductsResponse getProductsByCategory(int pageNumber, int pageSize, String sortBy, String sortOrder, Long categoryId) {
        Categories result1 = categoryRepository.findById(categoryId).orElseThrow(()->new ResourcesNotFoundException("category","categoryId", String.valueOf(categoryId)));
//        List<Products> result2 = productRepository.findByProductCategoryOrderByProductPrice(result1);

        Sort sortByAndOrder = sortOrder.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageDetails = PageRequest.of(pageNumber, pageSize, sortByAndOrder);

        Page<Products> contents1 = productRepository.findByProductCategoryOrderByProductPrice(result1,pageDetails);

        List<Products> contents2 = contents1.getContent();

        if(contents2.isEmpty()){
            throw new ApiException("Empty!!");
        }
        List<ProductDTO> result3 = contents2.stream().map(product -> modelMapper.map(product,ProductDTO.class)).toList();
        ProductsResponse productsResponse = new ProductsResponse();
        productsResponse.setProducts(result3);
        productsResponse.setPageNumber(contents1.getNumber());
        productsResponse.setPageSize(contents1.getSize());
        productsResponse.setTotalElements(contents1.getTotalElements());
        productsResponse.setTotalPages(contents1.getTotalPages());
        productsResponse.setLastPage(contents1.isLast());
        return productsResponse;
    }

    @Override
    public ProductsResponse getAllProductsByKeyword(int pageNumber, int pageSize, String sortBy, String sortOrder, String keyword) {
//        List<Products> result1 = productRepository.findByProductNameLikeIgnoreCase("%"+keyword+"%", pageDetails);

        Sort sortByAndOrder = sortOrder.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageDetails = PageRequest.of(pageNumber, pageSize, sortByAndOrder);

        Page<Products> contents1 = productRepository.findByProductNameLikeIgnoreCase("%"+keyword+"%",pageDetails);

        List<Products> contents2 = contents1.getContent();

        List<ProductDTO> result2 = contents2.stream().map(product -> modelMapper.map(product,ProductDTO.class)).toList();

        if(contents2.isEmpty()){
            throw new ApiException("Empty!!");
        }
        ProductsResponse productsResponse = new ProductsResponse();
        productsResponse.setProducts(result2);
        productsResponse.setPageNumber(contents1.getNumber());
        productsResponse.setPageSize(contents1.getSize());
        productsResponse.setTotalElements(contents1.getTotalElements());
        productsResponse.setTotalPages(contents1.getTotalPages());
        productsResponse.setLastPage(contents1.isLast());
        return productsResponse;
    }

    public ProductDTO updateProduct(ProductDTO productDTO, Long productId){
        Products result1 = productRepository.findById(productId).orElseThrow(()->new ResourcesNotFoundException("product","ProductId",String.valueOf(productId)));
        Products updatedProduct = modelMapper.map(productDTO,Products.class);



        if(updatedProduct.getProductCategory() != null){
            Categories categories = categoryRepository.findById(updatedProduct.getProductCategory().getCategoryId()).orElseThrow(()->
                    new ResourcesNotFoundException("product","ProductId",updatedProduct.getProductCategory().getCategoryId().toString()));
            result1.setProductCategory(updatedProduct.getProductCategory());
        }
        if(updatedProduct.getProductName() != null){
            result1.setProductName(updatedProduct.getProductName());
        }

        if(updatedProduct.getProductPrice() != null){
            result1.setProductPrice(updatedProduct.getProductPrice());
        }

        if(updatedProduct.getProductDiscount() != null){
            result1.setProductDiscount(updatedProduct.getProductDiscount());
            result1.setProductSpecialPrice(result1.getProductPrice() - (result1.getProductDiscount() * (0.01) * result1.getProductPrice()));
        }

//        if(updatedProduct.getProductQuantity() != null){
//            if(updatedProduct.getProductQuantity() == 0){
//                this.deleteProduct(productId);
//                return modelMapper.map(result1,ProductDTO.class);
//
//            }else{
//                result1.setProductQuantity(updatedProduct.getProductQuantity());
//            }
//
//        }


        // productId,updatedProduct,
        List<Cart> carts = cartRepository.findCartByProductId(productId);
        System.out.println(carts);

        carts.forEach(cart -> {
            cart.getCartItems().forEach(cartItem -> {
                if(Objects.equals(cartItem.getProduct().getProductId(), productId)){
                    System.out.println("yep it is in");
                    Products product = cartItem.getProduct();
                    product.setProductName(updatedProduct.getProductName());
                    product.setProductCategory(updatedProduct.getProductCategory());
                    product.setProductPrice(updatedProduct.getProductPrice());
                    product.setProductDiscount(updatedProduct.getProductDiscount());
                    product.setProductSpecialPrice(product.getProductPrice() - (product.getProductDiscount() * (0.01) * product.getProductPrice()));
                    cartItem.setProduct(product);
                    Double cartItemPreviousPrice = cartItem.getPrice();
                    cartItem.setDiscount(product.getProductDiscount());
                    cartItem.setPrice(product.getProductSpecialPrice());
                    cart.setTotalPrice(cart.getTotalPrice() - (Math.abs(cartItem.getPrice() - cartItemPreviousPrice) * cartItem.getQuantity()));
                    cartItemRepository.save(cartItem);
                    cartRepository.save(cart);
                }
            });

        });


        // ALWAYS SAVE THE UPDATED OBJ SO THIS CHANGE IS REFLECTED IN THE DATABASE.
        productRepository.save(result1);
        return modelMapper.map(result1, ProductDTO.class);
    }

    @Override
    public ProductDTO updateProductImage(Long productId, MultipartFile image) throws IOException {

        Products result1 = productRepository.findById(productId).orElseThrow(()->new
                ResourcesNotFoundException("product","ProductId",String.valueOf(productId)));


        String FileName = fileService.uploadFile(path,image);

        result1.setProductImage(FileName);

        productRepository.save(result1);

        return modelMapper.map(result1, ProductDTO.class);
    }


    @Transactional
    @Override
    public ProductDTO deleteProduct(Long productId){
        Products result1 = productRepository.findById(productId).orElseThrow(()->new ResourcesNotFoundException("product","ProductId",String.valueOf(productId)));

        List<Cart> carts = cartRepository.findCartByProductId(productId);

        List<CartItem> cartItems = new ArrayList<>();
        List<Cart> cartList = new ArrayList<>();
        carts.forEach(cart -> {
            cart.getCartItems().forEach(cartItem -> {
                if(Objects.equals(cartItem.getProduct().getProductId(), productId)){
                    System.out.println(cartItem.getPrice());
                    cart.setTotalPrice(cart.getTotalPrice() - (cartItem.getPrice() * cartItem.getQuantity()));
                    System.out.println(cartItem);
                    if(!cartList.contains(cart)){
                        cartList.add(cart);
                    }
                    // removing the relationships
                    cartItem.setCart(null);
                    cartItem.setProduct(null);

                    cartItems.add(cartItem);
                }
            });
            // removing the relationships
            cart.getCartItems().removeAll(cartItems);

        });

        // in one-to-many relationship we have to delete the many side of relation first.
        cartItemRepository.deleteAll(cartItems);
        cartRepository.saveAll(cartList);
        productRepository.delete(result1);

        return modelMapper.map(result1,ProductDTO.class);
    }
}
