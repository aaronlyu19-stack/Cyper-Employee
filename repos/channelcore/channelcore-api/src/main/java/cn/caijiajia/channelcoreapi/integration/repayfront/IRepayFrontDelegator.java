package cn.caijiajia.channelcoreapi.integration.repayfront;

import cn.caijiajia.channelcoreapi.domain.loan.StageOrderBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayCheckResultBO;
import cn.caijiajia.channelcoreapi.integration.IDelegator;

import java.util.List;

/**
 * 账务还款校验接口类
 *
 * @author wuqingwu
 * @create 2025/02/14 11:28
 */
public interface IRepayFrontDelegator extends IDelegator {

    /**
     * 还款校验
     *
     * @param bizSerial    业务流水号
     * @param stageOrderBO 订单信息
     * @param stages       还款期数
     * @return RepayCheckResultBO
     */
    RepayCheckResultBO repayCheck(String bizSerial, StageOrderBO stageOrderBO, List<Integer> stages);
}
