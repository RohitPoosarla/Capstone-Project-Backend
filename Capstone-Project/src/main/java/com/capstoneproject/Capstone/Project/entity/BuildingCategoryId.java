package com.capstoneproject.Capstone.Project.entity;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BuildingCategoryId implements Serializable {

    @Column(name = "building_id")
    private Integer buildingId;

    @Column(name = "category_id")
    private Integer categoryId;
}