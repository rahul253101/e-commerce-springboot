package com.ecommerce.project.security.request;

import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(uniqueConstraints = {@UniqueConstraint(columnNames = "userName"),
        @UniqueConstraint(columnNames = "emailId")})
public class SignUpRequest {
    @NotBlank
    @Size(min=3, max=15, message = "minimum size: 3 maximum size: 15")
    public String userName;
    @NotBlank
    @Size(min=11, max=25, message = "minimum size: 11 maximum size: 25")
    public String userEmail;
    public Set<String> userRoles;
    @NotBlank
    public String userPassword;

}
