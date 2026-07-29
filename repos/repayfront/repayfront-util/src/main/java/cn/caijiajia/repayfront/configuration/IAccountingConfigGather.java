package cn.caijiajia.repayfront.configuration;

import cn.caijiajia.assemble.element.domainobj.accountingconfig.RepayRuleElementObject;
import cn.caijiajia.assemble.element.domainobj.accountingconfig.RepayRuleOnlineElementObject;
import cn.caijiajia.repayengine.common.enums.RepayWay;

/**
 * <pre>
 * 账务车间配置
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/4/13
 */
public interface IAccountingConfigGather {

    /**
     * 账务车间-线上还款规则配置
     *
     * @param assetId      资金包
     * @param productCd    产品
     * @param channelGroup 资产包
     * @param repayWay     还款方式
     * @return 线上还款配置
     */
    RepayRuleOnlineElementObject getRepayRuleOnline(String assetId, String productCd, String channelGroup, RepayWay repayWay);

    /**
     * 账务车间-人工&线下还款规则配置
     *
     * @param assetId      资金包
     * @param productCd    产品
     * @param channelGroup 资产包
     * @param repayWay     还款方式
     * @return 人工&线下还款配置
     */
    RepayRuleElementObject getRepayRule(String assetId, String productCd, String channelGroup, RepayWay repayWay);
}
