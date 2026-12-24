package com.everrent.categories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
    // 사용 가능한 카테고리 전체 조회
    List<Category> findAllByIsActiveTrue();

    // 특정 ID를 가진 카테고리 단건 조회 -> findById  ==  JpaRepository 상속 시 기본 구현.
}
