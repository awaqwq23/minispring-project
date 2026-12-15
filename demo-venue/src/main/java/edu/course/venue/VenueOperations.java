package edu.course.venue;

/**
 * 代理模式：场地业务的 Subject 接口，客户端通过该接口获取代理对象。
 */
public interface VenueOperations {
    String reserve(String activityId, String room, String leader);

    int getRegisteredCount();
}
