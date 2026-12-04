package com.c31.flight_grid_backend.dto.response;

import lombok.*;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GridLabelResponse {

    private List<String> rowLabels;

    private List<String> colLabels;
}