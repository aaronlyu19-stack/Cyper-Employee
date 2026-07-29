package cn.caijiajia.lendengine.lendapply.service.middleware.distributedlock.service.bo;

import lombok.Data;

/**
 * @author liMingLiang
 * @date 2020/1/6
 */
@Data
public class TryLockResult<T> {

    private boolean tryLock;

    private T payLoad;
}
