package com.example.coursework_danilov_v.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "roles")
public class Role extends BaseModel {

    @Column(nullable = false, unique = true)
    private String name;
}
