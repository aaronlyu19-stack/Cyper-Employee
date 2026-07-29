package cn.caijiajia.repayfront.client;

import cn.caijiajia.assemble.element.domainobj.channelcore.ChannelPartnerElementObject;
import cn.caijiajia.assemble.element.domainobj.channelcore.RepayConfigElementObject;
import cn.caijiajia.channelcoreconfig.common.constant.ModuleTypeEnum;
import cn.caijiajia.channelcoreconfig.common.req.ChannelConfigQueryListReq;
import cn.caijiajia.channelcoreconfig.common.req.ChannelPartnerReq;
import cn.caijiajia.channelcoreconfig.common.resp.ChannelConfigQueryListResp;
import cn.caijiajia.channelcoreconfig.common.resp.ChannelPartnerQueryResp;
import cn.caijiajia.channelcoreconfig.feignclient.ChannelCoreConfigFeignClient;
import cn.caijiajia.repayfront.configuration.Configs;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2023/08/24 14:19
 */
@Service
public class ChannelCoreConfigClient {

    @Autowired
    private ChannelCoreConfigFeignClient channelCoreConfigFeignClient;

    @Autowired
    private Configs configs;
    /**
     * 根据渠道查询资产车间还款配置
     * @param channel
     * @return
     */
    public RepayConfigElementObject queryChannelRepayConfig(String channel){
        Map<String, String> channelcoreApiConfigMap = configs.getChannelcoreApiConfigMap();
        if(MapUtils.isEmpty(channelcoreApiConfigMap) || StringUtils.isBlank(channelcoreApiConfigMap.get(channel))){
            return null;
        }
        ChannelConfigQueryListReq configQueryListReq = ChannelConfigQueryListReq.builder()
                .channel(channel)
                .channelGroup(channelcoreApiConfigMap.get(channel))
                .moduleKey(Lists.newArrayList(ModuleTypeEnum.REPAY_CONFIG))
                .build();
        ChannelConfigQueryListResp channelConfigQueryListResp = channelCoreConfigFeignClient.queryChannelConfigList(configQueryListReq);
        if(channelConfigQueryListResp != null && channelConfigQueryListResp.getRepayConfig() != null){
            return channelConfigQueryListResp.getRepayConfig();
        }
        return null;
    }

    /**
     * 获取所有API渠道信息
     * @return API渠道列表
     */
    public List<ChannelPartnerElementObject> queryAPIChannelList(){
        //获取渠道
        ChannelPartnerQueryResp channelPartnerQueryResp = channelCoreConfigFeignClient.queryChannelPartner(ChannelPartnerReq.builder().build());
        if(channelPartnerQueryResp == null || CollectionUtils.isEmpty(channelPartnerQueryResp.getChannelPartnerList())){
            return Lists.newArrayList();
        }
        //返回渠道
        return channelPartnerQueryResp.getChannelPartnerList();
    }
}
