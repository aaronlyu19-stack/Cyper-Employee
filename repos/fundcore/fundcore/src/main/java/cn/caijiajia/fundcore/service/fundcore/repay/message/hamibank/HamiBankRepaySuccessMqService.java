package cn.caijiajia.fundcore.service.fundcore.repay.message.hamibank;

import cn.caijiajia.bankgateway.common.bo.RepaySuccessInfo;
import cn.caijiajia.bankgateway.common.constant.RepayChannelEnum;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.constant.TranType;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.configuration.Configs;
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
import org.apache.commons.collections.CollectionUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Created by huangshimin on 2020-02-24.
 */
@Slf4j
@Service
@SupportBank(BankEnum.HAMIBANK)
public class HamiBankRepaySuccessMqService extends AbstractRepaySuccessService {

    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private Configs configs;

    /**
     * 复写订单结清
     *
     * @param repaySuccessInfo
     * @param order
     */
    @Override
    protected void doAfterOrderPayOff(RepaySuccessInfo repaySuccessInfo, StageOrder order) {
        log.info("哈密结清消息参数:{}", JSONObject.toJSONString(repaySuccessInfo));
        //获取订单所有的分期计划
        List<StagePlan> stagePlans = stagePlanService.getStagePlanByStageOrderNo(order.getStageOrderNo());
        //过滤出所有资方状态是lending的
        List<StagePlan> stagePlanList = stagePlans.stream().filter(stagePlan -> stagePlan.getFundStatus().equals(StagePlanStatusEnum.LENDING.toString())).sorted(Comparator.comparing(StagePlan::getStageNo)).collect(Collectors.toList());
        Iterator<StagePlan> iterator = stagePlanList.iterator();
        //如果有还呗的状态是payoff的，但是资方状态是lending的，并且还呗的还款时间是在还款日之后的。就去除。可能是宽限期内还款，要等文件推过去后，再推
        JSONObject darknessTime = configs.getFundDarkness().getJSONObject(repaySuccessInfo.getBank().name());
        Integer beginHour = darknessTime.getJSONObject("begin").getInteger("hour");
        Integer endHour = darknessTime.getJSONObject("end").getInteger("hour");
        Integer beginMinute = darknessTime.getJSONObject("begin").getInteger("minute");
        DateTime now = new DateTime();
        while (iterator.hasNext()) {
            StagePlan stagePlan = iterator.next();
            Date repayDate = stagePlan.getRepayDate();
            String hbStatus = stagePlan.getHbStatus();
            DateTime firstHbRePayTime = new DateTime(stagePlan.getHbRepaidTime()).plusDays(1).withTimeAtStartOfDay();
            DateTime firstRepayDay = new DateTime(stagePlan.getRepayDate()).withTimeAtStartOfDay();
            String fundStatus = stagePlan.getFundStatus();
            if (hbStatus.equals(StagePlanStatusEnum.PAY_OFF.name())
                    && fundStatus.equals(StagePlanStatusEnum.LENDING.name())
                    //还款时间在还款日后，就是宽限期还款，需要移除这笔
                    && DateUtils.compareDate(repayDate, stagePlan.getHbRepaidTime()) < 0) {
                iterator.remove();
                //如果有分期已经生成文件了，就排除这期
            } else if (stagePlan.getFundRepaidTime() != null || stagePlan.getActualAmount() != null) {
                iterator.remove();
                //判断当前时间是否在黑暗期
                //判断结清的首期，是否是在还款日的黑暗期做的结清
                //是的话，那第二天推结清就会包括了逾期的期次，剔除首期
            } else if (now.getHourOfDay() > beginHour || (now.getHourOfDay() == beginHour && now.getMinuteOfHour() >= beginMinute) || now.getHourOfDay() < endHour) {
                if (DateUtils.compareDate(firstRepayDay.toDate(), firstHbRePayTime.toDate()) < 0) {
                    iterator.remove();
                }
            } else if (now.getHourOfDay() > 20 && DateUtils.compareDate(stagePlan.getHbRepaidTime(), repayDate) == 0) {
                iterator.remove();
            }
        }

        //判断如果是最后一期，单期还款，用户还款时间是否在应还日之前，否则直接返回
        if (stagePlanList.size() == 1
                && stagePlanList.get(0).getStageNo().equals(order.getTotalStage())
                && DateUtils.compareDate(stagePlanList.get(0).getRepayDate(), stagePlanList.get(0).getHbRepaidTime()) <= 0) {
            return;
        }



        if (CollectionUtils.isNotEmpty(stagePlanList)) {
            createRepayTransLog(stagePlanList, repaySuccessInfo);
            String bizSerial = order.getStageOrderNo() + "_earlySettle";
            createRepayBizFlowTask(repaySuccessInfo, stagePlanList, bizSerial);
        }
    }

    /**
     * 哈密创建提前结清transLog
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
        this.transLogService.insertSelective(settleLog);
    }
}
