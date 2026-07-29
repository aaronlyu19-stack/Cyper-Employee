package cn.caijiajia.fundcore.service.fundcore.common.impl;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.clearing.ClearingRepaySuccessContext;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.BankPlanStatusEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.enums.clearing.ClearingBizType;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.clearing.handler.ClearingRepayHandlerFactory;
import cn.caijiajia.fundcore.service.fundcore.common.RepayLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.order.impl.ZyxfbankOrderQueryService;
import cn.caijiajia.fundcore.util.IntegerMathUtil;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static java.util.stream.Collectors.toList;

@Service
@Slf4j
@SupportBank(value = BankEnum.ZYXFBANK, supportBanks = {BankEnum.ZYXFBANKV4, BankEnum.ZYXJBANK})
public class ZyxfbankRepayLogService extends RepayLogService {

    private static final String PART_REPAY_MODE = "01";

    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private ZyxfbankOrderQueryService zyxfbankOrderQueryService;

    @Autowired
    private TransLogService transLogService;

    @Autowired
    private ClearingRepayHandlerFactory clearingRepayHandlerFactory;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStagePlanFundStatus(RepayResult result, RepayTransBo repayTransBo) {
        // 更新交易表
        updateTransLog(result, repayTransBo);
        // 同步还款计划
        sysUpdateStagePlan(result, repayTransBo);

    }

    private void sysUpdateStagePlan(RepayResult result, RepayTransBo repayTransBo) {
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(repayTransBo.getRepayReq().getOrderNo());
        List<StagePlan> stagePlans = stagePlanService.getStagePlanByStageOrderNo(repayTransBo.getRepayReq().getOrderNo());
        List<StagePlan> stagePlanList = stagePlans.stream().filter(sp -> StagePlanStatusEnum.LENDING.toString().equals(sp.getHbStatus())).collect(toList());
        RepayPlanStoreResult stagePlansResult = zyxfbankOrderQueryService.getRepayPlanStoreResult(stageOrder);
        if (stagePlansResult != null
                && StatusEnum.SUCCESS == stagePlansResult.getStatus()
                && CollectionUtils.isNotEmpty(stagePlansResult.getPlans())) {
            List<Integer> zyxfPlanNos = Lists.transform(stagePlansResult.getPlans(), RepayPlanStoreResult.RepayPlan::getStageNo);
            boolean isSettle = checkFundIsSettle(stagePlansResult.getPlans());
            stagePlanList.forEach(stagePlan -> {
                        if (zyxfPlanNos.contains(stagePlan.getStageNo())) {
                            sysStagePlan(stageOrder, stagePlansResult.getPlans(), stagePlan, isSettle);
                        } else {
                            //缩期处理
                            sysStagePlan(stageOrder, stagePlan, isSettle);
                        }
                    }
            );
        } else {
            updateStagePlan(result, repayTransBo);
        }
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

    public void sysStagePlan(StageOrder stageOrder, StagePlan stagePlan, boolean isSettle) {
        String orderNo = stageOrder.getStageOrderNo();
        log.info("中原分润-缩期同步资方还款计划开始：orderNo:{}", orderNo);
        Date repayTime = new Date();
        StagePlanExample example = new StagePlanExample();
        example.createCriteria().andStageOrderNoEqualTo(orderNo)
                .andStageNoEqualTo(stagePlan.getStageNo()).andFundEqualTo(stageOrder.getFund());
        StagePlan updateStagePlan = new StagePlan();
        if (!BankEnum.ZYXJBANK.name().equals(stageOrder.getFund())) {
            updateStagePlan.setHbStatus(StagePlanStatusEnum.PAY_OFF.toString());
            updateStagePlan.setHbRepaidTime(repayTime);
        }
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
        // 如果还款计划全部结清，则订单结清
        if (stagePlan.getStageNo().equals(stageOrder.getTotalStage()) && isSettle) {
            StageOrder order = stageOrderService.getStageOrderByStageOrderNo(orderNo);
            StageOrder updateOrder = new StageOrder();
            updateOrder.setId(order.getId());
            updateOrder.setSettleUpAt(repayTime);
            if (!BankEnum.ZYXJBANK.name().equals(stageOrder.getFund())) {
                updateOrder.setHbStatus(StagePlanStatusEnum.PAY_OFF.toString());
            }
            updateOrder.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
            updateOrder.setFundRepayTime(repayTime);
            stageOrderService.updateByPrimaryKeySelective(updateOrder);
        }
    }

    public void sysStagePlan(StageOrder stageOrder, List<RepayPlanStoreResult.RepayPlan> plans, StagePlan stagePlan, boolean isSettle) {
        String orderNo = stageOrder.getStageOrderNo();
        log.info("中原分润同步资方还款计划开始：orderNo,plans:{},{}", orderNo, JSONObject.toJSON(plans));
        Date repayTime = new Date();
        StagePlanExample example = new StagePlanExample();
        example.createCriteria().andStageOrderNoEqualTo(orderNo).andStageNoEqualTo(stagePlan.getStageNo()).andFundEqualTo(stageOrder.getFund());
        for (RepayPlanStoreResult.RepayPlan repayPlan : plans) {
            if (stagePlan.getStageNo().equals(repayPlan.getStageNo()) && repayPlan.getCurrentStatus().toString().equals(BankPlanStatusEnum.PAY_OFF.toString())) {
                StagePlan localStagePlan = stagePlanService.getStagePlan(orderNo, repayPlan.getStageNo());
                if (StagePlanStatusEnum.LENDING.toString().equals(localStagePlan.getHbStatus()) || StagePlanStatusEnum.LENDING.toString().equals(localStagePlan.getFundStatus())) {
                    StagePlan updateStagePlan = new StagePlan();
                    if (!BankEnum.ZYXJBANK.name().equals(stageOrder.getFund())) {
                        updateStagePlan.setHbStatus(StagePlanStatusEnum.PAY_OFF.toString());
                        updateStagePlan.setHbRepaidTime(repayPlan.getRepaySuccessDate() != null ? repayPlan.getRepaySuccessDate() : repayTime);
                    }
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
                    stagePlanService.updateStagePlanSelective(updateStagePlan, example);
                }
            } else {
                log.info("中原分润资方未结清，orderNo:{},currentStatus:{}", orderNo, repayPlan.getCurrentStatus());
            }
        }

        // 如果还款计划全部结清，则订单结清
        if (stagePlan.getStageNo().equals(stageOrder.getTotalStage()) && isSettle) {
            StageOrder order = stageOrderService.getStageOrderByStageOrderNo(orderNo);
            StageOrder updateOrder = new StageOrder();
            updateOrder.setId(order.getId());
            updateOrder.setSettleUpAt(repayTime);
            if (!BankEnum.ZYXJBANK.name().equals(stageOrder.getFund())) {
                updateOrder.setHbStatus(StagePlanStatusEnum.PAY_OFF.toString());
            }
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

    private void updateStagePlan(RepayResult result, RepayTransBo repayTransBo) {
        String orderNo = Optional.ofNullable(result.getOrderNo()).orElseGet(() -> repayTransBo.getRepayReq().getOrderNo());
        List<Integer> planNos = Lists.transform(repayTransBo.getRepayReq().getStagePlans(), RepayReq.StagePlanBo::getStage);
        Date repayTime = new Date();
        StagePlanExample example = new StagePlanExample();
        example.createCriteria().andStageOrderNoEqualTo(orderNo).andStageNoIn(planNos).andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        StagePlan updateStagePlan = new StagePlan();
        updateStagePlan.setHbStatus(StagePlanStatusEnum.PAY_OFF.toString());
        updateStagePlan.setHbRepaidTime(repayTime);
        stagePlanService.updateStagePlanSelective(updateStagePlan, example);
        // 如果还款计划全部结清，则订单结清
        Integer maxStageNo = planNos.stream().max(Integer::compareTo).get();
        if (maxStageNo.equals(repayTransBo.getRepayReq().getStagePlans().get(0).getTotalStage())) {
            StageOrder order = stageOrderService.getStageOrderByStageOrderNo(orderNo);
            StageOrder updateOrder = new StageOrder();
            updateOrder.setId(order.getId());
            updateOrder.setSettleUpAt(repayTime);
            updateOrder.setHbStatus(StagePlanStatusEnum.PAY_OFF.toString());
            stageOrderService.updateByPrimaryKeySelective(updateOrder);
        }
    }

    public void updateTransLog(RepayResult result, RepayTransBo repayTransBo) {
        Date repayTime = Optional.ofNullable(result.getRepayTime()).orElseGet(() -> new Date());
        TransLog updateLog = new TransLog();
        updateLog.setResult(result.getStatus().toString());
        updateLog.setSerialNo(repayTransBo.getRepayApplyNo());
        Optional.ofNullable(result.getRetCode()).ifPresent(retCode -> updateLog.setRespCode(result.getRetCode()));
        Optional.ofNullable(result.getRetMsg()).ifPresent(retMsg -> {
            updateLog.setMessage(retMsg.length() > 45 ? retMsg.substring(0, 44) : retMsg);
        });
        Optional.ofNullable(repayTransBo.getRepayReq().getCardNo()).ifPresent(cardNo -> updateLog.setCardNo(cardNo));
        result.setRepayTime(repayTime);
        updateLog.setMerchDate(repayTime);
        updateLog.setRespInfo(JSONObject.toJSONString(result));
        if (PART_REPAY_MODE.equals(repayTransBo.getDataJson().getString("repayType"))) {
            updateLog.setSubTransType(repayTransBo.getBank() + "_" + TransType.PART_REPAY.name());
        }
        transLogService.updateTransLogByBizSerial(updateLog, repayTransBo.getBizSerial());
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateInfoByBatchAfter(String bizSerial, String queryBizSerial, String orderNo, RepayResult result) {
        TransLog transLog = new TransLog();
        transLog.setBizSerial(bizSerial);
        transLog.setMessage("repayEngine 通知成功！");
        transLogService.updateTransLogByBizSerial(transLog, queryBizSerial);
        List<RepayResult.RepayStagePlan> repayStagePlanList = result.getRepayStagePlanList();
        boolean partRepay = false;
        if (CollectionUtils.isNotEmpty(repayStagePlanList)) {
            for (RepayResult.RepayStagePlan repayStagePlan : repayStagePlanList) {
                StagePlan stagePlan = stagePlanService.getStagePlan(orderNo, repayStagePlan.getStageNo());
                partRepay = checkPartRepay(repayStagePlan, stagePlan);
                StagePlan updateStagePlan = new StagePlan();
                if (!partRepay) {
                    updateStagePlan.setHbStatus(StagePlanStatusEnum.PAY_OFF.toString());
                    updateStagePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
                }
                Integer actualAmt = stagePlan.getActualAmount() == null ? 0 : stagePlan.getActualAmount();
                if (actualAmt < stagePlan.getTotalAmount()) {
                    Integer repayTotalAmt = actualAmt + repayStagePlan.getStageRepayAmount();
                    updateStagePlan.setActualAmount(repayTotalAmt);
                } else {
                    updateStagePlan.setActualAmount(repayStagePlan.getStageRepayAmount());
                }
                //明细
                List<BankStagePlanBo.BalanceItem> components = Lists.newArrayList(new BankStagePlanBo.BalanceItem(ComponentsEnum.PRINCIPAL.toString(), repayStagePlan.getRepaidPrinciple() == null ? 0 : repayStagePlan.getRepaidPrinciple().intValue()),
                        new BankStagePlanBo.BalanceItem(ComponentsEnum.FEE.toString(), repayStagePlan.getRepaidInterest() == null ? 0 : repayStagePlan.getRepaidInterest().intValue()),
                        new BankStagePlanBo.BalanceItem(ComponentsEnum.INTEREST.toString(), repayStagePlan.getRepaidPenalty() == null ? 0 : repayStagePlan.getRepaidPenalty().intValue()),
                        new BankStagePlanBo.BalanceItem(ComponentsEnum.COMPOUND_INTEREST.toString(), 0),
                        new BankStagePlanBo.BalanceItem(ComponentsEnum.WARRANTY_FEE.toString(), 0),
                        new BankStagePlanBo.BalanceItem(ComponentsEnum.AMOUNT.toString(), repayStagePlan.getRepaidTotalAmt() == null ? 0 : repayStagePlan.getRepaidTotalAmt().intValue()));

                List<BankStagePlanBo.BalanceItem> realcomponents = Lists.newArrayList(new BankStagePlanBo.BalanceItem(ComponentsEnum.PRINCIPAL.toString(), repayStagePlan.getStageRepayPrinciple()),
                        new BankStagePlanBo.BalanceItem(ComponentsEnum.FEE.toString(), repayStagePlan.getStageRepayInterest()),
                        new BankStagePlanBo.BalanceItem(ComponentsEnum.INTEREST.toString(), repayStagePlan.getStageRepayPenalty()),
                        new BankStagePlanBo.BalanceItem(ComponentsEnum.COMPOUND_INTEREST.toString(), 0),
                        new BankStagePlanBo.BalanceItem(ComponentsEnum.WARRANTY_FEE.toString(), 0),
                        new BankStagePlanBo.BalanceItem(ComponentsEnum.AMOUNT.toString(), repayStagePlan.getStageRepayAmount()));
                updateStagePlan.setExtraParam(JSON.toJSONString(RepayPlanStoreResult.RepayPlan.builder()
                        .components(components)
                        .realComponents(realcomponents)
                        .build()));

                updateStagePlan.setHbRepaidTime(result.getRepayTime());
                updateStagePlan.setFundRepaidTime(result.getRepayTime());
                stagePlanService.updatePlanByOrderNoAndStageNo(updateStagePlan, orderNo, repayStagePlan.getStageNo());
            }
            List<Integer> planNos = result.getPlanNos();
            Integer maxStageNo = planNos.stream().max(Integer::compareTo).get();
            StageOrder order = stageOrderService.getStageOrderByStageOrderNo(orderNo);
            if (order != null) {
                if (maxStageNo.equals(order.getTotalStage()) && !partRepay) {
                    StageOrder updateOrder = new StageOrder();
                    updateOrder.setId(order.getId());
                    updateOrder.setSettleUpAt(result.getRepayTime());
                    updateOrder.setHbStatus(StagePlanStatusEnum.PAY_OFF.toString());
                    updateOrder.setFundRepayTime(result.getRepayTime());
                    updateOrder.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
                    stageOrderService.updateByPrimaryKeySelective(updateOrder);
                }
            }
            log.info("updateInfoByBatchAfter is success");
        }
    }

    private boolean checkPartRepay(RepayResult.RepayStagePlan repayStagePlan, StagePlan stagePlan) {
        if (stagePlan.getActualAmount() == null || stagePlan.getActualAmount().intValue() == 0) {
            if (repayStagePlan.getStageRepayAmount() < stagePlan.getTotalAmount()) {
                return true;
            }
        } else {
            Integer repayTotalAmt = repayStagePlan.getStageRepayAmount() + stagePlan.getActualAmount();
            if (repayTotalAmt < stagePlan.getTotalAmount()) {
                return true;
            }
        }
        return false;
    }

    @Override
    public String getBank() {
        return BankEnum.ZYXFBANK.toString();
    }
}
