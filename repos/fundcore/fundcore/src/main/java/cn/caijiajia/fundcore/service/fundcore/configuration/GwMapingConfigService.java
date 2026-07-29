package cn.caijiajia.fundcore.service.fundcore.configuration;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.Tuple;
import cn.caijiajia.fundcore.bo.config.GatewayConfig;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;

/**
 * 网关映射配置
 *
 * @Author wangjingyuan
 * @Date 2019-08-15 15:53
 * @Version 1.0
 **/
@Slf4j
@Service
public class GwMapingConfigService {


    @Autowired
    private Configs configs;

    /**
     * 获取配置信息
     *
     * @param bankCode
     * @param transCode
     * @return
     */
    public GatewayConfig.FundGwMappingConfig getConfig(String bankCode, TransCodeEnum transCode) {
        Map<String, GatewayConfig.FundGwMappingConfig> fundGwMapping = configs.getFundGwMappingConfigMap();
        if (MapUtils.isEmpty(fundGwMapping)) {
            log.warn("网关请求参数:{},{},找不到对应的gw映射", bankCode, transCode);
            throw new CjjServerException(ErrorResponse.SYSTEM_ERROR_CODE,
                    String.format("网关请求参数:%s,%s,找不到对应的gw映射", bankCode, transCode));
        }
        GatewayConfig.FundGwMappingConfig fundGwConfig = fundGwMapping.get(bankCode + CommonConstant.KEY_JOIN + transCode.name());
        return fundGwConfig;

    }

    /**
     * 获取原始业务码
     *
     * @param appId
     * @param interfaceId
     * @return
     */
    public Tuple<String, TransCodeEnum> getOrigTransInfo(String appId, String interfaceId) {
        try {
            Map<String, GatewayConfig.FundGwMappingConfig> gwMappings = configs.getFundGwMappingConfigMap();
            Map<GatewayConfig.FundGwMappingConfig, Map.Entry<String, GatewayConfig.FundGwMappingConfig>> maps = Maps.uniqueIndex(gwMappings.entrySet(),
                    entry -> entry.getValue());
            GatewayConfig.FundGwMappingConfig config = GatewayConfig.FundGwMappingConfig.builder()
                    .appId(appId).interfaceId(interfaceId).build();
            // 获取原始key值并转换为bank和TransCodeEnum
            String rawStr = Optional.ofNullable(maps.get(config))
                    .orElseThrow(() -> new CjjServerException(ErrorResponse.CALLBACK_MISS_ERROR_CODE, ErrorResponse.CALLBACK_MISS_ERROR_MSG))
                    .getKey();
            String[] strArr = rawStr.split(CommonConstant.KEY_JOIN, 1);
            TransCodeEnum transCode = TransCodeEnum.valueOf(strArr[1]);
            return new Tuple<>(strArr[0], transCode);
        } catch (Exception e) {
            log.warn("获取回调原始信息失败", e);
            throw new CjjServerException(ErrorResponse.CALLBACK_MISS_ERROR_CODE, ErrorResponse.CALLBACK_MISS_ERROR_MSG);
        }
    }
}
