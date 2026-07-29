package cn.caijiajia.channelcoreapi.integration.etunnel.impl;

import cn.caijiajia.channelcoreapi.constants.CallError;
import cn.caijiajia.channelcoreapi.integration.BaseHbDelegator;
import cn.caijiajia.channelcoreapi.integration.etunnel.feignclient.EtunnelFeignClient;
import cn.caijiajia.channelcoreapi.integration.etunnel.IEtunnelDelegator;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * 大数据撞库服务
 *
 * @author 黄士民
 * @date 2025/1/8 14:22
 */
@Slf4j
@Component
public class HbEtunnelDelegator extends BaseHbDelegator implements IEtunnelDelegator {

    /**
     * etunnel 出参手机号
     */
    private static final String PHN = "PHN";
    /**
     * etunnel 入参md5类型
     */
    private static final String PHN_MD5 = "PHN_MD5";
    /**
     * etunnel 入参r_e
     */
    private static final String R_E = "channelcore";

    @Autowired
    private EtunnelFeignClient etunnelFeignClient;

    /**
     * 通过etunnel转换手机号明文
     *
     * @param channel
     * @param mobileMd5
     * @return
     */
    @Override
    public String getMobileFromEtunnel(String channel, String mobileMd5) {
        return super.apply(() -> {
            List<Map<String, String>> etunnelTag = etunnelFeignClient.getDecodeData(mobileMd5.toLowerCase(), PHN_MD5, R_E);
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


    @Override
    protected String callError() {
        return CallError.CALL_ETUNNEL_ERROR.getMsg();
    }

}
