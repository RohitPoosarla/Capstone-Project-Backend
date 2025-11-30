package com.capstoneproject.Capstone.Project.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "Building_Categories")
@Getter
@Setter
@NoArgsConstructor
public class BuildingCategory {

    @EmbeddedId
    private BuildingCategoryId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("buildingId")
    @JoinColumn(name = "building_id")
    @JsonBackReference(value = "building-buildingCategory")
    private Building building;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("categoryId")
    @JoinColumn(name = "category_id")
    @JsonBackReference(value = "category-buildingCategory")
    private Category category;

    @Column(name = "is_active")
    private Boolean isActive = true;
}