package cn.caijiajia.channelcore.service.migrate;

import cn.caijiajia.channelcore.constants.channelfront.Constants;
import cn.caijiajia.channelcore.entity.config.ChannelMigrateInterfaceGrayConfig;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.feign.client.HttpClientServiceTemplate;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static cn.caijiajia.channelcore.constants.channelfront.Constants.BIZ_REQUEST_INTERFACE_CODE;

/**
 * api迁移服务
 *
 * @author liuchenglong
 * @date 2025-06-27 10:03
 */
@Service
public class ApiMigrateService {

    @Autowired
    private HttpClientServiceTemplate httpClient;
    @Autowired
    private Configs configs;
    @Autowired
    private List<IMigrateGrayDecision> migrateGrayDecisionList;

    /**
     * 是否完成迁移
     *
     * @param channel 渠道
     * @return true-完成迁移，可全量；false-未完成迁移
     */
    public boolean completeMigrate(String channel) {
        List<String> apiTotalMigrateChannelList = configs.getApiTotalMigrateChannelList();
        return CollectionUtils.isNotEmpty(apiTotalMigrateChannelList) && apiTotalMigrateChannelList.contains(channel);
    }

    /**
     * 是否在迁移灰度中
     *
     * @param channel     渠道
     * @param requestBody 请求体（明文）
     * @return true 在灰度中；false 不在灰度中
     */
    public boolean inGray(String channel, String requestBody) {
        Map<String, ChannelMigrateInterfaceGrayConfig> migrateInterfaceGrayMap = configs.getMigrateInterfaceGrayMap();
        // 灰度配置为空
        if (MapUtils.isEmpty(migrateInterfaceGrayMap)) {
            return false;
        }
        ChannelMigrateInterfaceGrayConfig migrateInterfaceGrayConfig = migrateInterfaceGrayMap.get(channel);
        // 渠道配置不存在 or 灰度开关未开启
        if (migrateInterfaceGrayConfig == null || !Objects.equals(migrateInterfaceGrayConfig.getGraySwitch(), Boolean.TRUE)) {
            return false;
        }
        IMigrateGrayDecision migrateGrayDecision = fetchMigrateGrayDecision(channel);
        // 为获取到灰度决策
        if (migrateGrayDecision == null) {
            return false;
        }
        String interfaceCode = (String) HttpReqContextLocal.getArgs().get(BIZ_REQUEST_INTERFACE_CODE);
        // 根据灰度决策判断是否在灰度中
        return migrateGrayDecision.inGray(channel, interfaceCode, requestBody, migrateInterfaceGrayConfig);
    }

    /**
     * 请求channelgw
     *
     * @param channel 渠道
     * @param rawBody 原始请求体（密文）
     * @return 响应结果
     */
    public String invokeChannelGw(String channel, String rawBody) {
        try {
            String interfaceCode = getInterfaceCode();
            Map<String, Map<String, String>> channelInterfaceGwUriMapping = configs.getChannelInterfaceGwUriMapping();
            if (MapUtils.isEmpty(channelInterfaceGwUriMapping) || !channelInterfaceGwUriMapping.containsKey(channel)) {
                throw new CjjClientException(500, "渠道接口与网关地址映射配置缺失");
            }
            Map<String, String> channelInterfaceGwUriMap = channelInterfaceGwUriMapping.get(channel);
            if (MapUtils.isEmpty(channelInterfaceGwUriMap) || StringUtils.isBlank(channelInterfaceGwUriMap.get(interfaceCode))) {
                String msg = String.format("渠道接口与网关地址映射配置缺失, channel: %s, interfaceCode: %s", channel, interfaceCode);
                throw new CjjClientException(500, msg);
            }
            String gwUri = channelInterfaceGwUriMap.get(interfaceCode);
            Map<String, String> headers = new HashMap<>(8);
            String uri = String.format("/channelgw/reMsg/%s?r_c=%s", gwUri, channel);
            return httpClient.doPostJson("channelgw", uri, rawBody, headers, null);
        } finally {
            HttpReqContextLocal.clear();
        }
    }

    /**
     * 获取渠道灰度决策实现
     *
     * @param channel 渠道
     * @return 渠道灰度决策实现
     */
    public IMigrateGrayDecision fetchMigrateGrayDecision(String channel) {
        if (CollectionUtils.isEmpty(migrateGrayDecisionList)) {
            return null;
        }
        for (IMigrateGrayDecision migrateGrayDecision : migrateGrayDecisionList) {
            if (CollectionUtils.isEmpty(migrateGrayDecision.supportChannels())) {
                return null;
            }
            if (migrateGrayDecision.supportChannels().contains(channel)) {
                return migrateGrayDecision;
            }
        }
        return null;
    }


    private String getInterfaceCode() {
        return (String) HttpReqContextLocal.getArgs().get(Constants.BIZ_REQUEST_INTERFACE_CODE);
    }
}
