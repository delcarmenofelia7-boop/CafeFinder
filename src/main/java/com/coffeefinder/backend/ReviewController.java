package com.coffeefinder.backend;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/cafes/{cafeId}/reviews")
public class ReviewController {

    private static final int MAX_COMMENT = 1000;

    private final ReviewRepository reviewRepository;
    private final ReviewService reviewService;
    private final CafeRepository cafeRepository;
    private final UserRepository userRepository;

    public ReviewController(ReviewRepository reviewRepository, ReviewService reviewService,
                            CafeRepository cafeRepository, UserRepository userRepository) {
        this.reviewRepository = reviewRepository;
        this.reviewService = reviewService;
        this.cafeRepository = cafeRepository;
        this.userRepository = userRepository;
    }

    @GetMapping
    public ResponseEntity<?> list(@PathVariable Long cafeId,
                                  @RequestParam(defaultValue = "relevant") String sort,
                                  HttpSession session) {
       if (!cafeRepository.existsByIdAndIsVerifiedTrue(cafeId)) {
            return ResponseEntity.status(404).body("Error: Cafe not found.");
        }
        String email = sessionEmail(session);
        List<Review> all = new ArrayList<>(reviewRepository.findByCafeId(cafeId));

        RatingSummary summary = RatingSummary.fromRatings(all.stream().map(r -> r.rating).toList());
        SortUtil.quickSort(all, comparatorFor(sort)); // Quick Sort

        List<ReviewDtos.Item> items = all.stream().map(r -> toItem(r, email)).toList();
        boolean hasReviewed = email != null && all.stream().anyMatch(r -> r.userEmail.equals(email));
        return ResponseEntity.ok(new ReviewDtos.ListResponse(summary, items, email != null, hasReviewed));
    }

    @PostMapping
    public ResponseEntity<?> create(@PathVariable Long cafeId,
                                    @RequestBody ReviewDtos.Request body,
                                    HttpSession session) {
        String email = sessionEmail(session);
        if (email == null) return ResponseEntity.status(401).body("Error: Please log in to write a review.");

        String error = validate(body);
        if (error != null) return ResponseEntity.badRequest().body(error);

        Optional<Cafe> cafe = cafeRepository.findByIdAndIsVerifiedTrue(cafeId);   
        if (cafe.isEmpty()) return ResponseEntity.status(404).body("Error: Cafe not found.");

        Optional<User> user = userRepository.findByEmail(email);
        if (user.isEmpty()) return ResponseEntity.status(401).body("Error: Please log in again.");

        if (reviewRepository.findByCafeIdAndUserEmail(cafeId, email).isPresent()) {
            return ResponseEntity.status(409)
                .body("Error: You already reviewed this cafe. You can edit or delete your review.");
        }
        try {
            Review r = reviewService.create(cafe.get(), user.get(), body.rating(), body.comment());
            return ResponseEntity.status(201).body(toItem(r, email));
        } catch (DataIntegrityViolationException e) {
            return ResponseEntity.status(409).body("Error: You already reviewed this cafe.");
        }
    }

    @PutMapping("/mine")
    public ResponseEntity<?> updateMine(@PathVariable Long cafeId,
                                        @RequestBody ReviewDtos.Request body,
                                        HttpSession session) {
        String email = sessionEmail(session);
        if (email == null) return ResponseEntity.status(401).body("Error: Please log in.");

        String error = validate(body);
        if (error != null) return ResponseEntity.badRequest().body(error);

        return reviewService.update(cafeId, email, body.rating(), body.comment())
            .<ResponseEntity<?>>map(r -> ResponseEntity.ok(toItem(r, email)))
            .orElseGet(() -> ResponseEntity.status(404).body("Error: You have not reviewed this cafe."));
    }

    @DeleteMapping("/mine")
    public ResponseEntity<String> deleteMine(@PathVariable Long cafeId, HttpSession session) {
        String email = sessionEmail(session);
        if (email == null) return ResponseEntity.status(401).body("Error: Please log in.");

        return reviewService.delete(cafeId, email)
            ? ResponseEntity.ok("Success: Review deleted.")
            : ResponseEntity.status(404).body("Error: You have not reviewed this cafe.");
    }

    private String sessionEmail(HttpSession session) {
        return (String) session.getAttribute("userEmail");
    }

    private String validate(ReviewDtos.Request body) {
        if (body == null || body.rating() == null || body.rating() < 1 || body.rating() > 5) {
            return "Error: Rating must be between 1 and 5.";
        }
        if (body.comment() != null && body.comment().trim().length() > MAX_COMMENT) {
            return "Error: Review is too long (maximum " + MAX_COMMENT + " characters).";
        }
        return null;
    }

    private ReviewDtos.Item toItem(Review r, String myEmail) {
        return new ReviewDtos.Item(r.id, r.cafeId, r.userName, r.rating, r.comment,
                                   r.createdAt, myEmail != null && myEmail.equals(r.userEmail));
    }

    private static int newestFirst(Review a, Review b) {
        int c = b.createdAt.compareTo(a.createdAt);
        return c != 0 ? c : Long.compare(b.id, a.id);
    }

    private Comparator<Review> comparatorFor(String sort) {
        String key = (sort == null) ? "relevant" : sort.trim().toLowerCase();
        switch (key) {
            case "newest":
                return ReviewController::newestFirst;
            case "highest":
                return (a, b) -> a.rating != b.rating ? Integer.compare(b.rating, a.rating) : newestFirst(a, b);
            case "lowest":
                return (a, b) -> a.rating != b.rating ? Integer.compare(a.rating, b.rating) : newestFirst(a, b);
            default:
                return (a, b) -> {
                    boolean ta = a.comment != null, tb = b.comment != null;
                    return ta != tb ? (ta ? -1 : 1) : newestFirst(a, b);
                };
        }
    }
}