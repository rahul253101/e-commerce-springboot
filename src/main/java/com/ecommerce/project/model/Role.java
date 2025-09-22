package com.ecommerce.project.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Entity
@AllArgsConstructor
@NoArgsConstructor
public class Role {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long roleId;
    @Enumerated(EnumType.STRING)
    public AppRoles roleName;
    @ManyToMany(cascade = {CascadeType.ALL}, mappedBy = "roles")
    public Set<User> usersRole;
    public Role(AppRoles roleName) {
        this.roleName = roleName;
    }

    public Long getRoleId() {
        return roleId;
    }

    public void setRoleId(Long roleId) {
        this.roleId = roleId;
    }

    public AppRoles getRoleName() {
        return roleName;
    }

    public void setRoleName(AppRoles roleName) {
        this.roleName = roleName;
    }

    public Set<User> getUsersRole() {
        return usersRole;
    }

    public void setUsersRole(Set<User> usersRole) {
        this.usersRole = usersRole;
    }
}
