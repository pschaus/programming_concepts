package parallelization;

import parallelization.RealEstate.HouseSale;
import parallelization.RealEstate.Statistics;
import org.javagrader.Allow;
import org.javagrader.Grade;
import org.junit.jupiter.api.Test;

import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;


@Grade
@Allow("java.lang.Thread")
class RealEstateTest {
    private static class MyHouseSale implements HouseSale {
        private int postalCode;
        private float price;

        public MyHouseSale(int zipCode,
                           float price) {
            this.postalCode = zipCode;
            this.price = price;
        }

        @Override
        public int getPostalCode() {
            return postalCode;
        }

        @Override
        public float getPrice() {
            return price;
        }
    }

    private static final float EPSILON = 0.0001f;

    @Test
    @Grade(value = 1, cpuTimeout = 1)
    public void testRecord() {
        Statistics s = new Statistics();
        assertEquals(0, s.getCount());
        assertThrows(RuntimeException.class, () -> s.getMinPrice());
        assertThrows(RuntimeException.class, () -> s.getMaxPrice());
        s.record(new MyHouseSale(1348, 230000.0f));
        assertEquals(1, s.getCount());
        assertEquals(230000.0f, s.getMinPrice(), EPSILON);
        assertEquals(230000.0f, s.getMaxPrice(), EPSILON);
        s.record(new MyHouseSale(1348, 250000.0f));
        assertEquals(2, s.getCount());
        assertEquals(230000.0f, s.getMinPrice(), EPSILON);
        assertEquals(250000.0f, s.getMaxPrice(), EPSILON);
        s.record(new MyHouseSale(1348, 200000.0f));
        assertEquals(3, s.getCount());
        assertEquals(200000.0f, s.getMinPrice(), EPSILON);
        assertEquals(250000.0f, s.getMaxPrice(), EPSILON);
    }

    @Test
    @Grade(value = 1, cpuTimeout = 1)
    public void testCombine() {
        final Statistics a = RealEstate.Statistics.combine(new Statistics(), new Statistics());
        assertEquals(0, a.getCount());
        assertThrows(RuntimeException.class, () -> a.getMinPrice());
        assertThrows(RuntimeException.class, () -> a.getMaxPrice());

        Statistics b = RealEstate.Statistics.combine(new Statistics(), new Statistics(5, 10.0f, 30.0f));
        assertEquals(5, b.getCount());
        assertEquals(10.0f, b.getMinPrice(), EPSILON);
        assertEquals(30.0f, b.getMaxPrice(), EPSILON);

        b = RealEstate.Statistics.combine(new Statistics(3, 5.0f, 20.0f), new Statistics());
        assertEquals(3, b.getCount());
        assertEquals(5.0f, b.getMinPrice(), EPSILON);
        assertEquals(20.0f, b.getMaxPrice(), EPSILON);

        b = RealEstate.Statistics.combine(new Statistics(5, 10.0f, 30.0f),
                new Statistics(3, 5.0f, 20.0f));
        assertEquals(8, b.getCount());
        assertEquals(5.0f, b.getMinPrice(), EPSILON);
        assertEquals(30.0f, b.getMaxPrice(), EPSILON);
    }

    @Test
    @Grade(value = 1, cpuTimeout = 1)
    public void testEmptySequential() {
        Statistics s = RealEstate.computeStatisticsSequential(x -> true, new HouseSale[0], 0, 0);
        assertEquals(0, s.getCount());
        assertThrows(RuntimeException.class, () -> s.getMinPrice());
        assertThrows(RuntimeException.class, () -> s.getMaxPrice());
    }

    @Test
    @Grade(value = 1, cpuTimeout = 1)
    public void testEmptyParallel() {
        ExecutorService threadPool = Executors.newFixedThreadPool(2 /* numberOfThreads */);
        Statistics s = RealEstate.computeStatisticsParallel(threadPool, x -> true, new HouseSale[0]);
        assertEquals(0, s.getCount());
        assertThrows(RuntimeException.class, () -> s.getMinPrice());
        assertThrows(RuntimeException.class, () -> s.getMaxPrice());
        threadPool.shutdown();
    }

    @Test
    @Grade(value = 1, cpuTimeout = 1)
    public void testBasicSequential() {
        HouseSale sales[] = new HouseSale[100];
        for (int i = 0; i < sales.length; i++) {
            sales[i] = new MyHouseSale(i % 10, 10.0f * (i + 1));
        }
        Statistics s = RealEstate.computeStatisticsSequential(x -> true, sales, 0, 25);
        assertEquals(25, s.getCount());
        assertEquals(10.0f, s.getMinPrice(), EPSILON);
        assertEquals(250.0f, s.getMaxPrice(), EPSILON);
        s = RealEstate.computeStatisticsSequential(x -> true, sales, 25, 100);
        assertEquals(75, s.getCount());
        assertEquals(260.0f, s.getMinPrice(), EPSILON);
        assertEquals(1000.0f, s.getMaxPrice(), EPSILON);
        s = RealEstate.computeStatisticsSequential(x -> true, sales, 0, 100);
        assertEquals(100, s.getCount());
        assertEquals(10.0f, s.getMinPrice(), EPSILON);
        assertEquals(1000.0f, s.getMaxPrice(), EPSILON);
        s = RealEstate.computeStatisticsSequential(x -> x.getPostalCode() == 0, sales, 0, 100);
        assertEquals(10, s.getCount());
        assertEquals(10.0f, s.getMinPrice(), EPSILON);
        assertEquals(910.0f, s.getMaxPrice(), EPSILON);
        s = RealEstate.computeStatisticsSequential(x -> x.getPostalCode() == 9, sales, 0, 100);
        assertEquals(10, s.getCount());
        assertEquals(100.0f, s.getMinPrice(), EPSILON);
        assertEquals(1000.0f, s.getMaxPrice(), EPSILON);
        s = RealEstate.computeStatisticsSequential(x -> x.getPrice() <= 200.0f, sales, 0, 100);
        assertEquals(20, s.getCount());
        assertEquals(10.0f, s.getMinPrice(), EPSILON);
        assertEquals(200.0f, s.getMaxPrice(), EPSILON);
        s = RealEstate.computeStatisticsSequential(x -> x.getPostalCode() == 10, sales, 0, 100);
        assertEquals(0, s.getCount());
        s = RealEstate.computeStatisticsSequential(x -> x.getPrice() >= 10000, sales, 0, 100);
        assertEquals(0, s.getCount());
    }

    @Test
    @Grade(value = 1, cpuTimeout = 1)
    public void testBasicParallel() {
        ExecutorService threadPool = Executors.newFixedThreadPool(2 /* numberOfThreads */);
        HouseSale sales[] = new HouseSale[100];
        for (int i = 0; i < sales.length; i++) {
            sales[i] = new MyHouseSale(i % 10, 10.0f * (i + 1));
        }
        Statistics s = RealEstate.computeStatisticsParallel(threadPool, x -> true, sales);
        assertEquals(100, s.getCount());
        assertEquals(10.0f, s.getMinPrice(), EPSILON);
        assertEquals(1000.0f, s.getMaxPrice(), EPSILON);
        s = RealEstate.computeStatisticsParallel(threadPool, x -> x.getPostalCode() == 0, sales);
        assertEquals(10, s.getCount());
        assertEquals(10.0f, s.getMinPrice(), EPSILON);
        assertEquals(910.0f, s.getMaxPrice(), EPSILON);
        s = RealEstate.computeStatisticsParallel(threadPool, x -> x.getPostalCode() == 9, sales);
        assertEquals(10, s.getCount());
        assertEquals(100.0f, s.getMinPrice(), EPSILON);
        assertEquals(1000.0f, s.getMaxPrice(), EPSILON);
        s = RealEstate.computeStatisticsParallel(threadPool, x -> x.getPrice() <= 200.0f, sales);
        assertEquals(20, s.getCount());
        assertEquals(10.0f, s.getMinPrice(), EPSILON);
        assertEquals(200.0f, s.getMaxPrice(), EPSILON);
        s = RealEstate.computeStatisticsParallel(threadPool, x -> x.getPostalCode() == 10, sales);
        assertEquals(0, s.getCount());
        s = RealEstate.computeStatisticsParallel(threadPool, x -> x.getPrice() >= 10000, sales);
        assertEquals(0, s.getCount());
        threadPool.shutdown();
    }

    // BEGIN STRIP
    private static class MyExecutorService implements ExecutorService {
        private static class MyThreadFactory implements ThreadFactory {
            private final Set<Long> createdThreadsId = new HashSet<>();

            public Thread newThread(Runnable r) {
                Thread thread = new Thread(r);
                createdThreadsId.add(thread.getId());
                return thread;
            }

            public int getPoolSize() {
                return createdThreadsId.size();
            }

            public void checkAllowedThread(long threadId) {
                if (!createdThreadsId.contains(threadId)) {
                    throw new RuntimeException("You are using a thread that is not managed by the provided thread pool!");
                }
            }
        }

        private int countSubmits;
        private ExecutorService wrapped;
        private MyExecutorService.MyThreadFactory factory;

        public synchronized void resetCountSubmits() {
            countSubmits = 0;
        }

        public synchronized int getCountSubmits() {
            return countSubmits;
        }

        public synchronized void checkAllowedThread(long threadId) {
            factory.checkAllowedThread(threadId);
        }

        MyExecutorService(int nThreads) {
            factory = new MyExecutorService.MyThreadFactory();
            wrapped = Executors.newFixedThreadPool(nThreads, factory);
        }

        @Override
        public void shutdown() {
            wrapped.shutdown();
        }

        @Override
        public List<Runnable> shutdownNow() {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean isShutdown() {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean isTerminated() {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean awaitTermination(long l, TimeUnit timeUnit) throws InterruptedException {
            throw new UnsupportedOperationException();
        }

        @Override
        public <T> Future<T> submit(Callable<T> callable) {
            synchronized (this) {
                countSubmits++;
            }
            return wrapped.submit(callable);
        }

        @Override
        public <T> Future<T> submit(Runnable runnable, T t) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Future<?> submit(Runnable runnable) {
            synchronized (this) {
                countSubmits++;
            }
            return wrapped.submit(runnable);
        }

        @Override
        public <T> List<Future<T>> invokeAll(Collection<? extends Callable<T>> collection) throws InterruptedException {
            throw new UnsupportedOperationException();
        }

        @Override
        public <T> List<Future<T>> invokeAll(Collection<? extends Callable<T>> collection, long l, TimeUnit timeUnit) throws InterruptedException {
            throw new UnsupportedOperationException();
        }

        @Override
        public <T> T invokeAny(Collection<? extends Callable<T>> collection) throws InterruptedException,
                ExecutionException {
            throw new UnsupportedOperationException();
        }

        @Override
        public <T> T invokeAny(Collection<? extends Callable<T>> collection, long l, TimeUnit timeUnit) throws InterruptedException, ExecutionException, TimeoutException {
            throw new UnsupportedOperationException();
        }

        @Override
        public void execute(Runnable runnable) {
            throw new UnsupportedOperationException();
        }
    }

    private static class ThreadedSale implements HouseSale {
        private Set<Long> threads;
        private int postalCode;
        private float price;

        public ThreadedSale(int zipCode,
                            float price) {
            resetThreads();
            this.postalCode = zipCode;
            this.price = price;
        }

        @Override
        public synchronized int getPostalCode() {
            threads.add(Thread.currentThread().getId());
            return postalCode;
        }

        @Override
        public synchronized float getPrice() {
            threads.add(Thread.currentThread().getId());
            return price;
        }

        public synchronized void resetThreads() {
            this.threads = new HashSet<>();
        }

        // This method must be executed only by the main thread
        public synchronized void checkThreads(MyExecutorService executorService,
                                              Map<Long, Long> count) {
            for (Long threadId : threads) {
                executorService.checkAllowedThread(threadId);
            }

            assertEquals(1, threads.size(), "The same house sale is accessed by multiple threads");

            Long thread = threads.iterator().next();
            count.put(thread, count.getOrDefault(thread, 0L) + 1);
        }
    }

    @Test
    @Grade(value = 4, cpuTimeout = 4)
    public void testRandomParallel() {
        Random r = new Random();
        r.setSeed(42);

        ThreadedSale sales[] = new ThreadedSale[1000];
        int countZip[] = new int[13];
        float minPrice = 100000.0f;
        float maxPrice = -100000.0f;
        for (int i = 0; i < sales.length; i++) {
            int zip = r.nextInt(countZip.length);
            float price = 1000.0f + 10000.0f * r.nextFloat();
            sales[i] = new ThreadedSale(zip, price);
            countZip[zip] ++;
            minPrice = Math.min(minPrice, price);
            maxPrice = Math.max(maxPrice, price);
        }

        {
            MyExecutorService threadPool = new MyExecutorService(2 /* numberOfThreads */);

            Statistics s = RealEstate.computeStatisticsParallel(threadPool, x -> true, sales);
            assertEquals(1000, s.getCount());
            assertEquals(minPrice, s.getMinPrice(), EPSILON);
            assertEquals(maxPrice, s.getMaxPrice(), EPSILON);

            assertEquals(2, threadPool.getCountSubmits());
            threadPool.resetCountSubmits();

            Map<Long, Long> count = new HashMap<>();
            for (int i = 0; i < sales.length; i++) {
                sales[i].checkThreads(threadPool, count);
                sales[i].resetThreads();
            }


            assertEquals(2, count.size(), "The load is not balanced between the 2 threads");
            for (Long thread : count.keySet()) {
                assertTrue(count.get(thread) >= 490, "The load is not balanced between the 2 threads");
            }

            threadPool.shutdown();
        }

        for (int i = 0; i < countZip.length; i++) {
            MyExecutorService threadPool = new MyExecutorService(2 /* numberOfThreads */);

            final int j = i;
            Statistics s = RealEstate.computeStatisticsParallel(threadPool, x -> x.getPostalCode() == j, sales);
            assertEquals(countZip[i], s.getCount());

            assertEquals(2, threadPool.getCountSubmits());
            threadPool.resetCountSubmits();

            Map<Long, Long> count = new HashMap<>();
            for (int k = 0; k < sales.length; k++) {
                sales[k].checkThreads(threadPool, count);
                sales[k].resetThreads();
            }

            assertEquals(2, count.size(), "The load is not balanced between the 2 threads");
            for (Long thread : count.keySet()) {
                assertTrue(count.get(thread) >= 490, "The load is not balanced between the 2 threads");
            }

            threadPool.shutdown();
        }
    }

    // END STRIP
}
