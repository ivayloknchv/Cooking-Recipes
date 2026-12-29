package com.fmi.cooking.recipes.dao;

import org.springframework.data.jpa.repository.JpaRepository;

import com.fmi.cooking.recipes.entity.Recipe;

public interface RecipeRepository extends JpaRepository<Recipe, Long> {
}
