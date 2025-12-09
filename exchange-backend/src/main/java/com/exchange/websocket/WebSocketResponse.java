package com.exchange.websocket;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * WebSocket 响应 DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class WebSocketResponse {

    /**
     * 操作类型: subscribe, unsubscribe, update, error, pong
     */
    private String action;

    /**
     * 频道类型: ticker, tickers
     */
    private String channel;

    /**
     * 交易对ID (仅当 channel=ticker 时)
     */
    @JsonProperty("trading_pair_id")
    private Long tradingPairId;

    /**
     * 响应数据
     */
    private Object data;

    /**
     * 错误消息
     */
    private String message;

    /**
     * 时间戳
     */
    private Long timestamp;
}
