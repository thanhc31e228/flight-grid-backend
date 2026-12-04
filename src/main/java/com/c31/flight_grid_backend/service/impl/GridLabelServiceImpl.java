
package com.c31.flight_grid_backend.service.impl;

import com.c31.flight_grid_backend.dto.request.UpdateGridLabelRequest;
import com.c31.flight_grid_backend.dto.response.GridLabelResponse;
import com.c31.flight_grid_backend.entity.GridLabel;
import com.c31.flight_grid_backend.repository.GridLabelRepo;
import com.c31.flight_grid_backend.service.IGridLabelService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GridLabelServiceImpl
        implements IGridLabelService {

    private static final Long CONFIG_ID = 1L;

    private static final int SIZE = 10;

    // Cấu hình mặc định khi database chưa có dữ liệu
    private static final String DEFAULT_ROWS = "0123456789";

    private static final String DEFAULT_COLS = "0123456789";

    private final GridLabelRepo gridLabelRepo;

    // ==================== GET ====================

    @Override
    public GridLabelResponse getGridLabels() {

        return gridLabelRepo.findById(CONFIG_ID)
                .map(this::toResponse)
                .orElseGet(() -> GridLabelResponse.builder()
                        .rowLabels(
                                List.of(DEFAULT_ROWS.split(""))
                        )
                        .colLabels(
                                List.of(DEFAULT_COLS.split(""))
                        )
                        .build()
                );
    }

    // ==================== UPDATE ====================

    @Override
    @Transactional
    public GridLabelResponse updateGridLabels(
            UpdateGridLabelRequest request
    ) {

        if (request == null) {
            throw badRequest(
                    "Dữ liệu tọa độ không hợp lệ"
            );
        }

        List<String> rows = validateLabels(
                request.getRowLabels(),
                "hàng"
        );

        List<String> cols = validateLabels(
                request.getColLabels(),
                "cột"
        );

        // Nếu chưa tồn tại thì tạo bản ghi ID = 1
        GridLabel gridLabel = gridLabelRepo
                .findById(CONFIG_ID)
                .orElseGet(() -> GridLabel.builder()
                        .id(CONFIG_ID)
                        .build()
                );

        // Ghép thành chuỗi 10 chữ số để lưu database
        gridLabel.setRowLabels(
                String.join("", rows)
        );

        gridLabel.setColLabels(
                String.join("", cols)
        );

        GridLabel saved = gridLabelRepo.save(gridLabel);

        return toResponse(saved);
    }

    // ==================== VALIDATION ====================

    private List<String> validateLabels(
            List<String> labels,
            String type
    ) {

        if (labels == null || labels.size() != SIZE) {

            throw badRequest(
                    "Phải nhập đầy đủ 10 label " + type
            );
        }

        // Kiểm tra label null và định dạng
        for (String label : labels) {

            if (label == null
                    || !label.trim().matches("[0-9]")) {

                throw badRequest(
                        "Mỗi label " + type
                                + " phải là một chữ số từ 0 đến 9"
                );
            }
        }

        List<String> normalized = labels.stream()
                .map(String::trim)
                .toList();

        // Không được trùng label trong cùng danh sách
        if (new HashSet<>(normalized).size() != SIZE) {

            throw badRequest(
                    "Label " + type + " không được trùng nhau"
            );
        }

        return normalized;
    }

    // ==================== MAPPER ====================

    private GridLabelResponse toResponse(
            GridLabel gridLabel
    ) {

        return GridLabelResponse.builder()

                .rowLabels(
                        List.of(
                                gridLabel.getRowLabels().split("")
                        )
                )

                .colLabels(
                        List.of(
                                gridLabel.getColLabels().split("")
                        )
                )

                .build();
    }

    private ResponseStatusException badRequest(
            String message
    ) {

        return new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                message
        );
    }
}
