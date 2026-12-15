package edu.course.minispring;

/**
 * 装饰器记录下来的访问统计快照；不可变，便于安全地对外返回某一时刻的计数。
 */
public record BeanAccessStats(long totalRequests, long successfulRequests, long failedRequests) {}
