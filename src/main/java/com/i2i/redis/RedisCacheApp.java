package com.i2i.redis;

import com.fasterxml.jackson.databind.ObjectMapper;
import redis.clients.jedis.Jedis;

public class RedisCacheApp {

    // number of dummy records to cache
    private static final int RECORD_COUNT = 10_000;

    // key prefix -> grouping person keys for readability in redisinsight
    private static final String KEY_PREFIX = "person:";

    public static void main(String[] args) {
        // mapper -> converting person objects to and from json
        ObjectMapper mapper = new ObjectMapper();

        // connecting to the local redis container on port 6379
        try (Jedis jedis = new Jedis("localhost", 6379)) {

            // verifying the connection before doing any work
            System.out.println("Connected to Redis: " + jedis.ping());

            // clearing previous data -> starting every run from a clean state
            jedis.flushAll();

            // insertion phase -> serializing each person and storing it under its key
            long insertStart = System.currentTimeMillis();
            for (int i = 1; i <= RECORD_COUNT; i++) {
                Person person = new Person(i, "Person-" + i, 18 + (i % 60));
                String json = mapper.writeValueAsString(person);
                jedis.set(KEY_PREFIX + i, json);
            }
            long insertEnd = System.currentTimeMillis();
            System.out.println("Inserted " + RECORD_COUNT + " records in "
                    + (insertEnd - insertStart) + " ms");

            // retrieval phase -> reading every record back from redis
            long readStart = System.currentTimeMillis();
            for (int i = 1; i <= RECORD_COUNT; i++) {
                String json = jedis.get(KEY_PREFIX + i);
                Person person = mapper.readValue(json, Person.class);

                // printing a few samples to verify data integrity
                if (i <= 5 || i % 2500 == 0) {
                    System.out.println("Retrieved -> " + person);
                }
            }
            long readEnd = System.currentTimeMillis();
            System.out.println("Retrieved " + RECORD_COUNT + " records in "
                    + (readEnd - readStart) + " ms");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}