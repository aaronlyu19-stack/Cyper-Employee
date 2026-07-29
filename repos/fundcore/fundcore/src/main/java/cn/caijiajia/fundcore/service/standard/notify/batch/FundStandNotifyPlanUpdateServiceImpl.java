package cn.caijiajia.fundcore.service.standard.notify.batch;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.bo.clearing.ClearingRepayPlanChangeContext;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.enums.BankPlanStatusEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingBizType;
import cn.caijiajia.fundcore.service.fundcore.clearing.handler.ClearingRepayHandlerFactory;
import cn.caijiajia.fundcore.service.fundcore.common.CreditChangeService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.standard.bo.NotifyResultBo;
import cn.caijiajia.fundcore.util.IntegerMathUtil;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
public class FundStandNotifyPlanUpdateServiceImpl implements FundStandNotifyUpdateService {
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private ClearingRepayHandlerFactory clearingRepayHandlerFactory;
    @Autowired
    private CreditChangeService creditChangeService;
    @Autowired
    private StageOrderService stageOrderService;

    @Override
    public boolean handleStagePlanAndPayPlan(NotifyResultBo notifyResult, StageOrder stageOrder) {
        boolean dealFlag = true;
        try {
            // 还款计划
            sysUpdateStagePlan(stageOrder, notifyResult.getRepayPlanList());

            // 二清
            clearingRepayHandlerFactory.findHandler(ClearingBizType.REPAY_PLAN_CHANGE).handle(ClearingRepayPlanChangeContext.builder()
                    .bank(stageOrder.getFund())
                    .assetId(stageOrder.getAssetId())
                    .uid(stageOrder.getUid())
                    .orderNo(stageOrder.getStageOrderNo())
                    .build());

            //调用资方额度接口，刷新额度并发送消息
            creditChangeService.syncCreditLimitByRepay(stageOrder.getUid(), stageOrder.getFund(), stageOrder.getAssetId());
        } catch (Exception e) {
            dealFlag = false;
            log.warn("还款计划更新失败，{},{}", e.getMessage(), JSONObject.toJSONString(stageOrder.getStageOrderNo()));
        }
        return dealFlag;
    }

    //更新还款计划
    private void sysUpdateStagePlan(StageOrder stageOrder, List<RepayPlanStoreResult.RepayPlan> repayPlanList) {
        List<StagePlan> stagePlans = stagePlanService.getStagePlanByStageOrderNo(stageOrder.getStageOrderNo());

        Map<Integer, RepayPlanStoreResult.RepayPlan> repayPlanMap = repayPlanList.stream().collect(Collectors.toMap(RepayPlanStoreResult.RepayPlan::getStageNo, Function.identity()));
        boolean isSettle = checkFundIsSettle(repayPlanList);
        stagePlans.forEach(stagePlan -> {
                    if (repayPlanMap.containsKey(stagePlan.getStageNo())) {
                        sysStagePlan(stageOrder, repayPlanMap.get(stagePlan.getStageNo()), stagePlan, isSettle);
                    } else {
                        //缩期处理
                        sysStagePlan(stageOrder, null, stagePlan, isSettle);
                    }
                }
        );
    }


    /**
     * 检查资方分期是结清
     *
     * @param plans
     * @return
     */
    public boolean checkFundIsSettle(List<RepayPlanStoreResult.RepayPlan> plans) {
        for (RepayPlanStoreResult.RepayPlan repayPlan : plans) {
            if (!repayPlan.getCurrentStatus().toString().equals(BankPlanStatusEnum.PAY_OFF.toString())) {
                return false;
            }
        }
        return true;
    }

    public void sysStagePlan(StageOrder stageOrder, RepayPlanStoreResult.RepayPlan repayPlan, StagePlan stagePlan, boolean isSettle) {
        String orderNo = stageOrder.getStageOrderNo();
        log.info("中原分润同步资方还款计划开始：orderNo,plans:{},{}", orderNo, JSONObject.toJSON(repayPlan));
        Date repayTime = new Date();

        StagePlan updateStagePlan = null;
        if (repayPlan == null) {
            StagePlanExample example = new StagePlanExample();
            example.createCriteria().andStageOrderNoEqualTo(orderNo)
                    .andStageNoEqualTo(stagePlan.getStageNo()).andFundEqualTo(stageOrder.getFund());
            updateStagePlan = new StagePlan();
            updateStagePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
            updateStagePlan.setFundRepaidTime(repayTime);
            updateStagePlan.setActualAmount(BigDecimal.ZERO.intValue());
            updateStagePlan.setTotalAmount(stagePlan.getPrincipal());
            updateStagePlan.setInterest(BigDecimal.ZERO.intValue());
            updateStagePlan.setDamageFee(BigDecimal.ZERO.intValue());

            List<BankStagePlanBo.BalanceItem> components = Lists.newArrayList(new BankStagePlanBo.BalanceItem(ComponentsEnum.PRINCIPAL.toString(), 0),
                    new BankStagePlanBo.BalanceItem(ComponentsEnum.FEE.toString(), 0),
                    new BankStagePlanBo.BalanceItem(ComponentsEnum.INTEREST.toString(), 0),
                    new BankStagePlanBo.BalanceItem(ComponentsEnum.COMPOUND_INTEREST.toString(), 0),
                    new BankStagePlanBo.BalanceItem(ComponentsEnum.WARRANTY_FEE.toString(), 0),
                    new BankStagePlanBo.BalanceItem(ComponentsEnum.AMOUNT.toString(), 0));
            updateStagePlan.setExtraParam(JSON.toJSONString(RepayPlanStoreResult.RepayPlan.builder()
                    .components(components)
                    .realComponents(components)
                    .build()));
            stagePlanService.updateStagePlanSelective(updateStagePlan, example);
        } else if (repayPlan.getCurrentStatus().toString().equals(BankPlanStatusEnum.PAY_OFF.toString()) && StagePlanStatusEnum.LENDING.toString().equals(stagePlan.getFundStatus())) {
            updateStagePlan = new StagePlan();
            updateStagePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
            updateStagePlan.setFundRepaidTime(repayPlan.getRepaySuccessDate() != null ? repayPlan.getRepaySuccessDate() : repayTime);
            updateStagePlan.setActualAmount(getActualAmount(repayPlan));
            updateStagePlan.setInterest(repayPlan.getInterest());
            updateStagePlan.setDamageFee(repayPlan.getDamageFee());
            updateStagePlan.setTotalAmount(IntegerMathUtil.add(stagePlan.getPrincipal(), updateStagePlan.getInterest(), updateStagePlan.getDamageFee(), repayPlan.getBreachEarlySettle()));

            //对于金额组成成分多的全都放这个字段里
            if (CollectionUtils.isNotEmpty(repayPlan.getComponents()) || CollectionUtils.isNotEmpty(repayPlan.getRealComponents())) {
                updateStagePlan.setExtraParam(JSON.toJSONString(RepayPlanStoreResult.RepayPlan.builder()
                        .components(repayPlan.getComponents())
                        .realComponents(repayPlan.getRealComponents())
                        .build()));
            }
        } else {
            return;
        }

        StagePlanExample example = new StagePlanExample();
        example.createCriteria().andStageOrderNoEqualTo(orderNo).andStageNoEqualTo(stagePlan.getStageNo()).andFundEqualTo(stageOrder.getFund());
        stagePlanService.updateStagePlanSelective(updateStagePlan, example);

        // 如果还款计划全部结清，则订单结清
        if (stagePlan.getStageNo().equals(stageOrder.getTotalStage()) && isSettle) {
            StageOrder order = stageOrderService.getStageOrderByStageOrderNo(orderNo);
            StageOrder updateOrder = new StageOrder();
            updateOrder.setId(order.getId());
            updateOrder.setSettleUpAt(repayTime);
            updateOrder.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
            updateOrder.setFundRepayTime(repayTime);
            stageOrderService.updateByPrimaryKeySelective(updateOrder);
        }
    }

    private Integer getActualAmount(RepayPlanStoreResult.RepayPlan repayPlan) {
        if (CollectionUtils.isNotEmpty(repayPlan.getRealComponents())) {
            for (BankStagePlanBo.BalanceItem item : repayPlan.getRealComponents()) {
                if (item.getType().equals(ComponentsEnum.AMOUNT.toString())) {
                    return item.getAmount();
                }
            }

        }
        return BigDecimal.ZERO.intValue();

    }

}
