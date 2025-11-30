package atomic;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;

public class Main {
    public static AtomicInteger three = new AtomicInteger();
    public static AtomicInteger four = new AtomicInteger();
    public static AtomicInteger five = new AtomicInteger();

    public static void main(String[] args) {
        Random random = new Random();
        String[] texts = new String[100_000];
        for (int i = 0; i < texts.length; i++) {
            texts[i] = generateText("abc", 3 + random.nextInt(3));
        }
        Thread thread = new Thread(() -> {
            for (int i = 0; i < texts.length; i++) {
                if (!isEqualsChar(texts[i]) && isPalendrom(texts[i])) {
                    switch (texts[i].length()) {
                        case 3:
                            three.incrementAndGet();
                            return;
                        case 4:
                            four.incrementAndGet();
                            return;
                        case 5:
                            five.incrementAndGet();
                            return;
                        default:
                            return;
                    }
                }
            }
        });
        thread.start();
        Thread thread2 = new Thread(() -> {
            for (int i = 0; i < texts.length; i++) {
                if (isEqualsChar(texts[i])) {
                    switch (texts[i].length()) {
                        case 3:
                            three.incrementAndGet();
                            return;
                        case 4:
                            four.incrementAndGet();
                            return;
                        case 5:
                            five.incrementAndGet();
                            return;
                        default:
                            return;
                    }
                }
            }
        });
        thread2.start();
        Thread thread3 = new Thread(() -> {
            for (int i = 0; i < texts.length; i++) {
                if (isHight(texts[i])) {
                    switch (texts[i].length()) {
                        case 3:
                            three.incrementAndGet();
                            return;
                        case 4:
                            four.incrementAndGet();
                            return;
                        case 5:
                            five.incrementAndGet();
                            return;
                        default:
                            return;
                    }
                }
            }
        });
        thread3.start();
        thread.interrupt();
        thread2.interrupt();
        thread3.interrupt();
        System.out.println("Красивых слов с длиной 3: " + three.toString() + " шт\n" +
                "Красивых слов с длиной 4: " + four.toString() + " шт\n" +
                "Красивых слов с длиной 5: " + five.toString() + " шт");


    }

    public static String generateText(String letters, int length) {
        Random random = new Random();
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < length; i++) {
            text.append(letters.charAt(random.nextInt(letters.length())));
        }
        return text.toString();
    }

    public static Boolean isPalendrom(String s) {
        String revers = new StringBuilder(s).reverse().toString();
        if (s.equals(revers)) {
            return true;
        } else {
            return false;
        }
    }

    public static Boolean isEqualsChar(String s) {
        for (int i = 1; i < s.length(); i++) {
            if (s.charAt(i) != s.charAt(i - 1)) {
                return false;
            }
        }
        return true;
    }

    public static Boolean isHight(String s) {
        for (int i = 1; i < s.length(); i++) {
            if (s.charAt(i) <= s.charAt(i - 1)) {
                return false;
            }
        }
        return true;
    }
}