package cn.caijiajia.repayfront.configuration.impl;

import cn.caijiajia.accountingconfig.workshop.AccountBillClient;
import cn.caijiajia.accountingconfig.workshop.constant.ModuleTypeEnum;
import cn.caijiajia.accountingconfig.workshop.req.DimensionConfigInfoReq;
import cn.caijiajia.assemble.element.domainobj.accountingconfig.ConfigBoElementObject;
import cn.caijiajia.assemble.element.domainobj.accountingconfig.RepayRuleElementObject;
import cn.caijiajia.assemble.element.domainobj.accountingconfig.RepayRuleOnlineElementObject;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayfront.configuration.IAccountingConfigGather;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 账务车间配置获取实现类
 * <p>
 * 该类负责从账务车间系统中获取还款规则相关配置信息,包括线上还款规则和通用还款规则。
 * 通过维度信息(资产方ID、产品编码、渠道组、还款方式)查询对应的配置数据。
 * </p>
 *
 * @author wangtaotao
 * @date 2024/4/25
 */
@Slf4j
@Service
public class AccountingConfigGatherImpl implements IAccountingConfigGather {

    @Autowired
    private AccountBillClient accountBillClient;

    /**
     * 获取线上还款规则配置
     * <p>
     * 根据资产方、产品、渠道组和还款方式等维度信息，从账务车间系统中查询线上还款规则配置。
     * </p>
     *
     * @param assetId      资产方ID
     * @param productCd    产品编码
     * @param channelGroup 渠道组
     * @param repayWay     还款方式
     * @return 线上还款规则配置对象，查询不到时返回null
     */
    @Override
    public RepayRuleOnlineElementObject getRepayRuleOnline(String assetId, String productCd, String channelGroup, RepayWay repayWay) {
        log.debug("assetid {} productCd {} channelGroup {} repayWay {} getRepayRule from accountingconfig", assetId, productCd, channelGroup, repayWay.name());
        final DimensionConfigInfoReq dimensionConfigInfoReq = DimensionConfigInfoReq.builder()
                .assetId(assetId)
                .productCd(productCd)
                .channelGroup(channelGroup)
                .moduleKey(ModuleTypeEnum.REPAY_RULE_ONLINE_CONFIG).build();
        final ConfigBoElementObject configBoElementObject = accountBillClient.queryDimensionConfigInfoNewRes(dimensionConfigInfoReq);
        if (configBoElementObject != null) {
            return configBoElementObject.getRepayRuleOnline();
        }
        return null;
    }

    /**
     * 获取还款规则配置
     * <p>
     * 根据资产方、产品、渠道组和还款方式等维度信息，从账务车间系统中查询还款规则配置。
     * </p>
     *
     * @param assetId      资产方ID
     * @param productCd    产品编码
     * @param channelGroup 渠道组
     * @param repayWay     还款方式
     * @return 还款规则配置对象，查询不到时返回null
     */
    @Override
    public RepayRuleElementObject getRepayRule(String assetId, String productCd, String channelGroup, RepayWay repayWay) {
        log.debug("assetid {} productCd {} channelGroup {} repayWay {} getRepayRule from accountingconfig", assetId, productCd, channelGroup, repayWay.name());
        final DimensionConfigInfoReq dimensionConfigInfoReq = DimensionConfigInfoReq.builder()
                .assetId(assetId)
                .productCd(productCd)
                .channelGroup(channelGroup)
                .moduleKey(ModuleTypeEnum.REPAY_RULE_CONFIG).build();
        final ConfigBoElementObject configBoElementObject = accountBillClient.queryDimensionConfigInfoNewRes(dimensionConfigInfoReq);
        if (configBoElementObject != null) {
            return configBoElementObject.getRepayRule();
        }
        return null;
    }
}
