package cn.caijiajia.payment.mgr.bo.common;

import lombok.Data;

/**
 * 尝试加锁结果
 */
@Data
public class TryLockMgrResult<T> {

    private boolean tryLock;

    private T payLoad;
}
