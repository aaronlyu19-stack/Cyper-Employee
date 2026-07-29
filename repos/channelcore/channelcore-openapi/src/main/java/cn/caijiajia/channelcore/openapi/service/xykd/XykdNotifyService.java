package cn.caijiajia.channelcore.openapi.service.xykd;

import cn.caijiajia.channelcore.config.service.notify.ConfigNotifyService;
import cn.caijiajia.channelcore.openapi.entity.xykd.NotifyRequest;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * <pre>
 * 回调服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/6/16
 */
@Service("xykdNotifyService")
public class XykdNotifyService {

    @Autowired
    private ConfigNotifyService configNotifyService;

    /**
     * 回调第三方渠道
     * @param channel
     * @param egressAlias
     * @param functionCode
     * @param url
     * @param appId
     * @param data
     */
    public void notify(String channel, String egressAlias, String functionCode, String url, String appId, Object data) {
        final NotifyRequest notifyRequest = this.buildNotifyRequest(appId, data);
        configNotifyService.egressPost(channel, egressAlias, functionCode, url, JSON.toJSONString(notifyRequest)
                , Maps.newHashMap(), null, false);
    }

    private NotifyRequest buildNotifyRequest(String appId, Object data) {
        long timestamp = System.currentTimeMillis() / 1000;
        return NotifyRequest.builder()
                .referralKey(appId)
                .content(data)
                .timestamp(timestamp >= Integer.MAX_VALUE ? 999999 : timestamp)
                .build();
    }

}
