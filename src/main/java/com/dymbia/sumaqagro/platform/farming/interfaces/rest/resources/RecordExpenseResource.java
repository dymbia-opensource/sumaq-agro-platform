package com.dymbia.sumaqagro.platform.farming.interfaces.rest.resources;

import com.dymbia.sumaqagro.platform.farming.domain.model.valueobjects.ExpenseCategory;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Registers one expense in a campaign ledger, with fields specific to its category. */
public record RecordExpenseResource(
        @NotNull ExpenseCategory category,
        LocalDate expenseDate,
        String clientSyncId,
        @Schema(description = "Required for INPUTS") String inputName,
        @Schema(description = "Required for INPUTS") BigDecimal quantity,
        @Schema(description = "Required for INPUTS") BigDecimal unitPrice,
        @Schema(description = "Required for LABOR") String activity,
        @Schema(description = "Required for LABOR") Integer workers,
        @Schema(description = "Required for LABOR") Integer days,
        @Schema(description = "Required for LABOR") BigDecimal dailyWage,
        @Schema(description = "Required for FREIGHT") String route,
        @Schema(description = "Required for FREIGHT") BigDecimal cost
) {
}
