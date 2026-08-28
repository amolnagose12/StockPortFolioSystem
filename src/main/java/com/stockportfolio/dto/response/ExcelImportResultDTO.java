package com.stockportfolio.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExcelImportResultDTO {

    private int totalRows;
    private int successfulImports;
    private int failedImports;

    @Builder.Default
    private List<String> errors = new ArrayList<>();

    @Builder.Default
    private List<HoldingResponseDTO> importedHoldings = new ArrayList<>();
}
