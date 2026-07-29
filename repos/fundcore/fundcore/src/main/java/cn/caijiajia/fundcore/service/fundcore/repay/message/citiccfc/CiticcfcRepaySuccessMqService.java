package cn.caijiajia.fundcore.service.fundcore.repay.message.citiccfc;

import cn.caijiajia.bankgateway.common.bo.RepaySuccessInfo;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.repay.message.AbstractRepaySuccessService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;

import static cn.caijiajia.fundcore.constant.AssetIdConstant.*;
import static java.util.stream.Collectors.toList;

/**
 * 中信信托还款成功处理
 *
 * @Author wangjingyuan
 * @Date 2019-08-20 15:37
 * @Version 1.0
 **/
@Slf4j
@Service
@SupportBank(BankEnum.CITICCFC)
public class CiticcfcRepaySuccessMqService extends AbstractRepaySuccessService {

    public static final String NOTIFY_SUFFIX = "_notify";

    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private Configs configs;
    @Autowired
    private TransLogService transLogService;

    /**
     * 复写订单结清
     *
     * @param repaySuccessInfo
     * @param order
     */
    @Override
    protected void doAfterOrderPayOff(RepaySuccessInfo repaySuccessInfo, StageOrder order) {
        log.info("中信结清消息参数:{}", JSONObject.toJSONString(repaySuccessInfo));
        if (CITICCFC_APICHANNEL.equals(order.getAssetId())
                || AssetIdMap.containsKey(order.getAssetId())) {
            return;
        }
        //获取订单所有的分期计划
        List<StagePlan> stagePlans = stagePlanService.getStagePlanByStageOrderNo(order.getStageOrderNo());
        //过滤出所有资方状态是lending的
        List<StagePlan> stagePlanList = stagePlans.stream().filter(stagePlan -> stagePlan.getFundStatus().equals(StagePlanStatusEnum.LENDING.toString())).collect(toList());
        Iterator<StagePlan> iterator = stagePlanList.iterator();
        //如果有还呗的状态是payoff的，但是资方状态是lending的，并且还呗的还款时间是在还款日之后的。就去除
        JSONObject darknessTime = configs.getFundDarkness().getJSONObject(repaySuccessInfo.getBank().name());
        Integer beginHour = darknessTime.getJSONObject("begin").getInteger("hour");
        Integer beginMinute = darknessTime.getJSONObject("begin").getInteger("minute");
        DateTime now = new DateTime();
        Date repayTimePlus1d = new DateTime(repaySuccessInfo.getRepayTime()).plusDays(1).toDate();
        while (iterator.hasNext()) {
            StagePlan stagePlan = iterator.next();
            Date repayDate = stagePlan.getRepayDate();
            String hbStatus = stagePlan.getHbStatus();
            String fundStatus = stagePlan.getFundStatus();
            DateTime hbRepayTime = new DateTime(stagePlan.getHbRepaidTime());
            if (hbStatus.equals(StagePlanStatusEnum.PAY_OFF.name())
                    && fundStatus.equals(StagePlanStatusEnum.LENDING.name())
                    && DateUtils.compareDate(repayDate, stagePlan.getHbRepaidTime()) <= 0) {
                iterator.remove();
                // 在黑暗期还款，并且第二天是还款日，或者是代偿的。去除
            } else if (now.getHourOfDay() > beginHour || (now.getHourOfDay() == beginHour && now.getMinuteOfHour() >= beginMinute)) {
                Date repayDate1 = stagePlan.getRepayDate();
                Date toDate = hbRepayTime.plusDays(1).toDate();
                if (DateUtils.compareDate(toDate, repayDate1) >= 0 || DateUtils.compareDate(repayDate, repayTimePlus1d) == 0) {
                    iterator.remove();
                }
                // 如果在还款日前一天21点之后还款，就不推送了，等还款日中信的批扣文件，防止在黑暗期没有处理完成，业务流卡着
            } else if (now.getHourOfDay() > 20 && DateUtils.compareDate(hbRepayTime.plusDays(1).toDate(), repayDate) == 0) {
                iterator.remove();
                // 如果还款时间等于任何一期的还款日。去除当期。因为在还款日不能在中信的文件出来之前推送结清信息流。
                // 如果第二期还款日为：20200810，第三期：20200910。客户在20200801还了第二期。在0810还了第三期。会导致第二期无法按文件推送。去除第二期
            } else if (DateUtils.compareDate(repayDate, repaySuccessInfo.getRepayTime()) == 0 || DateUtils.compareDate(repayDate, repayTimePlus1d) == 0) {
                iterator.remove();
            }
        }

        if (CollectionUtils.isNotEmpty(stagePlanList)) {
            String bizSerial = createRepayTransLog(stagePlanList, repaySuccessInfo);
            createRepayBizFlowTask(repaySuccessInfo, stagePlanList, bizSerial);
        }
    }

    /**
     * 中信创建提前结清transLog
     *
     * @param stagePlanList
     * @param repaySuccessInfo
     */
    private String createRepayTransLog(List<StagePlan> stagePlanList, RepaySuccessInfo repaySuccessInfo) {
        return createRepayTransLog(stagePlanList, repaySuccessInfo, "_earlySettle");
    }

    /**
     * 创建还款流水
     *
     * @param stagePlanList
     * @param repaySuccessInfo
     * @param suffix
     * @return
     */
    private String createRepayTransLog(List<StagePlan> stagePlanList, RepaySuccessInfo repaySuccessInfo, String suffix) {
        return transLogService.createRepayTransLog(stagePlanList, repaySuccessInfo, suffix);
    }

    /**
     * 执行还款计划结清后通知
     *
     * @param repaySuccessInfo
     */
    @Override
    protected void doAfterStagePlanPayOff(RepaySuccessInfo repaySuccessInfo) {
        BankEnum bank = repaySuccessInfo.getBank();
        String orderNo = repaySuccessInfo.getOrderNo();
        List<Integer> stageNos = repaySuccessInfo.getStageList();
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(orderNo);
        if (AssetIdMap.containsKey(order.getAssetId())) {
            List<StagePlan> stagePlans = stagePlanService.getStagePlans(orderNo, stageNos);
            stagePlans.stream()
                    .filter(plan -> !StagePlanStatusEnum.PAY_OFF.name().equals(plan.getFundStatus()) && verifyRepayDate(plan, bank.name()))
                    .forEach(plan -> {
                        if (!plan.getRepayDate().after(new DateTime().withTimeAtStartOfDay().toDate())) {
                            // 到期或逾期还款
                            ArrayList<StagePlan> stagePlanList = Lists.newArrayList(plan);
                            String bizSerial = createRepayTransLog(stagePlanList, repaySuccessInfo, NOTIFY_SUFFIX);
                            createRepayBizFlowTask(repaySuccessInfo, stagePlanList, bizSerial);
                        } else if (plan.getStageNo() == order.getTotalStage()) {
                            List<StagePlan> allPlans = stagePlanService.getStagePlanByStageOrderNo(orderNo);
                            List<StagePlan> stagePlansBeforeRepayDt = allPlans.stream()
                                    .filter(curPlan -> !StagePlanStatusEnum.PAY_OFF.name().equals(curPlan.getFundStatus())
                                            && curPlan.getRepayDate().after(new DateTime().withTimeAtStartOfDay().toDate()))
                                    .collect(toList());
                            // 最后一期的非到期还款，视为提前结清
                            String bizSerial = createRepayTransLog(stagePlansBeforeRepayDt, repaySuccessInfo, "_settle_notify");
                            createRepayBizFlowTask(repaySuccessInfo, stagePlansBeforeRepayDt, bizSerial);
                        }
                    });


        }
    }

    /**
     * 还款日后第四天就不要推送信息流了
     * @param stagePlan
     * @param bank
     * @return
     */
    private boolean verifyRepayDate(StagePlan stagePlan, String bank) {
        Integer compensateDay = configs.getFundcoreRepayGracePeriod().get(bank);
        //防止未打标，宽限期后还款的，直接pass
        Date repayEndDay = new DateTime(stagePlan.getRepayDate()).plusDays(compensateDay).toDate();
        return DateUtils.compareDate(new Date(), repayEndDay) <= 0;

    }
}
