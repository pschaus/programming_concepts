package parallelization;

import java.util.Optional;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.function.Predicate;

/**
 * You have to implement a software to compute statistics about the ratings left by users
 * on a restaurant review platform. Each individual review consists of a reviewer's name, a
 * restaurant name, and an integer rating (which corresponds to a number of "stars"). The
 * software must compute the average rating of the reviews that meet a given predicate (e.g.,
 * filtering by restaurant name or by reviewer's name). Because the platform hosts a large
 * number of reviews, you must use threads to speed up these computations.
 * <p>
 * In this exercise, implement the methods marked as TODO. You can add member variables
 * or methods, but do not modify existing method signatures.
 */
public class RestaurantRating {

    /**
     * Interface that represents one review left by a user on the platform.
     */
    public static interface Review {
        /**
         * Return the name of the person who wrote the review.
         */
        public String getReviewer();

        /**
         * Return the name of the restaurant being reviewed.
         */
        public String getRestaurant();

        /**
         * Return the rating given to the restaurant (can be any positive value), which
         * corresponds to a number of "stars".
         */
        public int getRating();
    }

    /**
     * Class that encodes the average rating computed from a set of reviews.
     * <p>
     * Hint: To compute the average rating, you can keep track of both the total
     * number of reviews and the total sum of ratings.
     */
    public static class AverageRating {
        // TODO - Add variable members
        // BEGIN STRIP
        private int count = 0;
        private int sum = 0;
        // END STRIP

        /**
         * Construct an average rating from an empty set of reviews.
         */
        public AverageRating() {
            // TODO
        }

        /**
         * Update the average rating by including one new review.
         * <p>
         * Each call to this method adds one review to the average. If
         * the same "Review" object is recorded multiple times, it must
         * simply be counted multiple times in the average. In other
         * words, there is no need to try to detect duplicate reviews.
         * <p>
         * This method *must* have complexity O(1), i.e., it must run
         * in constant time.
         */
        public void record(Review review) {
            // TODO
            // BEGIN STRIP
            count++;
            sum += review.getRating();
            // END STRIP
        }

        /**
         * Return the average rating, or an empty Optional if no review has been recorded.
         */
        public Optional<Float> getValue() {
            // TODO
            // STUDENT return null;
            // BEGIN STRIP
            if (count == 0) {
                return Optional.empty();
            } else {
                return Optional.of((float) sum / (float) count);
            }
            // END STRIP
        }

        /**
         * Combine two average ratings computed from two sets of reviews.
         * <p>
         * The returned AverageRating object must correspond to the
         * average rating of all reviews represented by "a" and "b"
         * together. Combining ratings must give the same result as
         * if all reviews had been recorded in a single AverageRating
         * object.
         * <p>
         * Note that this method must not simply compute the average
         * of the two average values, as the two inputs may come from
         * different numbers of reviews.
         * <p>
         * This method *must* have complexity O(1), i.e., it must run
         * in constant time.
         * <p>
         * The method must *not* modify its arguments "a" and "b".
         * It *must* return a new object.
         */
        public static AverageRating combine(AverageRating a,
                                            AverageRating b) {
            // TODO
            // STUDENT return null;
            // BEGIN STRIP
            if (a.count == 0) {
                return b;
            } else if (b.count == 0) {
                return a;
            } else {
                AverageRating r = new AverageRating();
                r.count = a.count + b.count;
                r.sum = a.sum + b.sum;
                return r;
            }
            // END STRIP
        }
    }

    /**
     * Sequential algorithm to compute the average rating of a set of reviews.
     * The method must only take into consideration the reviews that meet a given predicate.
     * <p>
     * In order to support multithreading, this algorithm must consider only a subarray of
     * the provided reviews. More precisely, you are given two parameters "startIndex" and
     * "endIndex", and you must only consider the reviews in the inclusive range from
     * "reviews[startIndex]" to "reviews[endIndex - 1]". In the case where
     * "startIndex == endIndex", there is no review to consider.
     * <p>
     * Hint: You are encouraged to use "AverageRating.record()" in this method.
     *
     * @param predicate  The predicate that a review must meet to be included in the average.
     * @param reviews    The array of reviews.
     * @param startIndex Start index of the subarray (inclusive).
     * @param endIndex   End index of the subarray (exclusive).
     * @return The average rating of the matching reviews.
     */
    public static AverageRating computeAverageRatingSequential(Predicate<Review> predicate,
                                                               Review[] reviews,
                                                               int startIndex,
                                                               int endIndex) {
        // TODO
        // STUDENT return null;
        // BEGIN STRIP
        AverageRating rating = new AverageRating();

        for (int i = startIndex; i < endIndex; i++) {
            if (predicate.test(reviews[i])) {
                rating.record(reviews[i]);
            }
        }

        return rating;
        // END STRIP
    }

    /**
     * Parallel algorithm to compute the average rating of a set of reviews.
     * The method must only take into consideration the reviews that meet a given predicate.
     * <p>
     * You *must* use two threads to carry on this computation, and you *must* use the
     * provided thread pool. The amount of work must be balanced between the two threads
     * (i.e., the two threads must read roughly the same number of reviews).
     * <p>
     * Hint: You are encouraged to use "computeAverageRatingSequential()" and
     * "AverageRating.combine()" in this method.
     * <p>
     * You must catch all exceptions related to multithreading. If such an exception
     * is thrown, you must return "null".
     *
     * @param threadPool The thread pool to be used. You must *not* call the method
     *                   "Executors.newFixedThreadPool()" to create the thread pool,
     *                   neither the method "executor.shutdown()" (this is done for
     *                   you in the unit tests).
     * @param predicate  The predicate that a review must meet to be included in the average.
     * @param reviews    The array of reviews.
     * @return The average rating of the matching reviews.
     */
    public static AverageRating computeAverageRatingParallel(ExecutorService threadPool,
                                                             Predicate<Review> predicate,
                                                             Review[] reviews) {
        // TODO
        // STUDENT return null;
        // BEGIN STRIP
        try {
            Future<AverageRating> a = threadPool.submit(() -> computeAverageRatingSequential(predicate, reviews, 0, reviews.length / 2));
            Future<AverageRating> b = threadPool.submit(() -> computeAverageRatingSequential(predicate, reviews, reviews.length / 2, reviews.length));
            return AverageRating.combine(a.get(), b.get());
        } catch (ExecutionException | InterruptedException e) {
            return null;
        }
        // END STRIP
    }
}
