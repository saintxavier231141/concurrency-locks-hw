public class Main {

    public static void main(String[] args) throws InterruptedException {
        final BoundedBuffer<Integer> buffer = new BoundedBuffer<Integer>(10);
        final int n = 1000;

        Thread producer = new Thread(new Runnable() {
            public void run() {
                try {
                    for (int i = 1; i <= n; i++) {
                        buffer.put(i);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException(e);
                }
            }
        });

        final long[] sum = new long[1];
        Thread consumer = new Thread(new Runnable() {
            public void run() {
                try {
                    long s = 0;
                    for (int i = 0; i < n; i++) {
                        s += buffer.take();
                    }
                    sum[0] = s;
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException(e);
                }
            }
        });

        producer.start();
        consumer.start();
        producer.join();
        consumer.join();

        long expected = (long) n * (n + 1) / 2;
        System.out.println("сумма = " + sum[0] + ", ожидали = " + expected);
        assert sum[0] == expected : "сумма не сошлась";
        System.out.println("ок");
    }
}
