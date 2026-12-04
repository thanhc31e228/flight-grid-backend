package com.c31.flight_grid_backend.dto.request;

import lombok.*;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateGridLabelRequest {

    private List<String> rowLabels;

    private List<String> colLabels;
}