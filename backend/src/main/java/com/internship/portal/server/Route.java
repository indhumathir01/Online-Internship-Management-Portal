package com.internship.portal.server;

/** One API action. Return a Map/List (sent as JSON, status 200) or an ApiResponse. */
@FunctionalInterface
public interface Route {
    Object handle(ApiRequest request) throws Exception;
}
