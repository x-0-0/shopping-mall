package com.ecommerce.utils;

public class SnowFlakeUtil {

    private static final long START_STAMP = 1420041600000L;

    private static final long WORKER_ID_BITS = 5L;
    private static final long DATACENTER_ID_BITS = 5L;
    private static final long SEQUENCE_BITS = 12L;

    private static final long MAX_WORKER_ID = ~(-1L << WORKER_ID_BITS);
    private static final long MAX_DATACENTER_ID = ~(-1L << DATACENTER_ID_BITS);

    private static final long WORKER_ID_SHIFT = SEQUENCE_BITS;
    private static final long DATACENTER_ID_SHIFT = SEQUENCE_BITS + WORKER_ID_BITS;
    private static final long TIMESTAMP_LEFT_SHIFT = SEQUENCE_BITS + WORKER_ID_BITS + DATACENTER_ID_BITS;

    private static final long SEQUENCE_MASK = ~(-1L << SEQUENCE_BITS);

    private final long workerId;
    private final long datacenterId;
    private long sequence = 0L;
    private long lastStamp = -1L;

    private static volatile SnowFlakeUtil instance;

    private SnowFlakeUtil(long workerId, long datacenterId) {
        if (workerId > MAX_WORKER_ID || workerId < 0) {
            throw new IllegalArgumentException(String.format("worker Id can't be greater than %d or less than 0", MAX_WORKER_ID));
        }
        if (datacenterId > MAX_DATACENTER_ID || datacenterId < 0) {
            throw new IllegalArgumentException(String.format("datacenter Id can't be greater than %d or less than 0", MAX_DATACENTER_ID));
        }
        this.workerId = workerId;
        this.datacenterId = datacenterId;
    }

    public static SnowFlakeUtil getInstance() {
        if (instance == null) {
            synchronized (SnowFlakeUtil.class) {
                if (instance == null) {
                    instance = new SnowFlakeUtil(1, 1);
                }
            }
        }
        return instance;
    }

    public synchronized long nextId() {
        long stamp = getNewStamp();
        if (stamp < lastStamp) {
            throw new RuntimeException(String.format("Clock moved backwards. Refusing to generate id for %d milliseconds", lastStamp - stamp));
        }
        if (stamp == lastStamp) {
            sequence = (sequence + 1) & SEQUENCE_MASK;
            if (sequence == 0) {
                stamp = tilNextMillis(lastStamp);
            }
        } else {
            sequence = 0L;
        }
        lastStamp = stamp;
        return ((stamp - START_STAMP) << TIMESTAMP_LEFT_SHIFT)
                | (datacenterId << DATACENTER_ID_SHIFT)
                | (workerId << WORKER_ID_SHIFT)
                | sequence;
    }

    private long tilNextMillis(long lastStamp) {
        long stamp = getNewStamp();
        while (stamp <= lastStamp) {
            stamp = getNewStamp();
        }
        return stamp;
    }

    private long getNewStamp() {
        return System.currentTimeMillis();
    }

    public static long generateId() {
        return getInstance().nextId();
    }
}
