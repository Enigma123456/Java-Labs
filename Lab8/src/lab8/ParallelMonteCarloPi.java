package lab8;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.SplittableRandom;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class ParallelMonteCarloPi {
    private static final long ITERATIONS = 1_000_000_000L;

    private static final long SEED = 1L;

    public static void main(String[] args) throws Exception {
        // 1. Читаємо єдиний аргумент - кількість потоків
        if (args.length != 1) {
            System.out.println("Usage: java ParallelMonteCarloPi <threads>");
            return;
        }

        int threads;
        try {
            threads = Integer.parseInt(args[0]);
        } catch (NumberFormatException e) {
            System.out.println("Threads must be an integer number");
            return;
        }
        if (threads <= 0) {
            System.out.println("Threads must be greater than 0");
            return;
        }

        // 2. Ділимо ітерації між потоками (остачу роздаємо першим потокам)
        long base = ITERATIONS / threads;
        long rest = ITERATIONS % threads;

        ExecutorService pool = Executors.newFixedThreadPool(threads);
        List<Future<Long>> futures = new ArrayList<>();

        // 3. Запускаємо потоки та міряємо час
        long start = System.nanoTime();

        for (int i = 0; i < threads; i++) {
            long count = base + (i < rest ? 1 : 0);
            futures.add(pool.submit(new PiTask(count, SEED + i)));
        }

        // 4. Збираємо результати: сума влучань усіх потоків
        long inside = 0;
        for (Future<Long> future : futures) {
            inside += future.get(); // чекає, поки потік завершиться
        }

        long elapsedNanos = System.nanoTime() - start;
        pool.shutdown();

        // 5. Обчислюємо π та виводимо результат
        double pi = 4.0 * inside / ITERATIONS;
        double timeMs = elapsedNanos / 1_000_000.0;

        System.out.printf(Locale.US, "PI is %.5f%n", pi);
        System.out.printf(Locale.US, "THREADS %d%n", threads);
        System.out.printf(Locale.US, "ITERATIONS %,d%n", ITERATIONS);
        System.out.printf(Locale.US, "TIME %.2fms%n", timeMs);
    }

    // Завдання одного потоку: кинути свою кількість точок і повернути кількість влучань
    private static class PiTask implements Callable<Long> {
        private final long iterations;
        private final long seed;

        PiTask(long iterations, long seed) {
            this.iterations = iterations;
            this.seed = seed;
        }

        @Override
        public Long call() {
            // Власний генератор для кожного потоку: без конкуренції між потоками
            SplittableRandom random = new SplittableRandom(seed);
            long inside = 0; // локальний лічильник, а не спільний

            for (long i = 0; i < iterations; i++) {
                double x = random.nextDouble();
                double y = random.nextDouble();
                if (x * x + y * y <= 1.0) {
                    inside++;
                }
            }
            return inside;
        }
    }
}
