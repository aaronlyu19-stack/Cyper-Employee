package cn.caijiajia.channelcore.openapi.service.nwd;

import cn.caijiajia.channelcore.config.service.notify.ConfigNotifyService;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.openapi.constant.nwd.NwdNotifyType;
import cn.caijiajia.channelcore.openapi.entity.nwd.NwdNotifyRequest;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * <pre>
 * 你我贷回调服务
 * </pre>
 */
@Service("nwdNotifyService")
public class NwdNotifyService {

    @Autowired
    private ConfigNotifyService configNotifyService;

    /**
     * 回调你我贷
     * @param channel 渠道
     * @param egressAlias 网关别名
     * @param functionCode  functionCode
     * @param url url
     * @param appId appId
     * @param data data
     * @param applyNo applyNo
     * @param notifyType notifyType
     * @param bizCode bizCode
     */
    public void notify(String channel, String egressAlias, String functionCode, String url, String appId, Response data, String applyNo, NwdNotifyType notifyType, Integer bizCode) {
        final NwdNotifyRequest notifyRequest = this.buildNotifyRequest(appId, data, applyNo, notifyType, bizCode);
        configNotifyService.egressPost(channel, egressAlias, functionCode, url, JSON.toJSONString(notifyRequest)
                , Maps.newHashMap(), null, false);
    }

    private NwdNotifyRequest buildNotifyRequest(String appId, Response data, String applyNo, NwdNotifyType notifyType, Integer bizCode) {
        return NwdNotifyRequest.builder()
                .orderId(applyNo)
                .type(notifyType.toString())
                .bizCode(bizCode)
                .channelCode(appId)
                .channelCode(appId)
                .data(data)
                .build();
    }

}
