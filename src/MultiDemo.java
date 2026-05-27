public class MultiDemo {

    public static void main(String[] args) throws InterruptedException {
        final BoundedBuffer<Integer> buffer = new BoundedBuffer<Integer>(10);

        Thread p1 = producer(buffer, 1, 500);
        Thread p2 = producer(buffer, 501, 1000);

        final long[] sums = new long[2];
        Thread c1 = consumer(buffer, 500, sums, 0);
        Thread c2 = consumer(buffer, 500, sums, 1);

        p1.start();
        p2.start();
        c1.start();
        c2.start();

        p1.join();
        p2.join();
        c1.join();
        c2.join();

        long total = sums[0] + sums[1];
        long expected = 1000L * 1001 / 2;
        System.out.println("консьюмер 1 насчитал " + sums[0] + ", консьюмер 2 насчитал " + sums[1]);
        System.out.println("общая сумма = " + total + ", ожидали = " + expected);
        assert total == expected : "сумма не сошлась";
        System.out.println("2 продюсера + 2 консьюмера: ок");
    }

    static Thread producer(final BoundedBuffer<Integer> buffer, final int from, final int to) {
        return new Thread(new Runnable() {
            public void run() {
                try {
                    for (int i = from; i <= to; i++) {
                        buffer.put(i);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException(e);
                }
            }
        });
    }

    static Thread consumer(final BoundedBuffer<Integer> buffer, final int count, final long[] sums, final int index) {
        return new Thread(new Runnable() {
            public void run() {
                try {
                    long s = 0;
                    for (int i = 0; i < count; i++) {
                        s += buffer.take();
                    }
                    sums[index] = s;
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException(e);
                }
            }
        });
    }
}
