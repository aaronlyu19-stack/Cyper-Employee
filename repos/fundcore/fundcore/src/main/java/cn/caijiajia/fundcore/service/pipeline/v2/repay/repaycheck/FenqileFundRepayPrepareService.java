package cn.caijiajia.fundcore.service.pipeline.v2.repay.repaycheck;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.api.impl.AbstractBizFlowProcess;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreInfoBo;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.ValidationLog;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.ValidationLogService;
import cn.caijiajia.fundcore.service.fundcore.repay.plan.IRepayPlanStoreService;
import cn.caijiajia.fundcore.service.fundcore.repay.plan.RepayPlanStoreServiceFactory;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 资金方分期乐的还款检查以及参数准备工作
 *
 * @author wangyue
 */
@Slf4j
@Component
@SupportBank(BankEnum.FENQILEFUND)
public class FenqileFundRepayPrepareService extends AbstractRepayPrepareService {

    @Resource
    private StagePlanService stagePlanService;

    @Resource
    private StageOrderService stageOrderService;

    @Resource
    private ValidationLogService validationLogService;

    @Resource
    private CreditInfoService creditInfoService;

    @Resource
    private RepayPlanStoreServiceFactory repayPlanStoreServiceFactory;

    @Override
    public ProcessResult repayCheck(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        try {
            if (repayTransBo == null || repayTransBo.getRepayReq() == null || CollectionUtils.isEmpty(repayTransBo.getRepayReq().getStagePlans())) {
                processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.FAIL);
                RepayResult result = RepayResult.builder().status(StatusEnum.FAIL).retMsg("还款检查不通过，stagePlan为空").build();
                if (repayTransBo == null) {
                    repayTransBo = new RepayTransBo();
                }
                repayTransBo.setRepayResult(result);
                return AbstractBizFlowProcess.createSuccessProcessResult();
            }
            List<Integer> stageNoList = repayTransBo.getRepayReq().getStagePlans().stream().map(RepayReq.StagePlanBo::getStage).collect(Collectors.toList());
            List<StagePlan> stagePlans = stagePlanService.getStagePlans(repayTransBo.getOrderNo(), stageNoList);
            log.info("还款检查stageNoList=[{}] stagePlans=[{}]", JSONObject.toJSONString(stageNoList), JSONObject.toJSONString(stagePlans));
            if (CollectionUtils.isEmpty(stagePlans)) {
                processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.FAIL);
                RepayResult result = RepayResult.builder().status(StatusEnum.FAIL).retMsg("还款检查不通过，stagePlan为空").build();
                repayTransBo.setRepayResult(result);
                return AbstractBizFlowProcess.createSuccessProcessResult();
            }

            String stageOrderNo = stagePlans.get(0).getStageOrderNo();
            StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
            repayTransBo.setOrderNo(stageOrderNo);
            repayTransBo.setLoanNo(stageOrder.getLoanReceiptNo());
            repayTransBo.setUid(stageOrder.getUid());
            String openId = creditInfoService.obtainFundOpenId(CreditInfoCondition.builder()
                    .uid(stageOrder.getUid())
                    .bank(stageOrder.getFund()).assetId(stageOrder.getAssetId()).build());
            repayTransBo.setBankAccountNo(openId);

            // 检查是否为提前结清
            boolean settle = stagePlanService.settleAdvance(stagePlans, repayTransBo.getBank());
            // 如果是提前结清，查分期乐订单号loanNo、还呗订单号hbStageOrderNo；查询所有的期次订单stagePlanNo
            log.info("还款检查是否提前结清settle=[{}]", settle);
            if (Boolean.TRUE.equals(settle)) {
                List<StagePlan> currentOrderAllStagePlans = stagePlanService.getStagePlanByStageOrderNo(repayTransBo.getOrderNo());
                List<String> stagePlanNos = currentOrderAllStagePlans.stream().map(StagePlan::getStagePlanNo).collect(Collectors.toList());
                repayTransBo.setStagePlanNos(stagePlanNos);
                repayTransBo.setSettle(Boolean.TRUE);
            } else {
                // 如果是正常还款，检查传过来的还款计划是否只有一期，如果不是一期就是非法；查询当期要还的期次订单号
                if (stagePlans.size() > 1) {
                    processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.FAIL);
                    RepayResult result = RepayResult.builder().status(StatusEnum.FAIL).retMsg("还款检查不通过，还款期数异常").build();
                    repayTransBo.setRepayResult(result);
                    return AbstractBizFlowProcess.createSuccessProcessResult();
                }
                repayTransBo.setStagePlanNos(Collections.singletonList(stagePlans.get(0).getStagePlanNo()));
            }

            ValidationLog validationLog = validationLogService.queryValidationLog(repayTransBo.getUid(), repayTransBo.getRepayReq().getCardNo());
            log.info("还款检查validationLog=[{}]", JSONObject.toJSONString(validationLog));
            if (validationLog == null || StringUtils.isBlank(validationLog.getThirdPartyChannel())) {
                processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.FAIL);
                RepayResult result = RepayResult.builder().status(StatusEnum.FAIL).retMsg("还款检查不通过，绑卡异常").build();
                repayTransBo.setRepayResult(result);
                return AbstractBizFlowProcess.createSuccessProcessResult();
            }

            RepayPlanStoreInfoBo infoBo = RepayPlanStoreInfoBo.builder()
                    .uid(stageOrder.getUid()).orderNo(stageOrder.getStageOrderNo()).bank(repayTransBo.getBank())
                    .applyNo(repayTransBo.getRepayApplyNo()).loanNo(stageOrder.getLoanReceiptNo())
                    .dataJson(repayTransBo.getDataJson()).actualLendDt(stageOrder.getBizDate())
                    .lendForm(LendForm.builder().stageOrderNo(stageOrder.getStageOrderNo()).build())
                    .bankAccountNo(openId).fundOrderNo(stageOrder.getLoanReceiptNo())
                    .build();
            IRepayPlanStoreService repayPlanStoreService = repayPlanStoreServiceFactory.getService(repayTransBo.getBank());
            RepayPlanStoreResult result = repayPlanStoreService.queryRepayPlan(infoBo);
            log.info("repayCheck-result=[{}]", JSONObject.toJSONString(result));
            if (result == null || CollectionUtils.isEmpty(result.getPlans())) {
                return AbstractBizFlowProcess.createPausedProcessResult("分期乐还款检查发生异常，稍后重试");
            }

            log.info("stageNoList=[{}] result.getPlans=[{}]", JSONObject.toJSONString(stageNoList), JSONObject.toJSONString(result.getPlans()));
            List<String> repayIdList = getStrings(settle, stageNoList, result);

            repayTransBo.setRepayIdList(repayIdList);
            repayTransBo.setCardIndex(Integer.parseInt(validationLog.getThirdPartyChannel()));
            processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, result.getStatus());
            return AbstractBizFlowProcess.createSuccessProcessResult();
        } catch (Exception ex) {
            log.warn("分期乐还款检查repayCheck发生异常", ex);
        }
        return AbstractBizFlowProcess.createPausedProcessResult("分期乐还款检查发生异常，稍后重试");
    }

    /**
     * 从资方还款计划获取需要还款的账单id列表repayIdList  对于提前结清和当期还款需要分开处理
     *
     * @param settle      true-提前结清  false-当期还款
     * @param stageNoList 还呗方还款期次号
     * @param result      资金方还款计划
     * @return
     */
    private List<String> getStrings(boolean settle, List<Integer> stageNoList, RepayPlanStoreResult result) {
        List<String> repayIdList = new ArrayList<>();
        for (RepayPlanStoreResult.RepayPlan repayPlan : result.getPlans()) {
            if (Boolean.TRUE.equals(settle)) {
                // 检出LENDING OVERDUE两种还款状态的账单的repayId
                if (StringUtils.equalsAny(repayPlan.getCurrentStatus().name(), "LENDING", "OVERDUE")) {
                    repayIdList.add(repayPlan.getRepayId());
                }
                continue;
            }
            if (stageNoList.contains(repayPlan.getStageNo())) {
                repayIdList.add(repayPlan.getRepayId());
            }
        }
        return repayIdList;
    }

}
