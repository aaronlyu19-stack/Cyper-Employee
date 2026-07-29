package cn.caijiajia.channelcore.service.common.channel;

import cn.caijiajia.channelcore.entity.webvo.defaults.ChannelInfoResponse;
import com.alibaba.fastjson.JSONObject;

public interface IchannelService {

    String getChannel();

    ChannelInfoResponse getChannelInfo(String channel,JSONObject applyInfo);

}
