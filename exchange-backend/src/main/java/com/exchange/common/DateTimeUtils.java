package com.exchange.common;

import java.time.*;
import java.time.format.DateTimeFormatter;

/**
 * 日期时间工具类
 */
public class DateTimeUtils {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter ISO_FORMATTER = DateTimeFormatter.ISO_INSTANT;

    /**
     * 获取当前时间戳（毫秒）
     */
    public static Long getCurrentTimestamp() {
        return System.currentTimeMillis();
    }

    /**
     * 获取当前时间戳（秒）
     */
    public static Long getCurrentTimestampSeconds() {
        return System.currentTimeMillis() / 1000;
    }

    /**
     * 获取当前 LocalDateTime
     */
    public static LocalDateTime getCurrentLocalDateTime() {
        return LocalDateTime.now(ZoneId.of("UTC"));
    }

    /**
     * 获取当前 ZonedDateTime
     */
    public static ZonedDateTime getCurrentZonedDateTime() {
        return ZonedDateTime.now(ZoneId.of("UTC"));
    }

    /**
     * 将时间戳转换为 LocalDateTime
     */
    public static LocalDateTime timestampToLocalDateTime(long timestamp) {
        return LocalDateTime.ofInstant(Instant.ofEpochMilli(timestamp), ZoneId.of("UTC"));
    }

    /**
     * 将时间戳转换为 ZonedDateTime
     */
    public static ZonedDateTime timestampToZonedDateTime(long timestamp) {
        return ZonedDateTime.ofInstant(Instant.ofEpochMilli(timestamp), ZoneId.of("UTC"));
    }

    /**
     * 将 LocalDateTime 转换为时间戳
     */
    public static long localDateTimeToTimestamp(LocalDateTime localDateTime) {
        return localDateTime.atZone(ZoneId.of("UTC")).toInstant().toEpochMilli();
    }

    /**
     * 计算两个时间戳之间的分钟数
     */
    public static long getMinutesBetween(long startTimestamp, long endTimestamp) {
        return (endTimestamp - startTimestamp) / 60000;
    }

    /**
     * 计算两个时间戳之间的小时数
     */
    public static long getHoursBetween(long startTimestamp, long endTimestamp) {
        return (endTimestamp - startTimestamp) / 3600000;
    }

    /**
     * 计算两个时间戳之间的天数
     */
    public static long getDaysBetween(long startTimestamp, long endTimestamp) {
        return (endTimestamp - startTimestamp) / 86400000;
    }

    /**
     * 获取当前日期的开始时间戳
     */
    public static long getDayStartTimestamp() {
        LocalDateTime startOfDay = LocalDateTime.now(ZoneId.of("UTC")).toLocalDate().atStartOfDay();
        return localDateTimeToTimestamp(startOfDay);
    }

    /**
     * 获取当前日期的结束时间戳
     */
    public static long getDayEndTimestamp() {
        LocalDateTime endOfDay = LocalDateTime.now(ZoneId.of("UTC")).toLocalDate().atTime(23, 59, 59);
        return localDateTimeToTimestamp(endOfDay);
    }

    /**
     * 格式化日期时间为字符串
     */
    public static String formatDateTime(LocalDateTime dateTime) {
        return dateTime.format(DATETIME_FORMATTER);
    }

    /**
     * 格式化日期为字符串
     */
    public static String formatDate(LocalDate date) {
        return date.format(DATE_FORMATTER);
    }

    /**
     * 解析日期时间字符串
     */
    public static LocalDateTime parseDateTime(String dateTimeStr) {
        return LocalDateTime.parse(dateTimeStr, DATETIME_FORMATTER);
    }

    /**
     * 解析日期字符串
     */
    public static LocalDate parseDate(String dateStr) {
        return LocalDate.parse(dateStr, DATE_FORMATTER);
    }

    /**
     * 增加指定的分钟数
     */
    public static LocalDateTime addMinutes(LocalDateTime dateTime, int minutes) {
        return dateTime.plusMinutes(minutes);
    }

    /**
     * 增加指定的小时数
     */
    public static LocalDateTime addHours(LocalDateTime dateTime, int hours) {
        return dateTime.plusHours(hours);
    }

    /**
     * 增加指定的天数
     */
    public static LocalDateTime addDays(LocalDateTime dateTime, int days) {
        return dateTime.plusDays(days);
    }
}
