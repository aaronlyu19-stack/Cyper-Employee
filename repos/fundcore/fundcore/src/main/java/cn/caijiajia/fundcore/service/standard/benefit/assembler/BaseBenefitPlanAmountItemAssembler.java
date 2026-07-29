package cn.caijiajia.fundcore.service.standard.benefit.assembler;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.repay.BatchDeductAmountItemBo;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.BankPlanStatusEnum;
import cn.caijiajia.fundcore.enums.ObtainTypeEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCheckHelper;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.IObtainDataService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.standard.benefit.builder.NotifyRepayEngineBuilder;
import cn.caijiajia.fundcore.service.standard.bo.NotifyResultBo;
import cn.caijiajia.fundcore.util.IntegerMathUtil;
import cn.caijiajia.repayengine.common.req.RepayApplySubmitReq;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Component
public class BaseBenefitPlanAmountItemAssembler implements BenefitPlanAmountItemAssembler {

    @Autowired
    private IObtainDataService obtainDataService;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private RepayPlanService repayPlanService;

    @Override
    public RepayApplySubmitReq buildSubmitReq(String bizSerial, StageOrder stageOrder, NotifyResultBo result) {
        List<BatchDeductAmountItemBo> batchDeductAmountItemBoList = assembleAmountItem(stageOrder, result);
        RepayApplySubmitReq req = NotifyRepayEngineBuilder.buildRepayApplySubmitReq(bizSerial, stageOrder, result, batchDeductAmountItemBoList);
        result.setBatchDeductAmountItemBoList(batchDeductAmountItemBoList);
        log.info("批扣通知调用repayEngine.repayApply请求参数：{}", JSONObject.toJSONString(req));
        return req;
    }


    @Override
    public List<BatchDeductAmountItemBo> assembleAmountItem(StageOrder stageOrder, RepayResult repayResult) {

        List<RepayPlanItemBo> repayPlanItemBos = repayPlanService.listRepayPlan(stageOrder.getId().longValue());
        Map<Integer, RepayPlanItemBo> repayPlanItemBoMap = repayPlanItemBos.stream().collect(Collectors.toMap(RepayPlanItemBo::getStageNo, Function.identity()));

        // 本次还款查询 集合（实结）
        List<RepayResult.RepayStagePlan> notifPlanList = repayResult.getRepayStagePlanList();
        // 当前还款计划 集合（应还）
        List<RepayPlanStoreResult.RepayPlan> assetPlanList = getFundRepayPlan(repayResult, stageOrder);
        Map<Integer, RepayPlanStoreResult.RepayPlan> assetPlanMap = assetPlanList.stream().collect(Collectors.toMap(RepayPlanStoreResult.RepayPlan::getStageNo, Function.identity()));
        if (CollectionUtils.isEmpty(notifPlanList)) {
            log.warn("获取不到实还成分集合,{}", JSONObject.toJSONString(repayResult));
            throw new RuntimeException("获取不到实还成分集合");
        }
        int maxStageNo = Collections.max(notifPlanList.stream().map(RepayResult.RepayStagePlan::getStageNo).collect(Collectors.toList()));

        List<BatchDeductAmountItemBo> itemBos = notifPlanList.stream().map(v -> {
            RepayPlanStoreResult.RepayPlan assetPlan = assetPlanMap.get(v.getStageNo());
            BatchDeductAmountItemBo batchDeductAmountItemBo = new BatchDeductAmountItemBo();
            batchDeductAmountItemBo.setStagePlanNo(repayPlanItemBoMap.get(v.getStageNo()).getStagePlanNo());
            batchDeductAmountItemBo.setStageNo(v.getStageNo());
            batchDeductAmountItemBo.setDueAmountItem(buildDueAmountItem(assetPlan));
            batchDeductAmountItemBo.setActualAmountItem(buildActualAmountItem(v));
            batchDeductAmountItemBo.setStagePlanStatusEnum(BankPlanStatusEnum.PAY_OFF.equals(assetPlan.getCurrentStatus()) ? StagePlanStatusEnum.PAY_OFF : StagePlanStatusEnum.LENDING);
            batchDeductAmountItemBo.setTransDate(repayResult.getRepayTime());
            return batchDeductAmountItemBo;
        }).collect(Collectors.toList());
        if (checkShrinkStage(assetPlanList, maxStageNo)) {
            itemBos.addAll(repayPlanItemBos.stream().filter(v -> v.getStageNo() > maxStageNo).map(v -> {
                BatchDeductAmountItemBo batchDeductAmountItemBo = new BatchDeductAmountItemBo();
                batchDeductAmountItemBo.setStagePlanNo(repayPlanItemBoMap.get(v.getStageNo()).getStagePlanNo());
                batchDeductAmountItemBo.setStageNo(v.getStageNo());
                batchDeductAmountItemBo.setDueAmountItem(buildZeroAmountItem());
                batchDeductAmountItemBo.setActualAmountItem(buildZeroAmountItem());
                batchDeductAmountItemBo.setStagePlanStatusEnum(StagePlanStatusEnum.PAY_OFF);
                batchDeductAmountItemBo.setTransDate(repayResult.getRepayTime());
                return batchDeductAmountItemBo;
            }).collect(Collectors.toList()));
        }
        return itemBos;
    }

    private boolean checkShrinkStage(List<RepayPlanStoreResult.RepayPlan> assetPlanList, int maxStageNo) {
        return assetPlanList.stream().map(RepayPlanStoreResult.RepayPlan::getStageNo).reduce(Math::max).orElse(0) == maxStageNo;
    }

    private BatchDeductAmountItemBo.AmountItemBo buildZeroAmountItem() {
        BatchDeductAmountItemBo.AmountItemBo itemBo = new BatchDeductAmountItemBo.AmountItemBo();
        // 本金
        itemBo.setPrincipal(0);
        // 利息
        itemBo.setInterest(0);
        // 罚息
        itemBo.setPenalty(0);
        // 违约金（逾期）
        itemBo.setBreachOverdue(0);
        // 违约金（提前结清）
        itemBo.setBreachEarlySettle(0);
        // 手续费
        itemBo.setFee(0);
        // 保费
        itemBo.setCharge(0);
        itemBo.setTotalAmount(0);
        return itemBo;

    }


    private BatchDeductAmountItemBo.AmountItemBo buildActualAmountItem(RepayResult.RepayStagePlan repayStagePlan) {

        BatchDeductAmountItemBo.AmountItemBo itemBo = new BatchDeductAmountItemBo.AmountItemBo();
        // 本金
        itemBo.setPrincipal(checkOrDefault(repayStagePlan.getStageRepayPrinciple()));
        // 利息
        itemBo.setInterest(checkOrDefault(repayStagePlan.getStageRepayInterest()));
        // 罚息
        itemBo.setPenalty(checkOrDefault(repayStagePlan.getStageRepayPenalty()));
        // 违约金（逾期）
        itemBo.setBreachOverdue(0);
        // 违约金（提前结清）
        itemBo.setBreachEarlySettle(checkOrDefault(repayStagePlan.getStageRepayFee()));
        // 手续费
        itemBo.setFee(0);
        // 保费
        itemBo.setCharge(checkOrDefault(repayStagePlan.getStagePremium()));
        itemBo.setTotalAmount(repayStagePlan.getStageRepayAmount());
        return itemBo;
    }

    private BatchDeductAmountItemBo.AmountItemBo buildDueAmountItem(RepayPlanStoreResult.RepayPlan assetPlan) {
        BatchDeductAmountItemBo.AmountItemBo itemBo = new BatchDeductAmountItemBo.AmountItemBo();
        //应还本金
        itemBo.setPrincipal(checkOrDefault(assetPlan.getPrincipal()));
        // 应还利息
        itemBo.setInterest(checkOrDefault(assetPlan.getInterest()));
        // 应还罚息
        itemBo.setPenalty(checkOrDefault(assetPlan.getDamageFee()));
        // 应还违约金（逾期）
        itemBo.setBreachOverdue(checkOrDefault(assetPlan.getOverFee()));
        // 应还违约金（提前结清）
        itemBo.setBreachEarlySettle(checkOrDefault(assetPlan.getBreachEarlySettle()));
        // 应还手续费
        itemBo.setFee(checkOrDefault(assetPlan.getFee()));
        // 应还保费
        itemBo.setCharge(checkOrDefault(assetPlan.getWarrantyFee()));
        // 应还减免
        itemBo.setReduAmount(checkOrDefault(assetPlan.getReduAmount()));
        // 总费用
        int dueTotalAmount = IntegerMathUtil.add(itemBo.getPrincipal(), itemBo.getBreachOverdue(), itemBo.getBreachEarlySettle(),
                itemBo.getFee(), itemBo.getCharge(), itemBo.getPenalty(), itemBo.getInterest());
        dueTotalAmount -= Optional.ofNullable(itemBo.getReduAmount()).orElse(0);
        itemBo.setTotalAmount(dueTotalAmount);
        return itemBo;
    }

    protected static Integer checkOrDefault(Integer val) {
        return ClearingCheckHelper.checkOrDefault(val);
    }

    private List<RepayPlanStoreResult.RepayPlan> getFundRepayPlan(RepayResult notifyResult, StageOrder stageOrder) {
        try {
            JSONObject reqJson = new JSONObject();
            JSONObject dataJsonResp = obtainDataService.obtainDate(stageOrder.getFund(), ObtainTypeEnum.REPAY_PLAN, stageOrder);
            if (dataJsonResp == null) {
                dataJsonResp = new JSONObject();
            }
            dataJsonResp.put(GwParamKeyConstant.LOAN_NO, stageOrder.getLoanReceiptNo());
            dataJsonResp.put(GwParamKeyConstant.APPLY_NO, stageOrder.getTransSerial());

            String openId = creditInfoService.obtainFundOpenId(CreditInfoCondition.builder()
                    .uid(stageOrder.getUid())
                    .bank(stageOrder.getFund()).assetId(stageOrder.getAssetId()).build());
            reqJson.put(GwParamKeyConstant.BANK_ACCOUNT_NO, openId);
            reqJson.put(GwParamKeyConstant.UID, stageOrder.getUid());
            reqJson.put(GwParamKeyConstant.LOAN_NO, stageOrder.getLoanReceiptNo());
            reqJson.put(GwParamKeyConstant.ORDER_NO, stageOrder.getStageOrderNo());
            reqJson.put(GwParamKeyConstant.DATA, dataJsonResp);
            RepayPlanStoreResult repayPlanStoreResult = fundGatewayAdaptor.sendMsg(stageOrder.getFund(), TransCodeEnum.REPAY_PLAN_QUERY,
                    JSONObject.toJSONString(reqJson), RepayPlanStoreResult.class);
            if (repayPlanStoreResult.getStatus() == StatusEnum.SUCCESS && CollectionUtils.isNotEmpty(repayPlanStoreResult.getPlans())) {
                return repayPlanStoreResult.getPlans();
            }
            log.warn("{}还款计划返回异常，等待重试,请求参数:{}", notifyResult.getBank(), JSONObject.toJSONString(reqJson));
            throw new RuntimeException("获取还款计划异常");
        } catch (Exception e) {
            log.warn("bank={}, 还款计划返回异常, stageOrderNo={},", stageOrder.getFund(), stageOrder.getStageOrderNo(), e);
            throw e;
        }

    }

    @Override
    public boolean support(String bank) {
        return false;
    }
}
