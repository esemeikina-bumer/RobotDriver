package ru.netology;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class RobotRouteAnalyzer {
    public static final Map<Integer, Integer> sizeToFreq = new HashMap<>();

    public static String generateRoute(String letters, int length) {
        Random random = new Random();
        StringBuilder route = new StringBuilder();
        for (int i = 0; i < length; i++) {
            route.append(letters.charAt(random.nextInt(letters.length())));
        }
        return route.toString();
    }

    public static void main(String[] args) throws InterruptedException {
        List<Thread> threads = new ArrayList<>();

        //количество генерируемых маршрутов равно 1000

        for (int i = 0; i < 1000; i++) {
            Thread thread = new Thread(() -> {
                String route = generateRoute("RLRFR", 100);
                int countR = countLetters(route, 'R');

                synchronized (sizeToFreq) {
                    sizeToFreq.put(countR, sizeToFreq.getOrDefault(countR, 0) + 1);
                }
            });
            thread.start();
            threads.add(thread);
        }

        // Ждём завершения всех потоков
        for (Thread thread : threads) {
            thread.join();
        }

        printResults();
    }

    private static int countLetters(String route, char letter) {
        int count = 0;
        for (char c : route.toCharArray()) {
            if (c == letter) {
                count++;
            }
        }
        return count;
    }

    private static void printResults() {
        if (sizeToFreq.isEmpty()) {
            System.out.println("Нет данных для анализа");
            return;
        }

        // Находим самое частое повторение
        int maxFreq = Collections.max(sizeToFreq.values());
        int mostCommonSize = -1;
        for (Map.Entry<Integer, Integer> entry : sizeToFreq.entrySet()) {
            if (entry.getValue() == maxFreq) {
                mostCommonSize = entry.getKey();
                break;
            }
        }

        System.out.printf("Самое частое количество повторений %d (встретилось %d раз)%n",
                mostCommonSize, maxFreq);
        System.out.println("Другие размеры:");

        // Сортируем по убыванию частоты, затем по размеру
        List<Map.Entry<Integer, Integer>> entries = new ArrayList<>(sizeToFreq.entrySet());
        entries.sort((e1, e2) -> {
            int freqCompare = e2.getValue().compareTo(e1.getValue());
            if (freqCompare != 0) return freqCompare;
            return e1.getKey().compareTo(e2.getKey());
        });

        for (Map.Entry<Integer, Integer> entry : entries) {
            if (entry.getKey() != mostCommonSize) {
                System.out.printf("- %d (%d раз)%n", entry.getKey(), entry.getValue());
            }
        }
    }
}