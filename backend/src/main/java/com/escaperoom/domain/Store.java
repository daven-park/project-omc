package com.escaperoom.domain;

import com.escaperoom.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "stores")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Store extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 50)
    private String region;

    @Column(nullable = false, length = 50)
    private String district;

    @Column(length = 200)
    private String address;

    @Column(name = "booking_url", nullable = false, length = 500)
    private String bookingUrl;

    @Enumerated(EnumType.STRING)
    @Column(name = "booking_type", nullable = false, length = 30)
    private BookingType bookingType;

    @OneToMany(mappedBy = "store")
    private List<Theme> themes = new ArrayList<>();

    @Builder
    public Store(String name, String region, String district,
                 String address, String bookingUrl, BookingType bookingType) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Store name must not be blank");
        }
        if (bookingUrl == null || bookingUrl.isBlank()) {
            throw new IllegalArgumentException("Booking URL must not be blank");
        }
        this.name = name;
        this.region = region;
        this.district = district;
        this.address = address;
        this.bookingUrl = bookingUrl;
        this.bookingType = bookingType != null ? bookingType : BookingType.NAVER;
    }

    public enum BookingType {
        NAVER, CUSTOM
    }
}
