package cn.caijiajia.accountingoperation.service;

import cn.caijiajia.accountingconfig.workshop.AccountBillClient;
import cn.caijiajia.accountingconfig.workshop.constant.ModuleTypeEnum;
import cn.caijiajia.accountingconfig.workshop.req.DimensionConfigInfoReq;
import cn.caijiajia.accountingoperation.common.constants.Constants;
import cn.caijiajia.assemble.element.domainobj.accountingconfig.CalFeeConfigElementObject;
import cn.caijiajia.assemble.element.domainobj.accountingconfig.CommonRuleElementObject;
import cn.caijiajia.assemble.element.domainobj.accountingconfig.ConfigBoElementObject;
import cn.caijiajia.assemble.element.domainobj.accountingconfig.MulRefundConfigElementObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * 账单工场配置查询服务
 *
 * @author maxinyu
 * @date 2023-07-07 15:37
 */
@Service
public class AccountBillWorkShopService {

    @Autowired
    private AccountBillClient accountBillClient;

    private static final DimensionConfigInfoReq COMMON_RULE_REQ = DimensionConfigInfoReq.builder()
            .assetId(Constants.DEFAULT_DIMENSION_VAL)
            .channelGroup(Constants.DEFAULT_DIMENSION_VAL)
            .productCd(Constants.DEFAULT_DIMENSION_VAL)
            .moduleKey(ModuleTypeEnum.COMMON_RULE_CONFIG)
            .build();

    /**
     * 获取公共配置
     */
    public CommonRuleElementObject queryCommonRule() {
        ConfigBoElementObject configBo = accountBillClient.queryDimensionConfigInfoNewRes(COMMON_RULE_REQ);
        return Optional.ofNullable(configBo).map(ConfigBoElementObject::getCommonRule).orElse(null);
    }

    /**
     * 获取费用计算配置
     */
    public CalFeeConfigElementObject getCalFeeConfig() {
        ConfigBoElementObject configBo = accountBillClient.queryDimensionConfigInfoNewRes(COMMON_RULE_REQ);
        return Optional.ofNullable(configBo).map(ConfigBoElementObject::getCalFeeConfig).orElse(null);
    }

    /**
     * 获取最小退款限额
     */
    public Integer getMinRefundLimit() {
        CalFeeConfigElementObject calFeeConfig = getCalFeeConfig();
        return Optional.ofNullable(calFeeConfig)
                .map(CalFeeConfigElementObject::getMulRefundConfig)
                .map(MulRefundConfigElementObject::getMinRefundLimit)
                .map(BigDecimal::intValue)
                .orElse(0);
    }
}
