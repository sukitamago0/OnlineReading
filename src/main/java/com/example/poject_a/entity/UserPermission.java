package com.example.poject_a.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

@Getter
@Setter
@Entity
@Table(name = "user_permissions")
public class UserPermission {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "permissions_id", nullable = false)
    private Long id;

    @ColumnDefault("'nomal'")
    @Column(name = "permission_name", nullable = false, length = 50)
    private String permissionName;

    @Column(name = "description")
    private String description;

}