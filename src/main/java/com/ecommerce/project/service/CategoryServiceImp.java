package com.ecommerce.project.service;

import com.ecommerce.project.exception.ApiException;
import com.ecommerce.project.exception.ResourcesNotFoundException;
import com.ecommerce.project.model.Categories;
import com.ecommerce.project.payload.CategoryDTO;
import com.ecommerce.project.payload.CategoryResponse;
import com.ecommerce.project.repository.CategoryRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CategoryServiceImp implements CategoryService{

//    private final List<Category> categories = new ArrayList<>();
//    private Long index = 1L;
    @Autowired
    private CategoryRepository categoryRepository;
    @Autowired
    ModelMapper modelMapper;

    @Override
    public CategoryDTO createCategory(CategoryDTO categoryDto) {
//        category.setCategoryId(index++);

        Categories categories = modelMapper.map(categoryDto, Categories.class);
        Categories res = categoryRepository.findByCategoryName(categories.getCategoryName());
        if(res != null){    
            throw new ApiException("name already exists!!");
        }
        //save method returns obj by default.
        Categories x = categoryRepository.save(categories);
//        categories.add(category);
        System.out.println("in");
        return modelMapper.map(x,CategoryDTO.class);
    }

    @Override
    public CategoryResponse getAllCategories(Integer pageNumber, Integer pageSize, String sortBy, String sortOrder) {
        long count =  categoryRepository.count();

        if(count==0){
            throw new ApiException("Empty!!");
        }
        Sort sort = sortOrder.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable  pageDetails = PageRequest.of(pageNumber,pageSize,sort);

        Page<Categories> categoryPage = categoryRepository.findAll(pageDetails);
        List<CategoryDTO> result = categoryPage.getContent().stream().
                map(categories -> modelMapper.map(categories,CategoryDTO.class)).toList();

//       return categoryRepository.findAll();
        CategoryResponse ans = new CategoryResponse();
        ans.setResponse(result);
        ans.setPageNumber(categoryPage.getNumber());
        ans.setPageSize(pageDetails.getPageSize());
        ans.setTotalElements(categoryPage.getTotalElements());
        ans.setTotalPages(categoryPage.getTotalPages());
        ans.setLastPage(categoryPage.isLast());
        return ans;
    }

    @Override
    public CategoryDTO deleteCategory(Long categoryId) {
//        Category res = categories.stream().filter(c -> c.getCategoryId().equals(categoryId)).findFirst()
//                .orElse(null);


//        if(res == null){
//            System.out.println("in");
//           return "There is no category with the given id!!";
//            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "resource not found");
//        }

//        Category res = categoryRepository.findAll().stream()
//                .filter(c -> c.getCategoryId().equals(categoryId))
//                .findFirst()
//                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "resource not found"));

        Optional<Categories> x = categoryRepository.findById(categoryId);
        Categories res = x.orElseThrow(()->new ResourcesNotFoundException(categoryId,"category","category"));
//        categories.remove(res);
        categoryRepository.delete(res);

        return modelMapper.map(res,CategoryDTO.class);
    }

    @Override
    public CategoryDTO updateCategory(Long categoryId, CategoryDTO categoryDTO) {

        Categories categories = modelMapper.map(categoryDTO, Categories.class);

        Categories res = categoryRepository.findAll().stream()
                .filter(c -> c.getCategoryId().equals(categoryId))
                .findFirst()
                .orElseThrow(() -> new ResourcesNotFoundException(categoryId,"category", categories.toString()));


        Categories res2 = categoryRepository.findByCategoryName(categories.getCategoryName());

        if(res2 != null){
            throw new ApiException("name already exists!!");
        }

        res.setCategoryName(categories.getCategoryName());
        categoryRepository.save(res);
        return categoryDTO;
    }
}
