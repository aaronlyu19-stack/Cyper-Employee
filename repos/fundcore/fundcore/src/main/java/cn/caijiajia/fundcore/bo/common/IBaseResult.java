package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.fundcore.enums.StatusEnum;

/**
 * 通用结果接口
 *
 * @Author wangjingyuan
 * @Date 2019-05-07 14:43
 * @Version 1.0
 **/
public interface IBaseResult {

    /**
     * 获取状态值
     *
     * @return
     */
    StatusEnum getStatus();

    /**
     * 设置状态值
     *
     * @param status
     */
    void setStatus(StatusEnum status);

    /**
     * 获取返回码
     *
     * @return
     */
    String getRetCode();

    /**
     * 设置返回码
     *
     * @param retCode
     */
    void setRetCode(String retCode);

    /**
     * 获取返回信息
     *
     * @return
     */
    String getRetMsg();

    /**
     * 设置返回信息
     *
     * @param retMsg
     */
    void setRetMsg(String retMsg);
}
