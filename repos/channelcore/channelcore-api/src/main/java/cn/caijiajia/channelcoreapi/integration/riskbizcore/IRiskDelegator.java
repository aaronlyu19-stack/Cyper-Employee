package cn.caijiajia.channelcoreapi.integration.riskbizcore;

import cn.caijiajia.channelcoreapi.domain.access.AccessBO;
import cn.caijiajia.channelcoreapi.domain.riskaccount.AccountAdjustBO;
import cn.caijiajia.channelcoreapi.domain.riskbizcore.RiskAccessBO;
import cn.caijiajia.channelcoreapi.domain.riskbizcore.RiskAccountAdjustBO;
import cn.caijiajia.channelcoreapi.domain.riskbizcore.RiskRealNameBO;
import cn.caijiajia.channelcoreapi.domain.riskbizcore.RiskRealNameResultBO;
import cn.caijiajia.channelcoreapi.integration.IDelegator;

import java.util.List;

/**
 * 风险相关接口委托
 *
 * @author wangtaotao
 */
public interface IRiskDelegator extends IDelegator {

    /**
     * 准入撞库
     *
     * @param accessBO 撞库对象
     * @return RiskAccessBO
     */
    RiskAccessBO auditApiAccess(AccessBO accessBO);

    /**
     * 风险支持借款期数
     *
     * @param uid     用户id
     * @param channel 渠道
     * @return 支持期数
     */
    List<Integer> riskAvailablePeriod(String uid, String channel);

    /**
     * 账户调整申请
     *
     * @param accountAdjustBO 额度变更详情
     * @return 账户调整结果
     */
    RiskAccountAdjustBO accountAdjust(AccountAdjustBO accountAdjustBO);

    /**
     * 风险实名认证
     *
     * @param realNameBO 实名认证对象
     * @return 实名认证结果
     */
    default RiskRealNameResultBO realName(RiskRealNameBO realNameBO) {
        throw new UnsupportedOperationException();
    }
}
