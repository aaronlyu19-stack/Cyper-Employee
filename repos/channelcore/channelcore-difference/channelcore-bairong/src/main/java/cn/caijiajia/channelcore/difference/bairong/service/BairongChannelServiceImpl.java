package cn.caijiajia.channelcore.difference.bairong.service;

import cn.caijiajia.channelcore.entity.webvo.defaults.ChannelInfoResponse;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.service.common.channel.IchannelService;
import com.alibaba.fastjson.JSONObject;
import org.springframework.stereotype.Service;

import static cn.caijiajia.channelcore.difference.bairong.constants.BairongSystemConstant.RouteName_Code;

@Service
public class BairongChannelServiceImpl implements IchannelService {
    @Override
    public String getChannel() {
        return RouteName_Code;
    }

    @Override
    public ChannelInfoResponse getChannelInfo(String channel,JSONObject applyInfo) {
        JSONObject extendData=JSONObject.parseObject(String.valueOf(applyInfo.get("extendData")));
        ChannelInfoResponse channelInfoResponse=new ChannelInfoResponse();
        channelInfoResponse.setReasonCode(RespChannelCoreCode.SUCCESS.getCode());
        channelInfoResponse.setReasonMsg(RespChannelCoreCode.SUCCESS.getMsg());
        channelInfoResponse.setResult(RespChannelCoreCode.STATUS_S.getCode());
        channelInfoResponse.setChannelLv1(channel);
        channelInfoResponse.setChannelLv2(extendData.get("agentId"));
        channelInfoResponse.setChannelLv2Name(extendData.get("agentName"));
        return channelInfoResponse;
    }
}
