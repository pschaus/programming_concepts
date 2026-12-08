package parallelization;

import parallelization.RestaurantRating.Review;
import parallelization.RestaurantRating.AverageRating;
import org.javagrader.Allow;
import org.javagrader.Grade;
import org.junit.jupiter.api.Test;

import java.util.*;
import java.util.concurrent.*;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.*;


@Grade
@Allow("java.lang.Thread")
public class RestaurantRatingTest {
    private static float DELTA = 0.0001f;

    private static class BasicReview implements Review {
        private String reviewer;
        private String restaurant;
        private int rating;
        private int index;

        BasicReview(String reviewer,
                    String restaurant,
                    int rating) {
            this.reviewer = reviewer;
            this.restaurant = restaurant;
            this.rating = rating;
            this.index = -1;
        }

        @Override
        public String getReviewer() {
            return reviewer;
        }

        @Override
        public String getRestaurant() {
            return restaurant;
        }

        @Override
        public int getRating() {
            return rating;
        }

        public void setIndex(int index) {
            this.index = index;
        }

        public int getIndex() {
            return index;
        }
    }

    @Test
    @Grade(value = 2, cpuTimeout = 1)
    public void testRecord() {
        AverageRating r = new AverageRating();
        assertFalse(r.getValue().isPresent());

        r.record(new BasicReview(null, null, 100));
        assertEquals(r.getValue().get(), 100.0f, DELTA);

        r.record(new BasicReview(null, null, 140));
        assertEquals(r.getValue().get(), 120.0f, DELTA);

        r.record(new BasicReview(null, null, 0));
        assertEquals(r.getValue().get(), 80.0f, DELTA);

        r.record(new BasicReview(null, null, 40));
        assertEquals(r.getValue().get(), 70.0f, DELTA);
    }

    @Test
    @Grade(value = 2, cpuTimeout = 1)
    public void testCombine() {
        AverageRating a = new AverageRating();
        AverageRating b = new AverageRating();
        assertFalse(AverageRating.combine(a, b).getValue().isPresent());

        a.record(new BasicReview(null, null, 100));
        assertEquals(AverageRating.combine(a, b).getValue().get(), 100.0f, DELTA);
        assertEquals(AverageRating.combine(b, a).getValue().get(), 100.0f, DELTA);

        b.record(new BasicReview(null, null, 140));
        assertEquals(AverageRating.combine(a, b).getValue().get(), 120.0f, DELTA);
        assertEquals(AverageRating.combine(b, a).getValue().get(), 120.0f, DELTA);

        a.record(new BasicReview(null, null, 0));
        assertEquals(AverageRating.combine(a, b).getValue().get(), 80.0f, DELTA);
        assertEquals(AverageRating.combine(b, a).getValue().get(), 80.0f, DELTA);

        b.record(new BasicReview(null, null, 40));
        assertEquals(AverageRating.combine(a, b).getValue().get(), 70.0f, DELTA);
        assertEquals(AverageRating.combine(b, a).getValue().get(), 70.0f, DELTA);
    }

    @Test
    @Grade(value = 1, cpuTimeout = 1)
    public void testSequentialEmptyRange() {
        // startIndex == endIndex: no review must be considered
        Review[] reviews = {
                new BasicReview("Alice", "Pizza Palace", 80),
                new BasicReview("Bob", "Pizza Palace", 60)
        };
        AverageRating r = RestaurantRating.computeAverageRatingSequential(
                v -> true, reviews, 0, 0);
        assertFalse(r.getValue().isPresent());
    }

    @Test
    @Grade(value = 1, cpuTimeout = 1)
    public void testSequentialAllMatch() {
        // All reviews satisfy the predicate
        Review[] reviews = {
                new BasicReview("Alice", "Pizza Palace", 80),
                new BasicReview("Bob", "Pizza Palace", 100),
                new BasicReview("Carol", "Pizza Palace", 60)
        };
        AverageRating r = RestaurantRating.computeAverageRatingSequential(
                v -> true, reviews, 0, reviews.length);
        assertTrue(r.getValue().isPresent());
        assertEquals(80.0f, r.getValue().get(), DELTA);
    }

    @Test
    @Grade(value = 1, cpuTimeout = 1)
    public void testSequentialFilterByRestaurant() {
        // Only reviews for a given restaurant must be counted
        Review[] reviews = {
                new BasicReview("Alice", "Pizza Palace", 80),
                new BasicReview("Bob", "Sushi Garden", 100),
                new BasicReview("Carol", "Pizza Palace", 60),
                new BasicReview("Dave", "Sushi Garden", 40)
        };
        AverageRating r = RestaurantRating.computeAverageRatingSequential(
                v -> v.getRestaurant().equals("Pizza Palace"), reviews, 0, reviews.length);
        assertTrue(r.getValue().isPresent());
        assertEquals(70.0f, r.getValue().get(), DELTA);
    }

    @Test
    @Grade(value = 1, cpuTimeout = 1)
    public void testSequentialFilterByReviewer() {
        // Only reviews by a given reviewer must be counted
        Review[] reviews = {
                new BasicReview("Alice", "Pizza Palace", 80),
                new BasicReview("Bob", "Sushi Garden", 100),
                new BasicReview("Alice", "Sushi Garden", 40)
        };
        AverageRating r = RestaurantRating.computeAverageRatingSequential(
                v -> v.getReviewer().equals("Alice"), reviews, 0, reviews.length);
        assertTrue(r.getValue().isPresent());
        assertEquals(60.0f, r.getValue().get(), DELTA);
    }

    @Test
    @Grade(value = 1, cpuTimeout = 1)
    public void testSequentialNoneMatch() {
        // No review satisfies the predicate: result must be empty
        Review[] reviews = {
                new BasicReview("Alice", "Pizza Palace", 80),
                new BasicReview("Bob", "Sushi Garden", 100)
        };
        AverageRating r = RestaurantRating.computeAverageRatingSequential(
                v -> v.getRestaurant().equals("Burger Barn"), reviews, 0, reviews.length);
        assertFalse(r.getValue().isPresent());
    }

    @Test
    @Grade(value = 1, cpuTimeout = 1)
    public void testSequentialSubarray() {
        // Only reviews[1] and reviews[2] must be considered; reviews[0] and reviews[3] must be ignored
        Review[] reviews = {
                new BasicReview("Alice", "Pizza Palace", 20),   // index 0: must be excluded
                new BasicReview("Bob", "Pizza Palace", 80),   // index 1: must be included
                new BasicReview("Carol", "Pizza Palace", 100),  // index 2: must be included
                new BasicReview("Dave", "Pizza Palace", 20)    // index 3: must be excluded
        };
        AverageRating r = RestaurantRating.computeAverageRatingSequential(
                v -> true, reviews, 1, 3);
        assertTrue(r.getValue().isPresent());
        assertEquals(90.0f, r.getValue().get(), DELTA);
    }

    @Test
    @Grade(value = 1, cpuTimeout = 1)
    public void testParallelMatchesSequential() {
        // Parallel result must equal the sequential result
        Review[] reviews = {
                new BasicReview("Alice", "Pizza Palace", 80),
                new BasicReview("Bob", "Sushi Garden", 100),
                new BasicReview("Carol", "Pizza Palace", 60),
                new BasicReview("Dave", "Sushi Garden", 20),
                new BasicReview("Eve", "Pizza Palace", 40)
        };
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            AverageRating parallel = RestaurantRating.computeAverageRatingParallel(
                    pool, v -> v.getRestaurant().equals("Pizza Palace"), reviews);
            assertTrue(parallel.getValue().isPresent());
            assertEquals(60.0f, parallel.getValue().get(), DELTA);
        } finally {
            pool.shutdown();
        }
    }

    @Test
    @Grade(value = 1, cpuTimeout = 1)
    public void testParallelNoMatch() {
        // No review satisfies the predicate: parallel result must be empty
        Review[] reviews = {
                new BasicReview("Alice", "Pizza Palace", 80),
                new BasicReview("Bob", "Sushi Garden", 100),
                new BasicReview("Carol", "Pizza Palace", 60),
                new BasicReview("Dave", "Sushi Garden", 20)
        };
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            AverageRating r = RestaurantRating.computeAverageRatingParallel(
                    pool, v -> v.getRestaurant().equals("Burger Barn"), reviews);
            assertFalse(r.getValue().isPresent());
        } finally {
            pool.shutdown();
        }
    }

    @Test
    @Grade(value = 2, cpuTimeout = 2)
    public void testRandomValues() {
        Random random = new Random();
        random.setSeed(44);

        boolean matches[] = new boolean[1000];
        matches[0] = true;  // Make sure there is always one matching review
        for (int i = 1; i < matches.length; i++) {
            matches[i] = random.nextBoolean();
        }

        Review reviews[] = new Review[1000];
        int count = 0;
        int sum = 0;
        for (int i = 0; i < matches.length; i++) {
            int rating = random.nextInt(10);
            BasicReview review = new BasicReview(null, null, rating);
            review.setIndex(i);
            reviews[i] = review;
            if (matches[i]) {
                count++;
                sum += rating;
            }
        }

        Predicate<Review> predicate = x -> matches[((BasicReview) x).getIndex()];

        AverageRating sequential = RestaurantRating.computeAverageRatingSequential(predicate, reviews, 0, reviews.length);
        assertEquals(sequential.getValue().get(), (float) sum / (float) count, DELTA);

        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            AverageRating parallel = RestaurantRating.computeAverageRatingParallel(pool, predicate, reviews);
            assertEquals(parallel.getValue().get(), (float) sum / (float) count, DELTA);
        } finally {
            pool.shutdown();
        }
    }

    @Test
    @Grade(value = 1, cpuTimeout = 2)
    public void testRecordCombineConstantTime() {
        try {
            final long start = System.nanoTime();

            AverageRating a = new AverageRating();
            for (int i = 0; i < 1_000_000; i++) {
                a.record(new BasicReview("Test", "Test", 5));
                long elapsed = System.nanoTime() - start;
                assertFalse(elapsed >= 1_000_000_000 /* 1 second */, "Your record() method does not work in constant time");
            }

            assertTrue(a.getValue().isPresent());
            assertEquals(5.0f, a.getValue().get(), DELTA);

            AverageRating b = new AverageRating();

            for (int i = 0; i < 1000; i++) {
                b = AverageRating.combine(a, b);
                long elapsed = System.nanoTime() - start;
                assertFalse(elapsed >= 1_000_000_000 /* 1 second */, "Your combine() method does not work in constant time");
            }
        } catch (OutOfMemoryError e) {
            assertTrue(false, "You're using too much memory");
        }
    }
}
