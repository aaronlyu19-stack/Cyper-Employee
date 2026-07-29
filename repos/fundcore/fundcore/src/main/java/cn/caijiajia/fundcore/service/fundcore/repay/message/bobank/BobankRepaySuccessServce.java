package cn.caijiajia.fundcore.service.fundcore.repay.message.bobank;

import cn.caijiajia.bankgateway.common.bo.RepaySuccessInfo;
import cn.caijiajia.bankgateway.common.constant.RepayChannelEnum;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.constant.TranType;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.repay.message.AbstractRepaySuccessService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 蓝海还款
 *
 * @author GengZhuozhuo
 * @date 2019-09-26
 */
@Slf4j
@Service
@SupportBank(BankEnum.BOBANK)
public class BobankRepaySuccessServce extends AbstractRepaySuccessService {

    @Autowired
    private StagePlanService stagePlanService;

    /**
     * 订单结清后续处理
     *
     * @param repaySuccessInfo
     * @param order
     */
    @Override
    protected void doAfterOrderPayOff(RepaySuccessInfo repaySuccessInfo, StageOrder order) {
        // 提前结清场景推信息流

        log.info("蓝海结清消息参数:{}", JSONObject.toJSONString(repaySuccessInfo));

        //获取订单所有的分期计划
        List<StagePlan> stagePlans = stagePlanService.getStagePlanByStageOrderNo(repaySuccessInfo.getOrderNo());
        //过滤出所有资方状态是lending的
        List<StagePlan> stagePlanList = stagePlans.stream()
                .filter(stagePlan -> stagePlan.getFundStatus().equals(StagePlanStatusEnum.LENDING.toString()))
                .collect(Collectors.toList());
        Iterator<StagePlan> iterator = stagePlanList.iterator();
        //如果有还呗的状态是payoff的，但是资方状态是lending的，并且还呗的还款时间是在还款日之后的就去除（排除还款日、逾期、代偿分期）
        while (iterator.hasNext()) {
            StagePlan stagePlan = iterator.next();
            Date repayDate = stagePlan.getRepayDate();
            String hbStatus = stagePlan.getHbStatus();
            String fundStatus = stagePlan.getFundStatus();
            if (hbStatus.equals(StagePlanStatusEnum.PAY_OFF.name())
                    && fundStatus.equals(StagePlanStatusEnum.LENDING.name())
                    && DateUtils.compareDate(repayDate, stagePlan.getHbRepaidTime()) <= 0) {
                iterator.remove();
            }
        }

        log.info("Bobank will early settle orderInfo={}", JSONObject.toJSONString(stagePlanList));

        if (stagePlanList.size() > 0) {
            createRepayTransLog(stagePlanList, repaySuccessInfo);
            String bizSerial = order.getStageOrderNo() + "_earlySettle";
            createRepayBizFlowTask(repaySuccessInfo, stagePlanList, bizSerial);
        }

    }

    /**
     * 中信创建提前结清transLog
     *
     * @param stagePlanList
     * @param repaySuccessInfo
     */
    private void createRepayTransLog(List<StagePlan> stagePlanList, RepaySuccessInfo repaySuccessInfo) {
        List<Integer> integerList = stagePlanList.stream().map(StagePlan::getStageNo).collect(Collectors.toList());
        TransLog settleLog = new TransLog();
        settleLog.setTransSerial(UUID.randomUUID().toString());
        settleLog.setBizSerial(stagePlanList.get(0).getStageOrderNo() + "_earlySettle");
        settleLog.setUid(repaySuccessInfo.getUid());
        settleLog.setStageOrderNo(stagePlanList.get(0).getStageOrderNo());
        settleLog.setBeginStage(Collections.min(integerList));
        settleLog.setEndStage(Collections.max(integerList));
        settleLog.setTransType(TranType.REPAY.toString());
        settleLog.setSubTransType(repaySuccessInfo.getBank().name() + "_" + TranType.REPAY.toString());
        settleLog.setResult(TransResultStatus.UNKNOWN.toString());
        settleLog.setBank(repaySuccessInfo.getBank().name());
        settleLog.setDeductChannel(RepayChannelEnum.PAYMENT.toString());
        log.info("蓝海提前结清transLog:{}", JSONObject.toJSONString(settleLog));
        this.transLogService.insertSelective(settleLog);
    }
}
