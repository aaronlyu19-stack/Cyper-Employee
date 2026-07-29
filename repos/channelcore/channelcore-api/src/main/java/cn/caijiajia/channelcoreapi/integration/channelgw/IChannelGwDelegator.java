package cn.caijiajia.channelcoreapi.integration.channelgw;

import cn.caijiajia.channelcoreapi.domain.channelgw.ChannelGwResponseBO;
import cn.caijiajia.channelcoreapi.domain.channelgw.ChannelGwSendMsgBO;
import cn.caijiajia.channelcoreapi.integration.IDelegator;

/**
 * 调用报文网关应用相关接口委托类
 *
 * @author liuchenglong
 * @date 2025-02-26 18:13
 */
public interface IChannelGwDelegator extends IDelegator {

    /**
     * 调用报文网关发送报文
     *
     * @param msgBO 请求消息体
     * @return 报文网关返回结果
     */
    ChannelGwResponseBO sendMsg(ChannelGwSendMsgBO msgBO);
}
