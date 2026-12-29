package com.fmi.cooking.recipes.entity;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.validator.constraints.Length;

import com.fmi.cooking.recipes.vo.Gender;
import com.fmi.cooking.recipes.vo.UserRole;
import com.fmi.cooking.recipes.vo.UserValidity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "users")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "display_name", nullable = false)
  @Length(max = 64)
  private String displayName;

  @Column(nullable = false, unique = true)
  @Length(max = 15)
  private String username;

  @Column(nullable = false)
  @Length(min = 8)
  private String password;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private Gender gender;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private UserRole role;

  @Column(name = "profile_picture_url", nullable = false)
  private String profilePictureURL;

  @Column
  @Length(max = 512)
  private String description;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private UserValidity validity;

  @CreationTimestamp
  @Column(name = "registered_at", nullable = false, updatable = false)
  private LocalDateTime registeredAt;

  @UpdateTimestamp
  @Column(name = "modified_at")
  private LocalDateTime modifiedAt;
}
