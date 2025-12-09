package com.exchange.websocket;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * WebSocket 请求 DTO
 */
public class WebSocketRequest {

    /**
     * 操作类型: subscribe, unsubscribe, ping
     */
    private String action;

    /**
     * 频道类型: ticker, tickers
     */
    private String channel;

    /**
     * 交易对ID (仅当 channel=ticker 时需要)
     */
    @JsonProperty("trading_pair_id")
    private Long tradingPairId;

    public WebSocketRequest() {}

    public WebSocketRequest(String action, String channel, Long tradingPairId) {
        this.action = action;
        this.channel = channel;
        this.tradingPairId = tradingPairId;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getChannel() {
        return channel;
    }

    public void setChannel(String channel) {
        this.channel = channel;
    }

    public Long getTradingPairId() {
        return tradingPairId;
    }

    public void setTradingPairId(Long tradingPairId) {
        this.tradingPairId = tradingPairId;
    }
}
