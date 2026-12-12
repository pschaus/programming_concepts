package parallelization;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.function.Predicate;

/**
 * You have to implement a software to compute statistics about the real estate market
 * ("marché immobilier") in a region. The software must compute the number of house sales
 * ("ventes de maisons"), as well as their minimum and maximum prices, given constraints
 * on the ZIP code ("code postal") and on the price of the sales. Because the real estate
 * market is highly active, you must use threads to speed up these computations.
 * <p>
 * In this exercise, implement only the methods marked as TODO. Do not add or remove any
 * member variables or methods, and do not modify existing method signatures.
 */
public class RealEstate {
    /**
     * Interface that represents the sale of one house.
     */
    public interface HouseSale {
        /**
         * Return the ZIP code of the house.
         */
        public int getPostalCode();

        /**
         * Return the amount paid to buy the house.
         */
        public float getPrice();
    }


    /**
     * Class that encodes statistics about a set of house sales.
     */
    public static class Statistics {
        private int count;
        private float minPrice;
        private float maxPrice;

        private void checkAvailable() {
            if (count == 0) {
                throw new RuntimeException("No statistics available");
            }
        }

        /**
         * Construct statistics from an empty set of house sales.
         */
        public Statistics() {
            count = 0;
            minPrice = Float.MIN_VALUE;
            maxPrice = Float.MAX_VALUE;
        }

        /**
         * Construct statistics if the number of sales, the minimum price,
         * and the maximum price are all known.
         */
        public Statistics(int count,
                          float minPrice,
                          float maxPrice) {
            this.count = count;
            this.minPrice = minPrice;
            this.maxPrice = maxPrice;
        }

        /**
         * Return the number of house sales.
         */
        public int getCount() {
            return count;
        }

        /**
         * Return the minimum price in a set of house sales.
         */
        public float getMinPrice() {
            checkAvailable();
            return minPrice;
        }

        /**
         * Return the maximum price in a set of house sales.
         */
        public float getMaxPrice() {
            checkAvailable();
            return maxPrice;
        }

        /**
         * Update the statistics by including a new house sale.
         */
        public void record(HouseSale sale) {
            // TODO
            // BEGIN STRIP
            if (count == 0) {
                minPrice = sale.getPrice();
                maxPrice = sale.getPrice();
            } else {
                minPrice = Math.min(minPrice, sale.getPrice());
                maxPrice = Math.max(maxPrice, sale.getPrice());
            }
            count++;
            // END STRIP
        }

        /**
         * Combine two statistics computed from two sets of house sales.
         * <p>
         * Hint: To compute the combined minimum price, you can first find the minimum price in each set of
         * house sales, then take the smaller of those two values. The same holds for the combined maximum price.
         */
        public static Statistics combine(Statistics a,
                                         Statistics b) {
            // TODO
            // STUDENT return null;
            // BEGIN STRIP
            if (b.getCount() == 0) {
                return a;
            } else if (a.getCount() == 0) {
                return b;
            } else {
                return new Statistics(a.getCount() + b.getCount(),
                        Math.min(a.getMinPrice(), b.getMinPrice()),
                        Math.max(a.getMaxPrice(), b.getMaxPrice()));
            }
            // END STRIP
        }
    }


    /**
     * Sequential algorithm to compute statistics about the real estate market, given an array of house sales.
     * The method must only take into consideration the house sales that meet a given predicate.
     * <p>
     * In order to support multithreading, this algorithm must consider only a subarray of the
     * provided house sales. More precisely, you are given two parameters "startIndex" and "endIndex",
     * and you must only consider the house sales in the inclusive range from "sales[startIndex]" to
     * "sales[endIndex - 1]". In the case where "startIndex == endIndex", there is no house sale to consider.
     * <p>
     * Hint: You are encouraged to use "Statistics.record()" in this method.
     *
     * @param predicate  The predicate that a house sale must meet to be included in the statistics.
     * @param sales      The house sales.
     * @param startIndex Start index of the subarray "sales" (inclusive).
     * @param endIndex   End index of the subarray "sales" (exclusive).
     * @return The statistics about the real estate market.
     */
    public static Statistics computeStatisticsSequential(Predicate<HouseSale> predicate,
                                                         HouseSale[] sales,
                                                         int startIndex,
                                                         int endIndex) {
        // TODO
        // STUDENT return null;
        // BEGIN STRIP
        Statistics statistics = new Statistics();
        for (int i = startIndex; i < endIndex; i++) {
            if (predicate.test(sales[i])) {
                statistics.record(sales[i]);
            }
        }
        return statistics;
        // END STRIP
    }


    /**
     * Parallel algorithm to compute statistics about the real estate market, given an array of house sales.
     * The method must only take into consideration the house sales that meet a given predicate.
     * <p>
     * You *must* use two threads to carry on this computation, and you *must* use the provided thread pool.
     * The amount of work must be balanced between the two threads (i.e., the two threads must read
     * roughly the same number of house sales).
     * <p>
     * Hint: You are encouraged to use "computeStatisticsSequential()" and "Statistics.combine()" in this method.
     * <p>
     * You MUST catch all exceptions related to multithreading. If such an exception is thrown, you must return "null".
     *
     * @param executorService The thread pool to be used. You must *not* call the method "Executors.newFixedThreadPool()"
     *                        to create the thread pool, neither the method "executor.shutdown()" (this is done for you
     *                        in the unit tests).
     * @param predicate       The predicate that a house sale must meet to be included in the statistics.
     * @param sales           The house sales.
     * @return The statistics about the real estate market.
     */
    public static Statistics computeStatisticsParallel(ExecutorService executorService,
                                                       Predicate<HouseSale> predicate,
                                                       HouseSale[] sales) {
        // TODO
        // STUDENT return null;
        // BEGIN STRIP
        try {
            Future<Statistics> a = executorService.submit(() -> computeStatisticsSequential(predicate, sales, 0, sales.length / 2));
            Future<Statistics> b = executorService.submit(() -> computeStatisticsSequential(predicate, sales, sales.length / 2, sales.length));
            return Statistics.combine(a.get(), b.get());
        } catch (ExecutionException | InterruptedException e) {
            return null;
        }
        // END STRIP
    }
}
