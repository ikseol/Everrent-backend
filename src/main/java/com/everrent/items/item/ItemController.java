package com.everrent.items.item;

import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@AllArgsConstructor
public class ItemController {

    private final ItemService itemService;
    // 로그인 세션의 이메일을 활용해서 DB의 users 테이블을 조회하기 위해 사용
    private final JdbcTemplate jdbcTemplate;

    // 로그인 세션의 email로 userId를 추출하기위한 메소드
    public Long getUserId(Principal principal) {
        // principal을 이용해 로 그인 세션에 있는 이메일을 추출
        String email = principal.getName();
        // 로그인 세션의 이메일을 가지고 DB에 쿼리문을 보내 해당 이메일을 가지고 있는 유저 id를 추출해 반환
        return jdbcTemplate.queryForObject("SELECT id FROM users WHERE email = ?",Long.class, email);
    }

    // 물품 등록 API
    @PostMapping("/api/items")
    // Principal principal == 로그인 세션의 정보를 저장하는 객체, Spring Security가 현재 로그인한 사용자의 인증정보를 담는 객체
    public ResponseEntity<ItemResponseDTO> saveItem(Principal principal, @RequestBody ItemRequestDTO request) {
        if (principal == null) { // 만약 로그인 세션의 정보가 없다면 401 상태코드 반환
            return ResponseEntity.status(401).build();
        }

        // principal을 이용해 현재 로그인한 유저 id 추출
        Long ownerId = getUserId(principal);

        Item savedItem = itemService.saveItem(request, ownerId);
        // 저장 완료된 정보를 응답 DTO로 변환해 응답 준비
        ItemResponseDTO responseBody = new ItemResponseDTO(savedItem);
        // 201 Created 상태코드와 함께 어떻게 저장되었는지 응답 DTO를 함께 반환
        return ResponseEntity.status(201).body(responseBody);
    }

    // 물품 전체 조회 API
    @GetMapping("/api/items")
    // Principal principal == 로그인 세션의 정보를 저장하는 객체, Spring Security가 현재 로그인한 사용자의 인증정보를 담는 객체
    // 이메일 등을 포함함.
    public ResponseEntity<List<ItemResponseDTO>> allItems(Principal principal) {
        // 만약 로그인 세션의 정보가 없다면 401 상태코드 반환
        if (principal == null) {
            return ResponseEntity.status(401).build();
        }

        // principal을 이용해 현재 로그인한 유저 id 추출
        Long userId = getUserId(principal);

        List<ItemResponseDTO> itemList = itemService.allItems(userId);

        // 조회한 물품을 반환
        return ResponseEntity.ok().body(itemList);
    }

    // 물품 상세 정보 조회 API
    @GetMapping("/api/items/{itemId}")
    // URL의 itemId를 매개변수로 함.
    public ResponseEntity<ItemResponseDTO> itemDetail(
            @PathVariable Long itemId,
            Principal principal)
    {

        // principal을 이용해 현재 로그인한 유저 id 추출
        Long userId = getUserId(principal);

        // itemService의 itemDetail 메소드를 실행하고 그 반환값을 저장.
        ItemResponseDTO response = itemService.itemDetail(itemId, userId);

        // 반환된 ItemResponseDTO를 상태코드와 함께 반환.
        return ResponseEntity.ok().body(response);
    }

    // 내 물품 조회 API
    @GetMapping("/api/items/my")
    // Principal principal == 로그인 세션의 정보를 저장하는 객체, Spring Security가 현재 로그인한 사용자의 인증정보를 담는 객체
    // 이메일 등을 포함함.
    public ResponseEntity<List<ItemResponseDTO>> myItems(Principal principal) {
        // 만약 로그인 세션의 정보가 없다면 401 상태코드 반환
        if (principal == null) {
            return ResponseEntity.status(401).build();
        }

        // principal을 이용해 현재 로그인한 유저 id 추출
        Long userId = getUserId(principal);

        List<ItemResponseDTO> myItemList = itemService.myItems(userId);

        // 조회한 물품을 반환
        return ResponseEntity.ok().body(myItemList);
    }

    // 물품 수정
    @PutMapping("/api/items/{itemId}")
    public ResponseEntity<ItemResponseDTO> editItem(
            @PathVariable Long itemId,
            Principal principal,
            @RequestBody ItemEditRequestDTO dto) {
        // 만약 로그인 세션의 정보가 없다면 401 상태코드 반환
        if (principal == null) {
            return ResponseEntity.status(401).build();
        }

        // principal을 이용해 현재 로그인한 유저 id 추출
        Long userId = getUserId(principal);

        ItemResponseDTO response = itemService.editItem(itemId, userId, dto);

        return ResponseEntity.ok().body(response);
    }


    // 물품 삭제
    @DeleteMapping("/api/items/{itemId}")
    public ResponseEntity<String> deleteItem(
            @PathVariable Long itemId,
            Principal principal) {
        // 만약 로그인 세션의 정보가 없다면 401 상태코드 반환
        if (principal == null) {
            return ResponseEntity.status(401).build();
        }
        // principal을 이용해 현재 로그인한 유저 id 추출
        Long userId = getUserId(principal);

        // 서비스에서 리턴된 응답을 저장
        String response = itemService.deleteItem(itemId, userId);

        return ResponseEntity.ok().body(response);
    }
}
