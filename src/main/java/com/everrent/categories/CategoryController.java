package com.everrent.categories;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;


@RestController
public class CategoryController {

    @Autowired
    CategoryService categoryService;

    // 하나의 카테고리 조회
    @GetMapping("/api/categories/{id}")
    public ResponseEntity<CategoryResponse> getOneCategory(@PathVariable("id") Long id) {
        // categoryService.getOneCategory(id) 실행 결과 나온 optional 카테고리에 값이 존재하면 그대로 변수에 저장
        // 만약 존재하지 않으면 ResponseStatusException 예외를 발생시켜 404 상태코드와 오류메시지를 출력
        Category category = categoryService.getOneCategory(id);

        // 카테고리를 DTO로 변환
        CategoryResponse responseBody = new CategoryResponse(category);

        // 변환된 DTO를 ReponseEntity에 담아 200 ok + 단일 카테고리를 보냄
        return ResponseEntity.ok().body(responseBody);
    }


    // 활성 카테고리 전체 조회
    @GetMapping("/api/categories")
    public ResponseEntity<List<CategoryResponse>> getAllCategories() {
        // 서비스에서 받아 온 카테고리 리스트를 저장
        List<Category> categoryList = categoryService.getAllCategories();

        // 저장한 카테고리 리스트를 카테고리 Response DTO로 변환하고 저장
        List<CategoryResponse> responseBody = categoryList.stream().map(CategoryResponse::new).toList();

        // 만약 변환된 responseBody가 비어있다면 활성화된 카테고리가 없음 -> 오류 발생 혹은 빈 리스트 반환
        // 404 not found 상태코드와 오류 발생을 원하면 추후 아래 if문을 수정
        //if (responseBody.isEmpty()) {
        //    throw new RuntimeException();
        //}

        // 변환된 DTO를 ReponseEntity에 담아 200 OK 상태코드와 리스트를 보냄 (활성 카테고리가 없으면 빈 리스트 반환)
        return ResponseEntity.ok().body(responseBody);
    }
}
