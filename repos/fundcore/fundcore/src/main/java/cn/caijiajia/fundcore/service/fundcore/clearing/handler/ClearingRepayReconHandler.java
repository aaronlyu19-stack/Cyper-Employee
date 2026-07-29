package cn.caijiajia.fundcore.service.fundcore.clearing.handler;

import cn.caijiajia.fundcore.bo.clearing.*;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.clearing.ClearingBizType;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.clearing.repayrecon.builder.ClearingRepayReconBuilder;
import cn.caijiajia.fundcore.service.fundcore.clearing.repayrecon.builder.ClearingRepayReconBuilderFactory;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.IntegerMathUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

/**
 * @author MJC
 * @create 2021/7/20
 * @desc 二清 还款对账处理类
 **/
@Slf4j
@Component
public class ClearingRepayReconHandler extends AbstractClearingRepayHandler<ClearingRepayReconContext> {

    @Autowired
    private ClearingRepayReconBuilderFactory clearingRepayReconBuilderFactory;

    /**
     * 还款对账 二清还款计划变更相关信息
     *
     * @param context
     */
    @Override
    public void handle(ClearingRepayReconContext context) {
        log.info("还款对账，二清还款计划信息变更");
        String bank = DbKeyThreadlocalStore.getBankThreadLocal();
        if (clearingCheckHelper.ifStandardBenefitBanks(bank)) {
            log.info("标准分润账务体系，对账不处理,{}", JSONObject.toJSONString(context));
            return;
        }
        ClearingRepayReconBo repayReconBo = context.getClearingRepayReconBo();
        StageOrder stageOrder = stageOrderService.getStageOrderLoanReceiptNo(repayReconBo.getTransId());
        if (stageOrder == null) {
            stageOrder = stageOrderService.getStageOrderByStageOrderNo(repayReconBo.getStageOrder());
        }
        try {
            // 1. 根据配置 可支持的二清资方 做二清还款计划保存
            if (!supportBank(bank)) {
                return;
            }

            // 原始还款计划
            RepayPlanItemBo origRepayPlan = repayPlanService.getRepayPlan(stageOrder.getId().longValue(), Integer.parseInt(repayReconBo.getStage()));

            // 检测是否存在该还款计划 不存在则同步
            origRepayPlan = checkAndSyncPlan(stageOrder, origRepayPlan, Integer.parseInt(repayReconBo.getStage()));
            int stageNo = origRepayPlan.getStageNo();
            List<StagePlan> stagePlanList = stagePlanService.getStagePlanByStageOrderNo(stageOrder.getStageOrderNo());
            StagePlan stagePlan = stagePlanList.stream().filter(o -> o.getStageNo().equals(stageNo)).findFirst().get();

            // 2.检查对账文件
            checkReconInfo(context, origRepayPlan);

            // 3.对不同的对账文件信息，转换为统一格式
            convertReconInfo(context, origRepayPlan);

            ClearingRepayReconBuilder.BuildItemBo buildItemBo = new ClearingRepayReconBuilder.BuildItemBo();
            buildItemBo.setStageOrder(stageOrder);
            buildItemBo.setOrigRepayPlan(origRepayPlan);
            buildItemBo.setStagePlan(stagePlan);

            // 4. 组装入库参数
            RepayPlanItemBo currentRepayPlan = clearingRepayReconBuilderFactory.getBuilder(buildItemBo).buildPlan(repayReconBo, buildItemBo);

            // 5. 更新还款计划
            updateRepayPlan(currentRepayPlan, origRepayPlan);

            // 6. 二清对账后置处理
            reconAfter(stageOrder, origRepayPlan, currentRepayPlan);
        } catch (Exception e) {
            log.warn("还款对账，二清处理异常", e);
            e.printStackTrace();
        }
    }




    private void updateRepayPlan(RepayPlanItemBo currentRepayPlan, RepayPlanItemBo origRepayPlan) {
        clearingRepayRepository.updateRepayPlanByRecon(currentRepayPlan, origRepayPlan);
    }

    /**
     * 检测是否存在还款计划
     * 不存在则同步
     *
     * @param stageOrder
     * @param origRepayPlan
     * @param stage
     */
    private RepayPlanItemBo checkAndSyncPlan(StageOrder stageOrder, RepayPlanItemBo origRepayPlan, int stage) {
        if (origRepayPlan == null) {
            clearingSyncPlanService.syncPlan(ClearingSyncPlanContext.builder().stageOrder(stageOrder).build());
            return repayPlanService.getRepayPlan(stageOrder.getId().longValue(), stage);
        }
        return origRepayPlan;
    }

    /**
     * 检查当前对账信息的合法性
     *
     * @param context
     * @param origRepayPlan
     */
    private void checkReconInfo(ClearingRepayReconContext context, RepayPlanItemBo origRepayPlan) {
        ClearingRepayReconBo reconBo = context.getClearingRepayReconBo();
        RepayPlanAmountItemBo actualRepaidAmountItem = reconBo.getRepayPlanAmountItem();
        if (context.isIfAccum()) {
            return;
        }
        if (origRepayPlan.getLastReconDate() != null && origRepayPlan.getLastReconDate().equals(DateUtils.dateToString(new Date(), DateStyle.YYYY_MM_DD))) {
            throw new RuntimeException(String.format("本订单本还款计划当日已处理过对账文件，不能再次处理，当前分期号:%s", origRepayPlan.getStagePlanNo()));
        }
//        if (origRepayPlan.getActualRepaidTotalAmount() != null && actualRepaidAmountItem.getTotalAmount().intValue() < origRepayPlan.getActualRepaidTotalAmount()) {
//            log.warn("二清还款目前的还款计划信息：{}", JSON.toJSONString(origRepayPlan));
//            throw new RuntimeException("二清对账文件的实结还款总金额小于已经实结的还款总金额");
//        }

    }

    /**
     * 将对账信息，根据不同的标识类型 转换为统一格式
     *
     * @param context
     * @param origRepayPlan
     */
    private void convertReconInfo(ClearingRepayReconContext context, RepayPlanItemBo origRepayPlan) {
        ClearingRepayReconBo reconBo = context.getClearingRepayReconBo();
        if (context.isIfAccum()) {

            RepayPlanAmountItemBo actualRepaidAmountItem = reconBo.getRepayPlanAmountItem();

            // 累加金额对账文件，和本地已经统计的金额进行累加、汇总
            accumAmountSum(actualRepaidAmountItem, origRepayPlan);

            if (actualRepaidAmountItem.getPrincipal().intValue() > origRepayPlan.getDuePrincipal()) {
                log.warn("二清累加金额异常：{}", JSON.toJSONString(context));
                throw new RuntimeException("二清累加的本金超过应还的本金");
            }
        }

    }

    /**
     * 累加金额对账文件，和本地已经统计的金额进行累加、汇总
     *
     * @param actualRepaidAmountItem
     * @param origRepayPlan
     */
    private void accumAmountSum(RepayPlanAmountItemBo actualRepaidAmountItem, RepayPlanItemBo origRepayPlan) {

        // 交易金额项 实结
        actualRepaidAmountItem.setPrincipal(IntegerMathUtil.add(actualRepaidAmountItem.getPrincipal(), origRepayPlan.getActualRepaidPenalty()));
        actualRepaidAmountItem.setInterest(IntegerMathUtil.add(actualRepaidAmountItem.getInterest(), origRepayPlan.getActualRepaidInterest()));
        actualRepaidAmountItem.setCharge(IntegerMathUtil.add(actualRepaidAmountItem.getCharge(), origRepayPlan.getActualRepaidCharge()));
        actualRepaidAmountItem.setFee(IntegerMathUtil.add(actualRepaidAmountItem.getFee(), origRepayPlan.getActualRepaidFee()));
        actualRepaidAmountItem.setPenalty(IntegerMathUtil.add(actualRepaidAmountItem.getPenalty(), origRepayPlan.getActualRepaidPenalty()));
        actualRepaidAmountItem.setBreachOverdue(IntegerMathUtil.add(actualRepaidAmountItem.getBreachOverdue(), origRepayPlan.getActualRepaidBreachOverdue()));
        actualRepaidAmountItem.setBreachEarlySettle(IntegerMathUtil.add(actualRepaidAmountItem.getBreachEarlySettle(), origRepayPlan.getActualRepaidBreachEarlySettle()));
        actualRepaidAmountItem.setTotalAmount(IntegerMathUtil.add(actualRepaidAmountItem.getPrincipal()
                , actualRepaidAmountItem.getInterest(), actualRepaidAmountItem.getCharge(), actualRepaidAmountItem.getFee()
                , actualRepaidAmountItem.getPenalty(), actualRepaidAmountItem.getBreachOverdue(), actualRepaidAmountItem.getBreachEarlySettle()
        ));

    }

    private void reconAfter(StageOrder stageOrder, RepayPlanItemBo origRepayPlan, RepayPlanItemBo currentRepayPlan) {
        repaySparklingRepayPlanService.sendSettlementNotify(stageOrder, origRepayPlan, currentRepayPlan);
    }

    @Override
    public String bizType() {
        return ClearingBizType.REPAY_RECON.name();
    }
}
