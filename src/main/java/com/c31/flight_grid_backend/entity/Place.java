package com.c31.flight_grid_backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "places")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Place {

    @Id
    @Column(length = 36)
    private String id;

    // Tên hiển thị
    @Column(nullable = false, length = 255)
    private String name;

    // Tên địa điểm đầy đủ
    @Column(name = "location_name", length = 255)
    private String locationName;

    // Người chỉ huy
    @Column(length = 255)
    private String commander;

    @Column(length = 30)
    private String phone;

    @Column(nullable = false)
    private Double lat;

    @Column(nullable = false)
    private Double lng;

    @PrePersist
    public void prePersist() {
        if (id == null) {
            id = UUID.randomUUID().toString();
        }
    }
}