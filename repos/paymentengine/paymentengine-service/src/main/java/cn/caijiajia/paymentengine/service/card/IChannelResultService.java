package cn.caijiajia.paymentengine.service.card;

import cn.caijiajia.paymentengine.common.response.ChannelResultResp;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2021/12/09 14:41
 */
@Deprecated
public interface IChannelResultService {

    ChannelResultResp getChannelResult(String bizSerial);
}
