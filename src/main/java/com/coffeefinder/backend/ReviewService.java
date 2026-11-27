package com.coffeefinder.backend;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final CafeRepository cafeRepository;
    private final CafeIndexService cafeIndexService;

    public ReviewService(ReviewRepository reviewRepository,
                         CafeRepository cafeRepository,
                         CafeIndexService cafeIndexService) {
        this.reviewRepository = reviewRepository;
        this.cafeRepository = cafeRepository;
        this.cafeIndexService = cafeIndexService;
    }

    @Transactional
    public Review create(Cafe cafe, User user, int rating, String comment) {
        Review r = new Review();
        r.cafeId = cafe.id;
        r.userEmail = user.email;
        r.userName = user.name;
        r.rating = rating;
        r.comment = clean(comment);
        r.createdAt = Instant.now();
        reviewRepository.saveAndFlush(r); // flush now so a duplicate is detected here
        recalculate(cafe.id);
        return r;
    }

    @Transactional
    public Optional<Review> update(Long cafeId, String email, int rating, String comment) {
        Optional<Review> existing = reviewRepository.findByCafeIdAndUserEmail(cafeId, email);
        if (existing.isEmpty()) return Optional.empty();
        Review r = existing.get();
        r.rating = rating;
        r.comment = clean(comment);
        reviewRepository.saveAndFlush(r);
        recalculate(cafeId);
        return Optional.of(r);
    }

    @Transactional
    public boolean delete(Long cafeId, String email) {
        Optional<Review> existing = reviewRepository.findByCafeIdAndUserEmail(cafeId, email);
        if (existing.isEmpty()) return false;
        reviewRepository.delete(existing.get());
        reviewRepository.flush(); // load-bearing: recalculate() below must not see the deleted row
        recalculate(cafeId);
        return true;
    }

    private void recalculate(Long cafeId) {
        List<Integer> ratings = reviewRepository.findByCafeId(cafeId).stream()
            .map(r -> r.rating).toList();
        RatingSummary s = RatingSummary.fromRatings(ratings);
        cafeRepository.findById(cafeId).ifPresent(c -> {
            c.rating = s.average();
            c.reviewCount = s.total();
            cafeRepository.save(c);
        });
        // FIX #19: prefer a targeted update if CafeIndexService offers one; fall back to full rebuild.
        cafeIndexService.rebuild();
    }

    private String clean(String comment) {
        if (comment == null) return null;
        String t = comment.trim();
        return t.isEmpty() ? null : t;
    }
}