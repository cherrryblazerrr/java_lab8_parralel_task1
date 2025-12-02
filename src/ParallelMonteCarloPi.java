import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.LongAdder;

public class ParallelMonteCarloPi {

    public static void main(String[] args) {
        if (args.length != 1) {
            System.err.println("Usage: java ParallelMonteCarloPi <number_of_threads>");
            System.exit(1);
        }

        int threads;
        try {
            threads = Integer.parseInt(args[0]);
            if (threads <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            System.err.println("Error: number of threads must be a positive integer");
            System.exit(1);
            return;
        }

        final long totalPoints = 1_000_000_000L;
        System.setProperty("java.util.concurrent.ForkJoinPool.common.parallelism", String.valueOf(threads));

        long startTime = System.nanoTime();

        LongAdder insideCircle = new LongAdder();

        ForkJoinPool.commonPool().submit(() -> {
            java.util.stream.LongStream.range(0, threads)
                    .parallel()
                    .forEach(threadId -> {
                        long pointsPerThread = totalPoints / threads;
                        if (threadId < totalPoints % threads) {
                            pointsPerThread++;
                        }

                        ThreadLocalRandom rnd = ThreadLocalRandom.current();
                        long localCount = 0;

                        for (long i = 0; i < pointsPerThread; i++) {
                            double x = rnd.nextDouble();
                            double y = rnd.nextDouble();
                            if (x * x + y * y <= 1.0) {
                                localCount++;
                            }
                        }
                        insideCircle.add(localCount);
                    });
        }).join();

        double pi = 4.0 * insideCircle.sum() / totalPoints;

        long endTime = System.nanoTime();
        double timeMs = (endTime - startTime) / 1_000_000.0;

        System.out.printf("PI is %.8f\n", pi);
        System.out.println("THREADS " + threads);
        System.out.printf("ITERATIONS %,d\n", totalPoints);
        System.out.printf("TIME %.2fms\n", timeMs);
    }
}