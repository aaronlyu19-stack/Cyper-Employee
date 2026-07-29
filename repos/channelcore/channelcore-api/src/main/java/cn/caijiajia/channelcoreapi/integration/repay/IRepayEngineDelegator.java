package cn.caijiajia.channelcoreapi.integration.repay;

import java.util.List;

import cn.caijiajia.channelcoreapi.domain.card.CardBO;
import cn.caijiajia.channelcoreapi.domain.loan.StageOrderBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayApplyResultBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayMultipleSubmitBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayQueryResultBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepaySubmitBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayTrialOrderBO;
import cn.caijiajia.channelcoreapi.integration.IDelegator;

/**
 * 还款引擎接口类
 *
 * @author: wuqingwu
 * @create: 2025/02/14 14:48
 */
public interface IRepayEngineDelegator extends IDelegator {

    /**
     * 还款试算
     *
     * @param bizSerial    业务流水号
     * @param stageOrderBO 还款订单
     * @param stages       还款期数
     * @return RepayTrialOrderBO
     */
    RepayTrialOrderBO repayTrial(String bizSerial, StageOrderBO stageOrderBO, List<Integer> stages);

    /**
     * 还款提交
     *
     * @param repaySubmitBO     还款提交信息
     * @param repayTrialOrderBO 还款试算信息
     * @param cardBO            卡信息
     * @return RepayApplyResultBO
     */
    RepayApplyResultBO repaySubmit(RepaySubmitBO repaySubmitBO, RepayTrialOrderBO repayTrialOrderBO, CardBO cardBO);

    /**
     * 还款结果查询
     *
     * @param repaySerial 还款流水号
     * @return 还款结果
     */
    RepayQueryResultBO queryApplyResult(String repaySerial);
    
    /**
     * 同步还款提交
     * 1、恢复额度
     * @param repayMultipleSubmitBO 还款对象
     * @return 还款结果对象
     */
    RepayApplyResultBO synApplySubmit(RepayMultipleSubmitBO repayMultipleSubmitBO);
}
