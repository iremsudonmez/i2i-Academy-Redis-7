# i2i-Academy-Redis-7

Redis in-memory caching demo built with Docker and a Java (Jedis) client.

## Overview
This project runs a Redis container and its RedisInsight GUI via Docker Compose,
then uses a Java client to cache and retrieve 10,000 `Person` records.

## Stack
- Redis (`redis:latest`)
- RedisInsight (`redis/redisinsight:latest`)
- Java 21+ with Maven
- Jedis (Redis Java client)
- Jackson (JSON serialization)

## Run the infrastructure
    docker compose up -d
Redis is exposed on port `6379` and RedisInsight on `http://localhost:5540`.

## Run the application
    mvn compile exec:java
The app clears existing data, inserts 10,000 `Person` records as JSON,
then reads them all back and prints sample records to the console.

## RedisInsight
Open `http://localhost:5540` and add a database with host `redis` and port `6379`
to inspect the cached `person:*` keys.