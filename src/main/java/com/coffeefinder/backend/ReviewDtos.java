package com.coffeefinder.backend;

import java.time.Instant;
import java.util.List;

public final class ReviewDtos {
    private ReviewDtos() {}

    /** Body of POST / PUT. */
    public record Request(Integer rating, String comment) {}

    /** One review as the browser sees it (no email). */
    public record Item(Long id, Long cafeId, String userName, int rating,
                       String comment, Instant createdAt, boolean mine) {}

    /** Full answer of GET /api/cafes/{id}/reviews. */
    public record ListResponse(RatingSummary summary, List<Item> reviews,
                               boolean loggedIn, boolean hasReviewed) {}
}