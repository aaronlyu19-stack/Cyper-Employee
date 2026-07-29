package cn.caijiajia.fundcore.service.gateway.fundgw.factory.impl;

import cn.caijiajia.fundcore.bo.fundgw.FundGwBo;
import cn.caijiajia.fundcore.bo.fundgw.FundGwConfigBo;
import cn.caijiajia.fundcore.service.gateway.fundgw.factory.AbsFundGwMatchFundGwConfigHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 默认的资金网关配置匹配服务类，继承自 AbsFundGwMatchFundGwConfigHandler 抽象类，
 * 用于获取默认的资金网关配置信息。
 *
 * @author 黄士民
 * @date 2025/6/7 10:26
 */
@Slf4j
@Service
public class DefaultMatchFundGwConfigService extends AbsFundGwMatchFundGwConfigHandler {

    /**
     * 根据传入的资金网关业务对象获取匹配的资金网关配置。
     * 调用父类的 getFundGwConfig 方法，使用资金网关业务对象中的银行代码和业务类型进行配置查询。
     *
     * @param fundGwBo 资金网关业务对象，包含银行代码和业务类型等信息
     * @return 匹配的资金网关配置对象，如果配置缺失关键信息则可能返回 null
     */
    @Override
    public FundGwConfigBo getMatchFundGwConfig(FundGwBo fundGwBo) {
        return getFundGwConfig(fundGwBo.getBankCode(), fundGwBo.getBusinessType());
    }

    /**
     * 判断当前服务是否支持传入的资金网关业务对象。
     * 默认实现返回 false，表示该服务不支持任何资金网关业务对象。
     *
     * @param fundGwBo 资金网关业务对象
     * @return 固定返回 false
     */
    @Override
    public boolean support(FundGwBo fundGwBo) {
        return false;
    }
}