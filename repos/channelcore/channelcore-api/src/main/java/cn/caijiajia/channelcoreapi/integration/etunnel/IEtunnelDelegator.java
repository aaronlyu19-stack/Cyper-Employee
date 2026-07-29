package cn.caijiajia.channelcoreapi.integration.etunnel;

import cn.caijiajia.channelcoreapi.integration.IDelegator;

/**
 * 大数据撞库服务
 *
 * @author 黄士民
 * @date 2025/1/8 14:22
 */
public interface IEtunnelDelegator extends IDelegator {

    /**
     * 根据手机号md5获取手机号
     *
     * @param channel   渠道
     * @param mobileMd5 手机号md5
     * @return
     */
    String getMobileFromEtunnel(String channel, String mobileMd5);

}
