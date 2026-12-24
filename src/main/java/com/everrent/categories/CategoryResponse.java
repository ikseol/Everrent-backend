package com.everrent.categories;

import lombok.Getter;

@Getter
public class CategoryResponse {

    private Long id;
    private String name;

    // 카테고리 객체를 제공하고, 제공된 카테고리 객체를 dto로 변환하기 위한 생성자.
    public CategoryResponse(Category c) {
        this.id = c.getId();
        this.name = c.getName();
    }
}
