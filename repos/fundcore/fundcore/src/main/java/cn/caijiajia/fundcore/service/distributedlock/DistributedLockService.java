package cn.caijiajia.fundcore.service.distributedlock;

import cn.caijiajia.redis.client.DistributedLock;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.function.Supplier;

/**
 * 公用分布式锁使用类
 *
 * @author 黄士民
 * @date 2025/6/1 19:58
 */
@Slf4j
@Service
public class DistributedLockService {

    @Autowired
    protected DistributedLock distributedLock;

    /**
     * 带锁执行子借据还款计划相关操作，避免并发问题
     *
     * @param key      分布式锁的键，用于唯一标识锁
     * @param supplier 一个函数式接口，代表要执行的操作，可返回任意类型的结果
     * @param <T>      泛型类型，代表 supplier 操作的返回类型
     * @return supplier 操作的返回结果
     */
    public  <T> T executeSubRepayPlan(String key, Supplier<T> supplier) {
        try {
            // 获取分布式锁
            distributedLock.lock(key);
            // 执行 supplier 操作并返回结果
            return supplier.get();
        } catch (Exception e) {
            // 添加日志记录，便于排查问题
            log.error("执行带锁操作失败，key={}", key, e);
            // 保留原始异常传播
            throw e;
        } finally {
            // 释放分布式锁
            distributedLock.unlock(key);
        }
    }
}
