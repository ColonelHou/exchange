package com.exchange.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 钱包 DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WalletDTO {

    private Long id;

    private String currency;

    private BigDecimal balance;

    private BigDecimal frozen;

    private BigDecimal available;

    @JsonProperty("created_at")
    private Long createdAt;

    @JsonProperty("updated_at")
    private Long updatedAt;
}
