package cn.caijiajia.fundcore.dockingmigration.service;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigFundRepayRule;
import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigRepayConfig;
import cn.caijiajia.fundconfig.common.constant.HoldEnum;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.domain.RepayPlan;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.StandardBusinessTypeEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.service.FundConfigService;
import cn.caijiajia.fundcore.service.configmigration.ConfigurationService;
import cn.caijiajia.fundcore.service.fundcore.batch.FundStandardRepayPushService;
import cn.caijiajia.fundcore.service.fundcore.batch.LimitQueryService;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.credit.check.StandardGrayChecker;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author huangshimin
 * @date 2023/12/8
 */
@Slf4j
@Service
public class StandRepayAdvanceService extends LimitQueryService {

    @Autowired
    private RepayPlanService repayPlanService;
    @Autowired
    private ConfigurationService configurationService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private TransLogService transLogService;

    @Autowired
    private FundStandardRepayPushService fundStandardRepayPushService;

    @Autowired
    private StandardGrayChecker standardGrayChecker;

    @Autowired
    private FundConfigService fundConfigService;

    public void executeRepayAdvance(Date date) {
        execute0(date);
    }


    @Override
    public Integer getCount(Date date) {
        return repayPlanService.repayPlanAdvanceCount(date);
    }

    @Override
    public void handle(Date date, Integer begin, Integer limit) {
        List<RepayPlan> repayPlanAdvanceList = repayPlanService.getRepayPlanAdvanceList(date, begin, limit);
        Map<String, List<RepayPlan>> repayPlanByAssetId = repayPlanAdvanceList.stream().collect(Collectors.groupingBy(RepayPlan::getAssetId));
        List<RepayPlanItemBo> dueRepayPushPlan = new ArrayList<>();
        for (Map.Entry<String, List<RepayPlan>> entry : repayPlanByAssetId.entrySet()) {
            List<RepayPlan> repayPlanList = entry.getValue();
            grayPushIncome(repayPlanList, dueRepayPushPlan);

        }

        // 更改应推送日期
        dueRepayPushPlan.forEach(repayPlanService::updateRepayPlan);

    }

    /**
     * 之前的处理逻辑
     *
     * @param repayPlanList
     * @param dueRepayPushPlan
     */
    private void pushNormalIncome(List<RepayPlan> repayPlanList, List<RepayPlanItemBo> dueRepayPushPlan) {
        FundConfigRepayConfig repayConfig = configurationService.getRepayConfig(repayPlanList.get(0).getFund(), repayPlanList.get(0).getAssetId());
        repayPlanList.forEach(repayPlan -> {
            StageOrder stageOrder = stageOrderService.getStageOrderWithBLOBsByOrderNo(repayPlan.getStageOrderNo());
            TransLog transLog = transLogService.getLogByOrderNoAndStageNoRangeAndTransType(repayPlan.getStageOrderNo(), repayPlan.getStageNo(), TransType.INCOME.name());
            // 1.订单结清或者已经存在推送记录，就过滤不推送资方
            if (transLog != null && !TransResultStatus.FAILED.name().equals(transLog.getResult())) {
                return;
            }
            // 2.资方不支持提前推送
            if (checkSupportRepayAdvance(repayConfig, repayPlan, dueRepayPushPlan)) {
                return;
            }

            StagePlan stagePlan = new StagePlan();
            stagePlan.setStageNo(repayPlan.getStageNo());
            stagePlan.setStageOrderNo(repayPlan.getStageOrderNo());
            stagePlan.setHbRepaidTime(repayPlan.getHbRepaidTime());
            stagePlan.setTotalAmount(repayPlan.getDueTotalAmount());
            stagePlan.setFund(repayPlan.getFund());
            fundStandardRepayPushService.pushPriFeeRepay(stagePlan, stageOrder);
        });
    }

    /**
     * 是否新的资金配置中心灰度内
     *
     * @param repayPlanList
     * @param dueRepayPushPlan
     */
    private void grayPushIncome(List<RepayPlan> repayPlanList, List<RepayPlanItemBo> dueRepayPushPlan) {
        Map<String, List<RepayPlan>> orderCollect = repayPlanList.stream().collect(Collectors.groupingBy(RepayPlan::getStageOrderNo));
        FundConfigFundRepayRule fundConfigFundRepayRule = fundConfigService.getFundConfigFundRepayRule(repayPlanList.get(0).getFund(), repayPlanList.get(0).getAssetId());
        for (Map.Entry<String, List<RepayPlan>> stringListEntry : orderCollect.entrySet()) {
            String orderNo = stringListEntry.getKey();
            List<RepayPlan> repayPlans = stringListEntry.getValue();
            StageOrder stageOrder = stageOrderService.getStageOrderWithBLOBsByOrderNo(orderNo);
            // 优先判断是否在还款校验灰度内，灰度内的走新逻辑，灰度外的走之前的推送流程
            if (!standardGrayChecker.support(StandardBusinessTypeEnum.REPAY_CHECK.name(), stageOrder.getFund(), stageOrder.getUid(), stageOrder.getAssetId())) {
                pushNormalIncome(repayPlanList, dueRepayPushPlan);
                continue;
            }
            RepayPlan repayPlan = repayPlans.get(0);
            // 判断是否有过推送记录
            TransLog transLog = transLogService.getLogByOrderNoAndStageNoRangeAndTransType(repayPlan.getStageOrderNo(), repayPlan.getStageNo(), TransType.INCOME.name());
            // 1.订单结清或者已经存在推送记录，就过滤不推送资方
            if (transLog != null && !TransResultStatus.FAILED.name().equals(transLog.getResult())) {
                return;
            }

            // 校验资金配置中心hold账配置，是否有变动
            if (checkSupportRepayAdvanceV2(fundConfigFundRepayRule, repayPlan, dueRepayPushPlan)) {
                return;
            }

            StagePlan stagePlan = new StagePlan();
            stagePlan.setStageNo(repayPlan.getStageNo());
            stagePlan.setStageOrderNo(repayPlan.getStageOrderNo());
            stagePlan.setHbRepaidTime(repayPlan.getHbRepaidTime());
            stagePlan.setTotalAmount(repayPlan.getDueTotalAmount());
            stagePlan.setFund(repayPlan.getFund());
            fundStandardRepayPushService.pushPriFeeRepay(stagePlan, stageOrder);
        }
    }

    /**
     * 再次check下，当前资方是否支持提前还当期，不支持就重新修改rsv3的日期为应还日
     * <p>
     * 这边的new Date和rsv3的值其实是一样的
     *
     * @param repayConfig
     * @param repayPlan
     * @return
     */
    private boolean checkSupportRepayAdvance(FundConfigRepayConfig repayConfig, RepayPlan repayPlan, List<RepayPlanItemBo> dueRepayPushPlan) {
        if (DateUtils.compareDate(new Date(), repayPlan.getAgreedRepayDate()) < 0 && BooleanUtils.isTrue(repayConfig.getRepayCheckModule().getWhetherHoldAccount())) {
            log.info("订单号:{}, 分期:{}, 当前不支持提前推送", repayPlan.getStageOrderNo(), repayPlan.getStageNo());
            RepayPlanItemBo repayPlanItemBo = new RepayPlanItemBo();
            repayPlanItemBo.setOrderId(repayPlan.getOrderId());
            repayPlanItemBo.setStageOrderNo(repayPlan.getStageOrderNo());
            repayPlanItemBo.setStagePlanNo(repayPlan.getStagePlanNo());
            repayPlanItemBo.setDuePushDate(DateUtils.dateToString(repayPlan.getAgreedRepayDate(), DateStyle.YYYY_MM_DD));
            dueRepayPushPlan.add(repayPlanItemBo);
            return true;
        }
        return false;
    }

    /**
     * 再次check下，当前资方是否支持提前还当期，不支持就重新修改rsv3的日期为应还日
     * <p>
     * 这边的new Date和rsv3的值其实是一样的
     *
     * @param repayConfig
     * @param repayPlan
     * @return
     */
    private boolean checkSupportRepayAdvanceV2(FundConfigFundRepayRule repayConfig, RepayPlan repayPlan, List<RepayPlanItemBo> dueRepayPushPlan) {
        if (DateUtils.compareDate(new Date(), repayPlan.getAgreedRepayDate()) < 0 &&  HoldEnum.HOLD.name().equals(repayConfig.getFundIncomeHoldRuleModule().getWhetherHoldRepayAdvance())) {
            log.info("订单号:{}, 分期:{}, 当前不支持提前推送", repayPlan.getStageOrderNo(), repayPlan.getStageNo());
            RepayPlanItemBo repayPlanItemBo = new RepayPlanItemBo();
            repayPlanItemBo.setOrderId(repayPlan.getOrderId());
            repayPlanItemBo.setStageOrderNo(repayPlan.getStageOrderNo());
            repayPlanItemBo.setStagePlanNo(repayPlan.getStagePlanNo());
            repayPlanItemBo.setDuePushDate(DateUtils.dateToString(repayPlan.getAgreedRepayDate(), DateStyle.YYYY_MM_DD));
            dueRepayPushPlan.add(repayPlanItemBo);
            return true;
        }
        return false;
    }

    @Override
    public Integer limit() {
        return 200;
    }
}
