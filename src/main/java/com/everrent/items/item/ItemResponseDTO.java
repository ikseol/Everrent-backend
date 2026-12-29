package com.everrent.items.item;

import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Getter
@NoArgsConstructor
public class ItemResponseDTO {

    // 빠진 칼럼 : version

    private Long id;
    private Long ownerId;
    private Long categoryId;
    private String title;
    private String description;
    private String componentsDescription;
    private String conditionDescription;
    private Short conditionCheckLevel;
    private String locationText;
    private BigDecimal dailyPrice;
    private BigDecimal depositAmount;
    private Integer minRentalDays;
    private Integer maxRentalDays;
    private LocalDate availableFrom;
    private LocalDate availableUntil;
    private String visibilityStatus;
    private String availabilityStatus;
    private Instant createdAt;
    private Instant updatedAt;

    // ItemImage의 URL까지 같이 제공하기 위해서 추가
    private List<String> imageUrls;

    // Item 객체를 받아서 응답 DTO를 만들기 위한 생성자.
    public ItemResponseDTO(Item item) {
        this.id = item.getId();
        this.ownerId = item.getOwnerId();
        this.categoryId = item.getCategoryId();
        this.title = item.getTitle();
        this.description = item.getDescription();
        this.componentsDescription = item.getComponentsDescription();
        this.conditionDescription = item.getConditionDescription();
        this.conditionCheckLevel = item.getConditionCheckLevel();
        this.locationText = item.getLocationText();
        this.dailyPrice = item.getDailyPrice();
        this.depositAmount = item.getDepositAmount();
        this.minRentalDays = item.getMinRentalDays();
        this.maxRentalDays = item.getMaxRentalDays();
        this.availableFrom = item.getAvailableFrom();
        this.availableUntil = item.getAvailableUntil();
        this.visibilityStatus = item.getVisibilityStatus();
        this.availabilityStatus = item.getAvailabilityStatus();
        this.createdAt = item.getCreatedAt();
        this.updatedAt = item.getUpdatedAt();
    }

    // Item 객체와 ItemImage 리스트를 받아서 응답 DTO를 만들기 위한 생성자 (메소드 오버로딩)
    public ItemResponseDTO(Item item, List<String> imageList) {
        this.id = item.getId();
        this.ownerId = item.getOwnerId();
        this.categoryId = item.getCategoryId();
        this.title = item.getTitle();
        this.description = item.getDescription();
        this.componentsDescription = item.getComponentsDescription();
        this.conditionDescription = item.getConditionDescription();
        this.conditionCheckLevel = item.getConditionCheckLevel();
        this.locationText = item.getLocationText();
        this.dailyPrice = item.getDailyPrice();
        this.depositAmount = item.getDepositAmount();
        this.minRentalDays = item.getMinRentalDays();
        this.maxRentalDays = item.getMaxRentalDays();
        this.availableFrom = item.getAvailableFrom();
        this.availableUntil = item.getAvailableUntil();
        this.visibilityStatus = item.getVisibilityStatus();
        this.availabilityStatus = item.getAvailabilityStatus();
        this.createdAt = item.getCreatedAt();
        this.updatedAt = item.getUpdatedAt();
        this.imageUrls = imageList;
    }
}