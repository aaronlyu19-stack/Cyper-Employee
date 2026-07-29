package cn.caijiajia.payment.service.channel;

import cn.caijiajia.payment.service.configuration.Configs;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.util.PayLog;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Set;

/**
 * 渠道配置服务类
 * Created by chencheng on 2017/8/7.
 */
@Slf4j
@Service
public class ChannelConfigService {

    private static final PayLog PAY_LOG = PayLog.of(log);

    private static final String WITHHOLD = "WITHHOLD";
    private static final String SHARE = "SHARE";

    @Autowired
    private Configs configs;

    private JSONObject queryChannelConfig(String bizCode,ThirdPartyChannel channel){
        if(configs.getChannelBizConfigInfo() != null){
            Map<String, Object> channelBizConfigInfo = configs.getChannelBizConfigInfo();
            Object bizConfig = channelBizConfigInfo.get(bizCode);
            if(bizConfig != null){
                JSONObject bizConfigJson = (JSONObject) JSONObject.toJSON(bizConfig);
                return bizConfigJson.getJSONObject(channel.toString());
            }
        }
        return null;
    }

    /**
     * 查询宝付证书名称配置
     */
    public Set<String> queryBaofooKeysName(){
        Set<String> keyNames = Sets.newHashSet();
        if(configs.getChannelBizConfigInfo() != null) {
            Map<String, Object> channelBizConfigInfo = configs.getChannelBizConfigInfo();
            for (Object bizConfig : channelBizConfigInfo.values()) {
                JSONObject bizConfigJson = (JSONObject) JSONObject.toJSON(bizConfig);
                JSONObject baofoo = bizConfigJson.getJSONObject(ThirdPartyChannel.BAOFOOPAY.toString());
                if(baofoo != null){
                    for (String bizType : baofoo.keySet()) {
                        if(!SHARE.equals(bizType)){
                            JSONObject obj = baofoo.getJSONObject(bizType);
                            keyNames.add(obj.getString("pfxpath"));
                            keyNames.add(obj.getString("cerpath"));
                        }
                    }
                }

            }
        }
        return keyNames;
    }

    /**
     * 查询公共参数
     */
    public Map<String, String> queryPublicParams(String bizCode,String bizType, ThirdPartyChannel thirdPartyChannel) {
        PAY_LOG.warn(null, "「ChannelConfig优化」不应该再通过该接口获取配置"
            + "，bizCode：" + bizCode
            + "，bizType：" + bizType
            + "，thirdPartyChannel：" + thirdPartyChannel);
        JSONObject config = queryChannelConfig(bizCode,thirdPartyChannel);
        if(config != null){
            if(StringUtils.isBlank(bizType)){
                bizType = WITHHOLD;
            }
            if(StringUtils.isNotEmpty(config.getString(bizType))){
                return JSONObject.parseObject(config.getString(bizType),Map.class);
            }

        }
        return null;
    }
}
