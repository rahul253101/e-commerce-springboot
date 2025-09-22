package com.ecommerce.project.payload;


import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@NoArgsConstructor
@ToString
public class CategoryDTO {
    @NotBlank
    @Size(min=3, message = "The value must atleast contain 3 characters!!")
    String categoryName;

    Long categoryId;

    public CategoryDTO(String categoryName){
        this.categoryName = categoryName;
    }
}
