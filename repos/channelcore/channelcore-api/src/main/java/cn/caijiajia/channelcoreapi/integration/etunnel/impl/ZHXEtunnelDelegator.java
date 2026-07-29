package cn.caijiajia.channelcoreapi.integration.etunnel.impl;

import cn.caijiajia.channelcoreapi.config.ChannelApiConfigs;
import cn.caijiajia.channelcoreapi.config.ShuheVpcEgressConfig;
import cn.caijiajia.channelcoreapi.constants.CallError;
import cn.caijiajia.channelcoreapi.integration.BaseZhxDelegator;
import cn.caijiajia.channelcoreapi.integration.egressgateway.EgressGwFeignClient;
import cn.caijiajia.channelcoreapi.integration.etunnel.IEtunnelDelegator;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 中禾信大数据撞库
 *
 * @author liuchenglong
 * @date 2025-09-17 09:57
 */
@Slf4j
@Component
public class ZHXEtunnelDelegator extends BaseZhxDelegator implements IEtunnelDelegator {


    @Autowired
    private ChannelApiConfigs channelApiConfigs;
    @Autowired
    private EgressGwFeignClient egressGwFeignClient;

    /**
     * etunnel 出参手机号
     */
    private static final String PHN = "PHN";
    /**
     * etunnel 入参md5类型
     */
    private static final String PHN_MD5 = "PHN_MD5";


    @Override
    protected String callError() {
        return CallError.CALL_ETUNNEL_ERROR.getMsg();
    }


    @Override
    public String getMobileFromEtunnel(String channel, String mobileMd5) {
        return super.apply(() -> {
            List<Map<String, String>> etunnelTag = invokeRiskBizAccess(mobileMd5.toLowerCase());
            if (CollectionUtils.isNotEmpty(etunnelTag)) {
                final String phn = etunnelTag.stream()
                        .map(map -> map.get(PHN))
                        .filter(StringUtils::isNotBlank)
                        .findFirst()
                        .orElse(null);
                if (StringUtils.isBlank(phn)) {
                    log.warn("警告 etunnel channel:{}, mobileMd5:{} 未关联上手机明文", channel, mobileMd5);
                }
                return phn;
            }
            return null;
        });
    }

    private List<Map<String, String>> invokeRiskBizAccess(String mobileMd5) {
        ShuheVpcEgressConfig shuheVpcEgressConfig = channelApiConfigs.getShuheVpcEgressConfig();
        if (shuheVpcEgressConfig == null) {
            shuheVpcEgressConfig = ShuheVpcEgressConfig.builder().build();
        }
        String egressAlias = Optional.ofNullable(shuheVpcEgressConfig.getEtunnelUrl().getEgressAlias()).orElse(shuheVpcEgressConfig.getEgressAlias());
        String decodeDataUrl = String.format(shuheVpcEgressConfig.getEtunnelUrl().getDecodeData(), mobileMd5);
        Map<String, String> requestParam = new HashMap<>();
        requestParam.put("idType", PHN_MD5);
        String resp = egressGwFeignClient.getWithParams(
                egressAlias,
                String.format("%s%s", shuheVpcEgressConfig.getEtunnelUrl().getPath(), decodeDataUrl),
                new HashMap<>(),
                requestParam
        );
        return JSON.parseObject(resp, new TypeReference<List<Map<String, String>>>() {
        });
    }
}
