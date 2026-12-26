package com.everrent.items;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;

@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "items")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Item {

    // Instant = 타임스탬프 + 타임존
    // LocalDate = 시분초 없는 날짜만 담음.
    // 특정 칼럼에 기본값을 넣은 이유 : NOT NULL 제약조건 위반 방지를 위함.

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column
    private Long ownerId;
    @Column
    private Long categoryId;
    @Column
    private String title;
    @Column
    private String description;
    @Column
    private String componentsDescription;
    @Column
    private String conditionDescription;
    @Column
    private Short conditionCheckLevel;
    @Column
    private String locationText;
    @Column
    private BigDecimal dailyPrice;
    @Column
    private BigDecimal depositAmount;
    @Column
    private Integer minRentalDays = 1;
    @Column
    private Integer maxRentalDays = 30;
    @Column
    private LocalDate availableFrom;
    @Column
    private LocalDate availableUntil;
    @Column
    private String visibilityStatus = "PUBLIC";
    @Column
    private String availabilityStatus = "AVAILABLE";
    @Column
    private Long version = 0L;
    @Column
    @CreatedDate
    private Instant createdAt;
    @Column
    @LastModifiedDate
    private Instant updatedAt;

    // ItemRequestDTO를 받아서 새로운 Item 엔티티 생성, ownerId는 웹 로그인 정보에서 받아옴
    public Item(ItemRequestDTO dto, Long ownerId) {
            this.ownerId = ownerId;
            this.categoryId = dto.getCategoryId();
            this.title = dto.getTitle();
            this.description = dto.getDescription();
            this.componentsDescription = dto.getComponentsDescription();
            this.conditionDescription = dto.getConditionDescription();
            this.conditionCheckLevel = dto.getConditionCheckLevel();
            this.locationText = dto.getLocationText();
            this.dailyPrice = dto.getDailyPrice();
            this.depositAmount = dto.getDepositAmount();

            // null이 들어올 경우 기본값 유지
            this.minRentalDays = (dto.getMinRentalDays() != null) ? dto.getMinRentalDays() : 1;
            this.maxRentalDays = (dto.getMaxRentalDays() != null) ? dto.getMaxRentalDays() : 30;

            this.availableFrom = dto.getAvailableFrom();
            this.availableUntil = dto.getAvailableUntil();

            this.visibilityStatus = (dto.getVisibilityStatus() != null) ? dto.getVisibilityStatus() : "PUBLIC";
            this.availabilityStatus = "AVAILABLE";
            this.version = 0L;
    }

    // itemEditRequestDTO를 받아서 필드를 업데이트
    // if문을 활용해서 널이 아닌 필드만 업데이트하고, 널인 필드의 값은 반영 안하고 그대로 유지
    public void edit(ItemEditRequestDTO dto) {

        if (dto.getCategoryId() != null) {
            this.categoryId = dto.getCategoryId();
        }
        if (dto.getTitle() != null) {
            this.title = dto.getTitle();
        }
        if (dto.getDescription() != null) {
            this.description = dto.getDescription();
        }
        if (dto.getComponentsDescription() != null) {
            this.componentsDescription = dto.getComponentsDescription();
        }
        if (dto.getConditionDescription() != null) {
            this.conditionDescription = dto.getConditionDescription();
        }
        if (dto.getConditionCheckLevel() != null) {
            this.conditionCheckLevel = dto.getConditionCheckLevel();
        }
        if (dto.getLocationText() != null) {
            this.locationText = dto.getLocationText();
        }
        if (dto.getDailyPrice() != null) {
            this.dailyPrice = dto.getDailyPrice();
        }
        if (dto.getDepositAmount() != null) {
            this.depositAmount = dto.getDepositAmount();
        }
        if (dto.getMinRentalDays() != null) {
            this.minRentalDays = dto.getMinRentalDays();
        }
        if (dto.getMaxRentalDays() != null) {
            this.maxRentalDays = dto.getMaxRentalDays();
        }
        if (dto.getAvailableFrom() != null) {
            this.availableFrom = dto.getAvailableFrom();
        }
        if (dto.getAvailableUntil() != null) {
            this.availableUntil = dto.getAvailableUntil();
        }
        if (dto.getVisibilityStatus() != null) {
            this.visibilityStatus = dto.getVisibilityStatus();
        }
        if (dto.getAvailabilityStatus() != null) {
            this.availabilityStatus = dto.getAvailabilityStatus();
        }
    }
}