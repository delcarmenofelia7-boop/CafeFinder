package com.coffeefinder.backend;

import java.time.Instant;
import java.util.List;

public final class ReviewDtos {
    private ReviewDtos() {}

    public record Request(Integer rating, String comment) {}

    public record Item(Long id, Long cafeId, String userName, int rating,
                       String comment, Instant createdAt, boolean mine) {}

    public record ListResponse(RatingSummary summary, List<Item> reviews,
                               boolean loggedIn, boolean hasReviewed) {}
}