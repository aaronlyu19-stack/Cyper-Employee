package cn.caijiajia.fundcore.service.gateway.fundgw.factory;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.fundgw.FundGwConfigBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.gateway.fundgw.AssetInfoThreadLocal;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;
import java.util.Optional;

/**
 * 抽象资金网关匹配配置处理器，实现了 IFundGwMatchFundGwConfigHandlerFactory 接口，
 * 提供了获取资金网关配置的通用方法，具体的支持判断逻辑由子类实现。
 *
 * @author 黄士民
 * @date 2025/6/7 10:52
 */
@Slf4j
public abstract class AbsFundGwMatchFundGwConfigHandler implements IFundGwMatchFundGwConfigHandlerFactory {

    @Autowired
    protected Configs config;

    /**
     * gw配置key连接符，用于拼接配置的键
     */
    protected static final String KEY_JOIN = "_";

    /**
     * 根据银行代码和业务类型读取资金网关配置信息。
     * 优先尝试获取与当前线程资产包 ID 对应的配置，若不存在则使用通用配置。
     *
     * @param bankCode 银行代码
     * @param businessType 业务类型枚举
     * @return 资金网关配置业务对象，如果配置缺失关键信息则返回 null
     */
    protected FundGwConfigBo getFundGwConfig(String bankCode, TransCodeEnum businessType) {
        // 根据银行代码和业务类型获取资金网关配置的 JSON 对象
        JSONObject fundGwConfig = getFundGwConfigByKey(bankCode, businessType);
        // 从线程本地变量中获取资产包 ID
        String assetIdByThreadLocal = AssetInfoThreadLocal.getAssetIdThreadLocal();
        // 若资产包 ID 不为空，则尝试获取对应资产包的配置
        JSONObject assetFundGwConfig = Strings.isNullOrEmpty(assetIdByThreadLocal) ? null : fundGwConfig.getJSONObject(assetIdByThreadLocal);
        if (assetFundGwConfig != null) {
            // 存在资产包对应配置，将其转换为业务对象
            return convertToFundGwConfigBo(assetFundGwConfig);
        } else {
            // 不存在资产包对应配置，使用通用配置转换为业务对象
            return convertToFundGwConfigBo(fundGwConfig);
        }
    }

    /**
     * 根据银行代码、资产包 ID 和业务类型获取资金网关配置信息。
     *
     * @param bankCode 银行代码
     * @param assetId 资产包 ID
     * @param businessType 业务类型枚举
     * @return 资金网关配置业务对象，如果配置缺失关键信息则返回 null
     * @throws  当资产包 ID 为空或配置为空时抛出异常
     */
    protected FundGwConfigBo getFundGwConfigByBankAndAssetId(String bankCode, String assetId, TransCodeEnum businessType) {
        // 检查资产包 ID 是否为空，若为空则抛出异常
        if (Strings.isNullOrEmpty(assetId)) {
            throw new CjjClientException(ErrorResponse.SYSTEM_ERROR_CODE, "资产包id为空");
        }
        // 获取资金网关配置映射
        Map<String, String> fundGwMapping = getFundGwConfig();
        // 拼接配置的键
        String fundGwKey = bankCode + KEY_JOIN + assetId + KEY_JOIN + businessType.name();
        // 根据键获取配置的 JSON 对象
        JSONObject fundGwConfig = JSON.parseObject(fundGwMapping.get(fundGwKey));
        // 将 JSON 对象转换为业务对象
        return convertToFundGwConfigBo(fundGwConfig);
    }

    /**
     * 将 JSON 对象转换为资金网关配置业务对象。
     * 若配置缺失接口 ID 或应用 ID，则记录警告日志并返回 null。
     *
     * @param fundGwConfig 资金网关配置的 JSON 对象
     * @return 资金网关配置业务对象，如果配置缺失关键信息则返回 null
     */
    private FundGwConfigBo convertToFundGwConfigBo(JSONObject fundGwConfig) {
        // 将 JSON 对象转换为业务对象
        FundGwConfigBo fundGwConfigBo = JSONObject.parseObject(fundGwConfig.toJSONString(), FundGwConfigBo.class);
        // 检查接口 ID 和应用 ID 是否为空
        if (Strings.isNullOrEmpty(fundGwConfigBo.getInterfaceId()) || Strings.isNullOrEmpty(fundGwConfigBo.getAppId())) {
            log.warn("网关请求参数, gw配置参数为空");
            return null;
        }
        return fundGwConfigBo;
    }

    /**
     * 根据银行代码和业务类型获取资金网关配置的 JSON 对象。
     *
     * @param bankCode 银行代码
     * @param businessType 业务类型枚举
     * @return 资金网关配置的 JSON 对象
     * @throws  当配置为空时抛出异常
     */
    private JSONObject getFundGwConfigByKey(String bankCode, TransCodeEnum businessType) {
        // 获取资金网关配置映射
        Map<String, String> fundGwMapping = getFundGwConfig();
        // 根据拼接的键获取配置的 JSON 对象
        return JSON.parseObject(fundGwMapping.get(bankCode + KEY_JOIN + businessType.name()));
    }

    /**
     * 获取资金网关配置映射。
     * 若配置为空，则抛出异常。
     *
     * @return 资金网关配置映射
     * @throws  当配置为空时抛出异常
     */
    private Map<String, String> getFundGwConfig() {
        // 从配置中获取资金网关配置映射
        Map<String, String> fundGwMapping = config.getFundGwMapping();
        // 若配置映射为空，则抛出异常
        return Optional.ofNullable(fundGwMapping).orElseThrow(() -> new CjjClientException(ErrorResponse.SYSTEM_ERROR_CODE, "gw配置参数为空"));
    }
}
