package cn.sunline.cls.own.service.api.common;

import cn.sunline.rpc.common.txn.process.ReqInfo;

import java.util.List;


/**
 * <pre>
 * 需要加锁的请求
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/3/4
 */
public class LockReqInfo extends ReqInfo {

    private static final long serialVersionUID = 2142389928603751608L;

    private String lockKey;

    private List<String> lockKeys;

    public String getLockKey() {
        return lockKey;
    }

    public void setLockKey(String lockKey) {
        this.lockKey = lockKey;
    }

    public List<String> getLockKeys() {
        return lockKeys;
    }

    public void setLockKeys(List<String> lockKeys) {
        this.lockKeys = lockKeys;
    }
}
