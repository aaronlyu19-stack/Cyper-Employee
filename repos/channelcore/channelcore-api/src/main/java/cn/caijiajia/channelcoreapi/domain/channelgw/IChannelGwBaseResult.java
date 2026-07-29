package cn.caijiajia.channelcoreapi.domain.channelgw;

import cn.caijiajia.channelcoreapi.constants.creditcore.ChannelGwStatus;

/**
 * channelgw 响应结果基类
 *
 * @author liuchenglong
 * @date 2025-02-26 19:15
 */
public interface IChannelGwBaseResult {
    /**
     * 获取状态值
     *
     * @return 状态值
     */
    ChannelGwStatus getStatus();

    /**
     * 设置状态值
     *
     * @param status 状态值
     */
    void setStatus(ChannelGwStatus status);

    /**
     * 获取返回码
     *
     * @return 返回码
     */
    String getRetCode();

    /**
     * 设置返回码
     *
     * @param retCode 返回码
     */
    void setRetCode(String retCode);

    /**
     * 获取返回信息
     *
     * @return 返回信息
     */
    String getRetMsg();

    /**
     * 设置返回信息
     *
     * @param retMsg 返回信息
     */
    void setRetMsg(String retMsg);
}
