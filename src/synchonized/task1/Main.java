package synchonized.task1;

import java.util.*;
import java.util.concurrent.*;

public class Main {
    private static final Map<Integer, Integer> SIZE_TO_FREQ = new TreeMap<>();
    private static final int COUNT_OF_THREADS = 1000;

    public static void main(String[] args) {
        ExecutorService executorService = Executors.newFixedThreadPool(COUNT_OF_THREADS);
        List<Future<Integer>> futures = new ArrayList<>(COUNT_OF_THREADS);
        Thread thread = new Thread(() -> {
            synchronized (SIZE_TO_FREQ) {
                try {
                    while (!Thread.interrupted()) {
                        SIZE_TO_FREQ.wait();
                        Map.Entry<Integer, Integer> max = Collections.max(SIZE_TO_FREQ.entrySet(),
                                Map.Entry.comparingByValue());
                        System.out.println("Лидер " + max.getKey() + " частота " + max.getValue());
                    }
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
        });
        thread.start();
        for (int i = 0; i < COUNT_OF_THREADS; i++) {
            Callable<Integer> callable = () -> {
                String s = generateRoute("RLRFR", 100);
                return countOfCharR(s);
            };
            futures.add(executorService.submit(callable));
        }
        for (Future<Integer> future : futures) {
            try {
                int result = future.get();
                synchronized (SIZE_TO_FREQ) {
                    SIZE_TO_FREQ.put(future.get(), SIZE_TO_FREQ.getOrDefault(result, 0) + 1);
                    SIZE_TO_FREQ.notify();
                }
            } catch (InterruptedException | ExecutionException e) {
                throw new RuntimeException(e);
            }
        }
        thread.interrupt();
        executorService.shutdown();

        Map<Integer, Integer> reversedMap = new TreeMap<>(Collections.reverseOrder());
        reversedMap.putAll(SIZE_TO_FREQ);
        Iterator<Map.Entry<Integer, Integer>> iterator = reversedMap.entrySet().iterator();
        boolean flag = true;
        while (iterator.hasNext()) {
            Map.Entry<Integer, Integer> entry = iterator.next();
            if (flag) {
                System.out.println("Самое частое количество повторений " + entry.getKey() + " (встретилось " + entry.getValue() + " раз)");
                System.out.println("Другие размеры:");
                flag = false;
            } else {
                System.out.println("- " + entry.getKey() + " (" + entry.getValue() + " раз)");
            }
        }
    }


    public static String generateRoute(String letters, int length) {
        Random random = new Random();
        StringBuilder route = new StringBuilder();
        for (int i = 0; i < length; i++) {
            route.append(letters.charAt(random.nextInt(letters.length())));
        }
        return route.toString();
    }

    public static Integer countOfCharR(String letters) {
        int count = 0;
        for (int i = 0; i < letters.length(); i++) {
            if (letters.charAt(i) == 'R') count++;
        }
        return count;
    }
}
