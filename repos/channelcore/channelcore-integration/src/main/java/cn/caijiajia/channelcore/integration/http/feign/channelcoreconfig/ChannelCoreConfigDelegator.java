package cn.caijiajia.channelcore.integration.http.feign.channelcoreconfig;

import cn.caijiajia.channelcoreconfig.common.constant.ModuleTypeEnum;
import cn.caijiajia.channelcoreconfig.common.req.ChannelConfigQueryListReq;
import cn.caijiajia.channelcoreconfig.common.req.ChannelConfigQueryReq;
import cn.caijiajia.channelcoreconfig.common.resp.ChannelConfigQueryListResp;
import cn.caijiajia.channelcoreconfig.common.resp.ChannelConfigQueryResp;
import cn.caijiajia.channelcoreconfig.feignclient.ChannelCoreConfigFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @description: 调用ChannelCoreConfig应用相关接口委托类
 * @author: xiajiyun
 * @createDate: 2023-05-06 10:40 上午
 */
@Slf4j
@Component
public class ChannelCoreConfigDelegator {

    @Autowired
    private ChannelCoreConfigFeignClient channelCoreConfigFeignClient;

    /**
     * 获取资产车间渠道配置
     *
     * @param configQueryReq
     * @return
     */
    public ChannelConfigQueryListResp queryChannelConfigList(ChannelConfigQueryListReq configQueryReq) {
        return channelCoreConfigFeignClient.queryChannelConfigList(configQueryReq);
    }

    public ChannelConfigQueryListReq buildChannelConfigQueryListReq(String channel, String channelGroup, List<ModuleTypeEnum> moduleTypeEnums) {
        ChannelConfigQueryListReq configQueryReq = new ChannelConfigQueryListReq();
        configQueryReq.setChannel(channel);
        configQueryReq.setChannelGroup(channelGroup);
        configQueryReq.setModuleKey(moduleTypeEnums);
        return configQueryReq;
    }


}
