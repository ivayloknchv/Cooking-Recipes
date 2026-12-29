package com.fmi.cooking.recipes.entity;

import java.time.LocalDateTime;
import java.util.List;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.validator.constraints.Length;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "recipes")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Recipe {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne
  @JoinColumn(name = "author_id", nullable = false)
  private User author;

  @Column(nullable = false)
  @Length(max = 80)
  private String name;

  @Column(name = "short_description", nullable = false)
  @Length(max = 256)
  private String shortDescription;

  @Column(name = "preparation_time_minutes", nullable = false)
  private Integer preparationTimeMinutes;

  @ElementCollection(targetClass = String.class, fetch = FetchType.EAGER)
  @CollectionTable(name = "products", joinColumns = @JoinColumn(name = "recipe_id"))
  @Column(name = "product", nullable = false)
  private List<String> products;

  @Column(name = "recipe_result_picture_url", nullable = false)
  private String recipeResultPictureURL;

  @Column(name = "long_description", nullable = false)
  @Length(max = 2048)
  private String longDescription;

  @ElementCollection(targetClass = String.class, fetch = FetchType.EAGER)
  @CollectionTable(name = "tags", joinColumns = @JoinColumn(name = "recipe_id"))
  @Column(name = "tag", nullable = false)
  private List<String> tags;

  @CreationTimestamp
  @Column(name = "created_at", nullable = false, updatable = false)
  private LocalDateTime createdAt;

  @UpdateTimestamp
  @Column(name = "modified_at")
  private LocalDateTime modifiedAt;

}
