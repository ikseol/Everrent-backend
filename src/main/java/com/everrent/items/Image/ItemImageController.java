package com.everrent.items.Image;

import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.security.Principal;
import java.util.List;

@RestController
@AllArgsConstructor
public class ItemImageController {

    private final ItemImageService itemImageService;
    private final JdbcTemplate jdbcTemplate;

    @PostMapping("/api/items/{itemId}/images")
    public ResponseEntity<ItemImage> saveImage(
            Principal principal,  // 스프링 시큐리티의 로그인 정보 저장하는 클래스
            @PathVariable Long itemId,  // 경로 변수로 itemId를 받음
            @RequestParam List<MultipartFile> images // RequestParam으로 업로드될 이미지를 List로 받음.
    ) throws IOException {
        if (principal == null) { // 만약 로그인 세션의 정보가 없다면 401 상태코드 반환 (로그인검증)
            return ResponseEntity.status(401).build();
        }

        // principal을 이용해 로그인 세션에 있는 이메일을 추출
        String email = principal.getName();
        // 로그인 세션의 이메일을 가지고 DB에 쿼리문을 보내 해당 이메일을 가지고 있는 유저 id를 추출해 저장
        Long ownerId = jdbcTemplate.queryForObject("SELECT id from users where email = ?", Long.class, email);

        // itemImageService의 메소드 호출해 저장
        ItemImage itemImage = itemImageService.saveItemImage(itemId, ownerId, images);

        // 무엇이 저장되었는지 반환
        return ResponseEntity.ok().body(itemImage);
    }

    @DeleteMapping("/api/items/{itemId}/images/{sortOrder}")
    public ResponseEntity<String> deleteImage(
            @PathVariable Long itemId,
            @PathVariable Integer sortOrder,
            Principal principal
    ) {
        if (principal == null) { // 만약 로그인 세션의 정보가 없다면 401 상태코드 반환 (로그인검증)
            return ResponseEntity.status(401).build();
        }
        // principal을 이용해 로그인 세션에 있는 이메일을 추출
        String email = principal.getName();
        // 로그인 세션의 이메일을 가지고 DB에 쿼리문을 보내 해당 이메일을 가지고 있는 유저 id를 추출해 저장
        Long ownerId = jdbcTemplate.queryForObject("SELECT id from users where email = ?", Long.class, email);

        String response = itemImageService.deleteImage(itemId, ownerId, sortOrder);

        return ResponseEntity.ok().body(response);
    }

    // 이미지 순서 수정
    @PutMapping("/api/items/{itemId}/images/sortOrder")
    public ResponseEntity<String> changeImageSort(
            @PathVariable Long itemId,
            Principal principal,
            @RequestBody ItemImageRequestDTO dto
    ) {
        if (principal == null) { // 만약 로그인 세션의 정보가 없다면 401 상태코드 반환 (로그인검증)
            return ResponseEntity.status(401).build();
        }
        // principal을 이용해 로그인 세션에 있는 이메일을 추출
        String email = principal.getName();
        // 로그인 세션의 이메일을 가지고 DB에 쿼리문을 보내 해당 이메일을 가지고 있는 유저 id를 추출해 저장
        Long ownerId = jdbcTemplate.queryForObject("SELECT id from users where email = ?", Long.class, email);

        String response = itemImageService.changeImageSort(itemId, ownerId, dto);

        return ResponseEntity.ok().body(response);
    }
}
