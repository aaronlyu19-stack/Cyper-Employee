package cn.caijiajia.channelcoreapi.integration.channelgw.impl;

import cn.caijiajia.channelcoreapi.config.ChannelGwConfig;
import cn.caijiajia.channelcoreapi.constants.CallError;
import cn.caijiajia.channelcoreapi.constants.DateStyle;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.convertor.ChannelGwMapping;
import cn.caijiajia.channelcoreapi.domain.channelgw.ChannelGwResponseBO;
import cn.caijiajia.channelcoreapi.domain.channelgw.ChannelGwSendMsgBO;
import cn.caijiajia.channelcoreapi.domain.channelgw.ChannelGwProperties;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.integration.BaseZhxDelegator;
import cn.caijiajia.channelcoreapi.integration.channelgw.IChannelGwDelegator;
import cn.caijiajia.channelcoreapi.util.DateUtil;
import cn.caijiajia.fundgwcommon.base.GateWayMessageRequest;
import cn.caijiajia.fundgwcommon.base.GateWayMessageResponse;
import cn.caijiajia.fundgwcommon.bo.MessageRequestHead;
import cn.caijiajia.fundgwfeign.send.service.TransmissionSendService;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * @author liuchenglong
 * @date 2025-02-26 18:23
 */
@Slf4j
@Service
public class ZhxChannelGwDelegatorImpl extends BaseZhxDelegator implements IChannelGwDelegator {

    @Autowired
    private ChannelGwConfig channelGwConfig;
    @Autowired
    private TransmissionSendService transmissionSendService;

    @Override
    public ChannelGwResponseBO sendMsg(ChannelGwSendMsgBO msgBO) {
    	 GateWayMessageRequest buildGwReq = buildGwReq(msgBO);
    	 final String reqJson = JSON.toJSONString(buildGwReq); //解决换味道
         log.info("网关发起请求, request:{}", reqJson);
         GateWayMessageResponse gwResp = super.apply(buildGwReq, transmissionSendService::send);
         final String respJson = JSON.toJSONString(gwResp);
         log.info("网关接受响应, response: {}", respJson);
         if (!gwResp.getHead().isSuccess()) {
             log.warn("网关通信失败, request:{}", reqJson);
             throw new ApiBizException(ResponseEnum.CALL_EXTERNAL_ERROR, "网关通信失败");
         }
         return ChannelGwMapping.INSTANCE.convertToFundGwResponseBO(gwResp);
    }

    /**
     * 封装网关请求
     *
     * @param msgBO 请求消息体
     * @return 网关请求
     */
    private GateWayMessageRequest buildGwReq(ChannelGwSendMsgBO msgBO) {
        ChannelGwProperties channelGwProperties = channelGwConfig.getOrgChannelGwProperties();
        return GateWayMessageRequest.builder().appId(msgBO.getAppId())
                .head(MessageRequestHead.builder().createDate(DateUtil.currentTime(DateStyle.YYYY_MM_DD_HH_MM))
                        .msgDirect(channelGwProperties.getMsgDirect())
                        .version(channelGwProperties.getVersion())
                        .uid(UUID.randomUUID().toString())
                        .receiveSystem(channelGwProperties.getReceiveSystem())
                        .sendSystem(channelGwProperties.getSendSystem())
                        .requestMsgId(UUID.randomUUID().toString()).build())
                .messageBody(msgBO.getMessage())
                .interfaceId(msgBO.getInterfaceId()).build();
    }

    @Override
    protected String callError() {
        return CallError.CALL_CHANNEL_GW_ERROR.getMsg();
    }
}
