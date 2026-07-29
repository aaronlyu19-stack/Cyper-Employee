package cn.caijiajia.channelcoreapi.integration.fundcore;

import cn.caijiajia.channelcoreapi.domain.access.AccessBO;
import cn.caijiajia.channelcoreapi.domain.fundcore.BankAccessBO;
import cn.caijiajia.channelcoreapi.domain.fundcore.OrderSettleCertApplyBO;
import cn.caijiajia.channelcoreapi.domain.fundcore.OrderSettleCertApplyResultBO;
import cn.caijiajia.channelcoreapi.integration.IDelegator;

/**
 * <pre>
 * 调用资金应用相关接口委托类
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/12/25
 */
public interface IFundCoreDelegator extends IDelegator {

    /**
     * 轻资产撞库
     *
     * @param bank     资方
     * @param accessBO 撞库请求参数
     * @return 轻资产撞库结果
     */
    BankAccessBO lightAccess(String bank, AccessBO accessBO);

    /**
     * 结清证明申请
     *
     * @param orderSettleCertApplyBO 结清证明申请参数
     * @return 结清证明申请结果
     */
    OrderSettleCertApplyResultBO applySettleCert(OrderSettleCertApplyBO orderSettleCertApplyBO);

    /**
     * 结清证明查询
     *
     * @param orderSettleCertApplyBO 结清证明查询参数
     * @return 结清证明查询结果
     */
    OrderSettleCertApplyResultBO querySettleCert(OrderSettleCertApplyBO orderSettleCertApplyBO);
}
