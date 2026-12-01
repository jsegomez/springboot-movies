package com.jsegomez.movies.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "content_rating")
@Getter
@Setter
@NoArgsConstructor
public class ContentRatingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 10, unique = true)
    private String code;          // "G", "PG", "PG-13", "R", "NC-17"

    @Column(length = 150)
    private String description;   // "Mayores de 13 años"

    @Column(nullable = false)
    private boolean active = true;
}