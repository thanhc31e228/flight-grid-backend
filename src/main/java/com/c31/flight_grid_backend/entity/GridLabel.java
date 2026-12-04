package com.c31.flight_grid_backend.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "grid_labels")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GridLabel {

    @Id
    private Long id;

    @Column(
            name = "row_labels",
            nullable = false,
            length = 10
    )
    private String rowLabels;

    @Column(
            name = "col_labels",
            nullable = false,
            length = 10
    )
    private String colLabels;
}