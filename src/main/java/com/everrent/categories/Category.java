package com.everrent.categories;

import jakarta.persistence.*;
import lombok.Getter;

@Entity
@Table(name = "categories") // DB 테이블명과 통일시키기 위함
@Getter
public class Category {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column
    private String name;

    @Column
    private Boolean isActive = true;
}