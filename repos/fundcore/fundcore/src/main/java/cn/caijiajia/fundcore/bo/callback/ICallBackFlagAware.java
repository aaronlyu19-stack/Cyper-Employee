package cn.caijiajia.fundcore.bo.callback;

import cn.caijiajia.fundcore.enums.TransCodeEnum;

/**
 * 回调阶段标识
 *
 * @Author wangjingyuan
 * @Date 2019-08-15 16:33
 * @Version 1.0
 **/
public interface ICallBackFlagAware {

    /**
     * 获取回调标识
     *
     * @return
     */
    TransCodeEnum getCallBackFlag();

    /**
     * 设置回调标识
     *
     * @param callBackFlag
     */
    void setCallBackFlag(TransCodeEnum callBackFlag);
}
