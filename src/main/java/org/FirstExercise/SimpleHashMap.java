package org.FirstExercise;

import java.util.ArrayList;
import java.util.LinkedList;

public class SimpleHashMap<K, V> {

    /**
     * Одна запись (пара: ключ-значение).
     */

    private static class Entry<K, V> {
        K key;
        V value;

        Entry(K key, V value) {
            this.key = key;
            this.value = value;
        }
    }

    /**
     * Основное хранилище: ArrayList из корзин (buckets).
     * Каждая корзина — это LinkedList записей.
     */

    private ArrayList<LinkedList<Entry<K, V>>> buckets;

    // Размер массива корзин.
    private static final int CAPACITY = 16;

    // Конструктор.
    public SimpleHashMap() {
        // Создаём ArrayList нужной ёмкости.
        buckets = new ArrayList<>(CAPACITY);

        // Заполняем пустыми списками (инициализируем каждую корзину).
        for (int i = 0; i < CAPACITY; i++) {
            buckets.add(null); // сначала null, потом создадим LinkedList при первом добавлении.
        }
    }

    // Простейшая хэш-функция: хэш-код ключа обрезаем до размера массива.
    private int getBucketIndex(K key) {
        if (key == null) return 0;
        // Возвращаем номер корзины (от 0 до CAPACITY-1).
        return Math.abs(key.hashCode() % CAPACITY);
    }

    // Метод put — добавить или заменить значение.
    public void put(K key, V value) {
        int index = getBucketIndex(key);

        // Получаем корзину (LinkedList) по индексу.
        LinkedList<Entry<K, V>> bucket = buckets.get(index);

        // Если корзина пуста — создаём новый LinkedList.
        if (bucket == null) {
            bucket = new LinkedList<>();
            buckets.set(index, bucket);
        }

        // Ищем, нет ли уже такого ключа в этой корзине.
        for (Entry<K, V> entry : bucket) {
            if (entry.key.equals(key)) {
                // Ключ уже есть — заменяем значение.
                entry.value = value;
                return;
            }
        }

        // Ключа не было — добавляем новую запись в конец списка.
        bucket.add(new Entry<>(key, value));
    }

    // Метод get — получить значение по ключу.
    public V get(K key) {
        int index = getBucketIndex(key);
        LinkedList<Entry<K, V>> bucket = buckets.get(index);

        if (bucket == null) return null; // Корзина пуста.

        // Ищем в списке запись с таким ключом.
        for (Entry<K, V> entry : bucket) {
            if (entry.key.equals(key)) {
                return entry.value; // Если нашли.
            }
        }
        return null; // Если ключа нет.
    }

    // Метод remove — удалить запись по ключу.
    public void remove(K key) {
        int index = getBucketIndex(key);
        LinkedList<Entry<K, V>> bucket = buckets.get(index);

        if (bucket == null) return;  // Если корзины нет — нечего удалять.

        // Проходим по списку, ищем нужный ключ.
        for (Entry<K, V> entry : bucket) {
            if (entry.key.equals(key)) {
                bucket.remove(entry); // Удаляем из LinkedList.
                // Если список стал пустым, можно положить null (необязательно).
                if (bucket.isEmpty()) {
                    buckets.set(index, null);
                }
                return;
            }
        }
    }

    /**
     * Для проверки — выведем всё содержимое.
    */

    public void printAll() {
        for (int i = 0; i < buckets.size(); i++) {
            LinkedList<Entry<K, V>> bucket = buckets.get(i);
            if (bucket != null && !bucket.isEmpty()) {
                System.out.print("Bucket " + i + ": ");
                for (Entry<K, V> entry : bucket) {
                    System.out.print("[" + entry.key + "=" + entry.value + "] ");
                }
                System.out.println();
            }
        }
    }

    /**
     * Проверяем работу.
    */

    public static void main(String[] args) {
        SimpleHashMap<String, Integer> map = new SimpleHashMap<>();

        map.put("apple", 5);
        map.put("banana", 7);
        map.put("cat", 3);
        map.put("apple", 10);  // замена

        System.out.println("get apple: " + map.get("apple"));   // 10
        System.out.println("get banana: " + map.get("banana")); // 7

        map.remove("banana");
        System.out.println("get banana after remove: " + map.get("banana")); // null

        map.printAll();  // покажет, в каких корзинах - что лежит.
    }
}