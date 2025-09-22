package com.ecommerce.project.security.service;

import com.ecommerce.project.model.User;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.Objects;

@Data
@NoArgsConstructor
public class UserDetailsImp implements UserDetails {

    private static final long serialVersionUID = 1L;
    public Long id;
    public String userName;
    @JsonIgnore
    public String userPassword;
    public String userEmail;
    public Collection<? extends GrantedAuthority> authorities;

    public UserDetailsImp(Long id, String userName, String userPassword, String userEmail, Collection<? extends GrantedAuthority> authorities) {
        this.id = id;
        this.userName = userName;
        this.userPassword = userPassword;
        this.userEmail = userEmail;
        this.authorities = authorities;
    }

    public static UserDetailsImp build(User user){

        List<SimpleGrantedAuthority> userAuthorities = user.getRoles().stream().map(role -> new SimpleGrantedAuthority(role.getRoleName().name())).toList();
        return new UserDetailsImp(user.getUserId(),user.getUserName(), user.getUserPassword(), user.getUserEmail(),userAuthorities);
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return userPassword;
    }

    @Override
    public String getUsername() {
        return userName;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        UserDetailsImp that = (UserDetailsImp) o;
        return Objects.equals(id, that.id) && Objects.equals(userName, that.userName) && Objects.equals(userPassword, that.userPassword) && Objects.equals(userEmail, that.userEmail) && Objects.equals(authorities, that.authorities);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, userName, userPassword, userEmail, authorities);
    }
}
