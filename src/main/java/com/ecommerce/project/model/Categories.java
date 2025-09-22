package com.ecommerce.project.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
//@AllArgsConstructor
@ToString
public class Categories {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    Long categoryId;

    @NotBlank
    @Size(min=3, message = "The value must at least contain 3 characters!!")
    String categoryName;
    @JsonIgnore
    @OneToMany(mappedBy = "productCategory")
    List<Products> products;


    public Categories(String categoryName) {
        this.categoryName = categoryName;
    }

}
