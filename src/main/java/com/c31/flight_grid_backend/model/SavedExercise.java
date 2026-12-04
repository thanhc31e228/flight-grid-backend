package com.c31.flight_grid_backend.model;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SavedExercise {

    private String id;

    private String name;

    private Long createdAt;

    private Long updatedAt;

    private List<JsonNode> entries;
}