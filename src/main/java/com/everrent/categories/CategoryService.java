package com.everrent.categories;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class CategoryService {

    @Autowired
    private CategoryRepository categoryRepository;

    // 카테고리 단건 조회 -> 반환 : 카테고리 객체 한건
    public Category getOneCategory(Long categoryId) {
        // 컨트롤러에서 받은 categoryId로 카테고리 한 건을 조회하고 바로 리턴
        // 만약 그런 ID를 가진 카테고리가 없다면 404와 에러 메시지 반환
        return categoryRepository.findById( categoryId ).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "존재하지 않는 카테고리ID 입니다.")
        );
    }

    // 활성 카테고리 전체 조회 -> 반환 : 리스트 형태의 카테고리 객체들
    public List<Category> getAllCategories() {
        return categoryRepository.findAllByIsActiveTrue();
    }
}