package com.yourname.codementor.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class User {
   @Id
   @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

   @Column(unique = true)
    private String telegramId;

   private String username;
   private String firstName;
   private String lastName;

   private LocalDateTime createdAt;
   private LocalDateTime lastActiveAt;

   private Integer streakDays = 0;
   private Integer totalPoints = 0;

   //Конструкторы
   public User() {}

   public User(String telegramId, String username) {
      this.telegramId = telegramId;
      this.username = username;
      this.createdAt = LocalDateTime.now();
   }

//   // Геттеры и сеттеры
//   public Long getId() { return  id; }
//   public void setId(Long id) { this.id = id; }


   public Long getId() {
      return id;
   }

   public void setId(Long id) {
      this.id = id;
   }

   public String getTelegramId() {
      return telegramId;
   }

   public void setTelegramId(String telegramId) {
      this.telegramId = telegramId;
   }

   public String getUsername() {
      return username;
   }

   public void setUsername(String username) {
      this.username = username;
   }

   public String getFirstName() {
      return firstName;
   }

   public void setFirstName(String firstName) {
      this.firstName = firstName;
   }

   public String getLastName() {
      return lastName;
   }

   public void setLastName(String lastName) {
      this.lastName = lastName;
   }

   public LocalDateTime getCreatedAt() {
      return createdAt;
   }

   public void setCreatedAt(LocalDateTime createdAt) {
      this.createdAt = createdAt;
   }

   public LocalDateTime getLastActiveAt() {
      return lastActiveAt;
   }

   public void setLastActiveAt(LocalDateTime lastActiveAt) {
      this.lastActiveAt = lastActiveAt;
   }

   public Integer getStreakDays() {
      return streakDays;
   }

   public void setStreakDays(Integer streakDays) {
      this.streakDays = streakDays;
   }

   public Integer getTotalPoints() {
      return totalPoints;
   }

   public void setTotalPoints(Integer totalPoints) {
      this.totalPoints = totalPoints;
   }
}
