package cn.caijiajia.feecalculator.service.configs.workshop;

import cn.caijiajia.accountingconfig.workshop.AccountBillClient;
import cn.caijiajia.accountingconfig.workshop.constant.ModuleTypeEnum;
import cn.caijiajia.accountingconfig.workshop.req.DimensionConfigInfoReq;
import cn.caijiajia.assemble.element.domainobj.accountingconfig.CalFeeConfigElementObject;
import cn.caijiajia.assemble.element.domainobj.accountingconfig.CommonRuleElementObject;
import cn.caijiajia.assemble.element.domainobj.accountingconfig.ConfigBoElementObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 账务车间配置读取类
 * @author 1+7
 * @date 2024/1/11 下午5:53
 */
@Component
public class AccountBillClientProxy {

    @Autowired
    private AccountBillClient accountBillClient;

    /**
     * 算费配置读取
     * @param assetId
     * @param productCd
     * @param channelGroup
     * @return
     */
    public CalFeeConfigElementObject getCalFeeConfig(String assetId,String productCd,String channelGroup) {
        DimensionConfigInfoReq dimensionConfigInfoReq = DimensionConfigInfoReq.builder()
                .assetId(assetId)
                .productCd(productCd)
                .channelGroup(channelGroup)
                .moduleKey(ModuleTypeEnum.CAL_FEE_CONFIG)
                .build();
        ConfigBoElementObject configBoElementObject = accountBillClient.queryDimensionConfigInfoNewRes(dimensionConfigInfoReq);
        return configBoElementObject != null ? configBoElementObject.getCalFeeConfig() : null;
    }

    /**
     * 通用配置读取
     * @param assetId
     * @param productCd
     * @param channelGroup
     * @return
     */
    public CommonRuleElementObject getCommonRule(String assetId, String productCd, String channelGroup) {
        // 账务车间配置
        DimensionConfigInfoReq dimensionConfigInfoReq = DimensionConfigInfoReq.builder()
                .assetId(assetId)
                .productCd(productCd)
                .channelGroup(channelGroup)
                .moduleKey(ModuleTypeEnum.COMMON_RULE_CONFIG)
                .build();
        ConfigBoElementObject configBoElementObject = accountBillClient.queryDimensionConfigInfoNewRes(dimensionConfigInfoReq);
        return configBoElementObject != null ? configBoElementObject.getCommonRule() : null;
    }
}
