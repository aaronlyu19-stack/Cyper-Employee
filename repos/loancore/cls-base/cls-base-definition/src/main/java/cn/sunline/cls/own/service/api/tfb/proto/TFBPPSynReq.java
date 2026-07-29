package cn.sunline.cls.own.service.api.tfb.proto;

import cn.sunline.yer.dictionary.api.pp.protocol.PushReq;

/**
 * <pre>
 * 放款支持回调入参,增加分布式锁属性
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/3/18
 */
public class TFBPPSynReq extends PushReq {

    private static final long serialVersionUID = 2166065669246285996L;

    private String lockKey;

    public String getLockKey() {
        return lockKey;
    }

    public void setLockKey(String lockKey) {
        this.lockKey = lockKey;
    }
}
