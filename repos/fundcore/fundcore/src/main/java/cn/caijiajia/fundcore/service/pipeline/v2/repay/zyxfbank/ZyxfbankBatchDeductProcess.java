package cn.caijiajia.fundcore.service.pipeline.v2.repay.zyxfbank;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.domain.TransLogExample;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.feign.repayengine.RepayEngineFeignClient;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.common.impl.ZyxfbankRepayLogService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.enums.RepayType;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.req.RepayApplySubmitReq;
import cn.caijiajia.repayengine.common.resp.RepayApplySubmitResp;
import cn.caijiajia.repayengine.common.resp.RepayComponentInfo;
import cn.caijiajia.repayengine.common.resp.StagePlanRepayComponent;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

import static java.util.stream.Collectors.toList;

@Slf4j
@Service
public class ZyxfbankBatchDeductProcess extends AutoNameProcess<RepayResult> {
    @Autowired
    private TransLogService transLogService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private RepayEngineFeignClient repayEngineFeignClient;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private ZyxfbankRepayLogService zyxfbankRepayLogService;
    @Autowired
    private Configs configs;

    @Override
    protected ProcessResult doProcess(ProcessContext<RepayResult> processContext, RepayResult result) {
        //检查是否已经推送成功
        String bizSerial = processContext.getBizSerial();
        String queryBizSerial = null;
        TransLogExample transLogExample = new TransLogExample();
        transLogExample.createCriteria().andSerialNoEqualTo(result.getRepayNo())
                .andTransTypeEqualTo(TransType.BATCH_DEDUCT.name())
                .andResultEqualTo(StatusEnum.SUCCESS.name());
        transLogExample.setOrderByClause("id desc");
        List<TransLog> transLogList = transLogService.selectTransLogs(transLogExample);
        if (CollectionUtils.isNotEmpty(transLogList)) {
            bizSerial = UUID.randomUUID().toString();
            queryBizSerial = transLogList.get(0).getBizSerial();
        }

        if (queryBizSerial == null) {
            queryBizSerial = bizSerial;
        }
        //变更配置中的明细
        setRepayResultInfo(result);

        StageOrder stageOrder = stageOrderService.getStageOrderLoanReceiptNo(result.getLoanNo());
        //通知repay RepayApplySubmitReq
        RepayApplySubmitReq applySubmitReq = buildSubmitReq(bizSerial, stageOrder, result);
        RepayApplySubmitResp repayApplySubmitResp = repayEngineFeignClient.repayApply(applySubmitReq);
        log.info("批扣通知调用repayEngine.repayApply返回结果：{}", JSONObject.toJSONString(repayApplySubmitResp));
        if (repayApplySubmitResp.getStatus().isSuccess() || repayApplySubmitResp.getStatus().isProcessing()) {
            try {
                zyxfbankRepayLogService.updateInfoByBatchAfter(bizSerial, queryBizSerial, stageOrder.getStageOrderNo(), result);
            } catch (Exception e) {
                log.warn("批扣成功更新失败", e);
            }
            processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.SUCCESS);
            return createSuccessProcessResult();
        }
        processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.PROCESS);
        return createPausedProcessResult("处理中..");
    }

    private void setRepayResultInfo(RepayResult result) {
        Map<String, Object> zyxfBankInfo = configs.getBankProperties().get(BankEnum.ZYXFBANK.toString());

        if (zyxfBankInfo.containsKey("setRepayInfo") && zyxfBankInfo.get("setRepayInfo").equals("T")) {
            if (zyxfBankInfo.containsKey(result.getLoanNo())) {
                JSONObject repayInfo = JSONObject.parseObject(zyxfBankInfo.get(result.getLoanNo()).toString());
                RepayResult.RepayStagePlan repayStagePlan = JSONObject.parseObject(repayInfo.toJSONString(), RepayResult.RepayStagePlan.class);
                log.info("批扣走配置更新明细订单数据：{}",JSONObject.toJSONString(repayStagePlan));
                List<RepayResult.RepayStagePlan> repayStagePlanList=result.getRepayStagePlanList();
                for(RepayResult.RepayStagePlan sp:repayStagePlanList){
                    if(repayStagePlan.getStageNo().equals(sp.getStageNo())){
                        sp.setStageRepayAmount(repayStagePlan.getStageRepayAmount());
                        sp.setStageRepayInterest(repayStagePlan.getStageRepayInterest());
                        sp.setStageRepayPrinciple(repayStagePlan.getStageRepayPrinciple());
                        sp.setStageRepayPenalty(repayStagePlan.getStageRepayPenalty());

                        sp.setRepaidTotalAmt(repayStagePlan.getRepaidTotalAmt());
                        sp.setRepaidInterest(repayStagePlan.getRepaidInterest());
                        sp.setRepaidPrinciple(repayStagePlan.getRepaidPrinciple());
                        sp.setRepaidPenalty(repayStagePlan.getRepaidPenalty());

                        sp.setStageStatus(repayStagePlan.getStageStatus());
                        sp.setRepaidTime(repayStagePlan.getRepaidTime());

                    }
                }
                log.info("批扣走配置更新明细数据：{}",JSONObject.toJSONString(repayStagePlanList));

            }
        }
    }


    private RepayApplySubmitReq buildSubmitReq(String bizSerial, StageOrder stageOrder, RepayResult result) {
        RepayApplySubmitReq req = RepayApplySubmitReq.builder()
                .uid(stageOrder.getUid())
                .bizSerial(bizSerial)
                .repayAmount(getRelRepayAmt(result))
                .repayType(RepayType.BY_STAGE_PLAN)
                .payItemList(buildPayItemList(result))
                .stagePlanItemList(buildStagePlanItemList(stageOrder, result))
                .repayWay(RepayWay.AUTO_DEDUCT)
                .extInfoMap(buildRepayInfoMap(stageOrder, result))
                .requestSource("ZYFRCHANNEL")
                .build();
        log.info("批扣通知调用repayEngine.repayApply请求参数：{}", JSONObject.toJSONString(req));
        return req;
    }

    private Integer getRelRepayAmt(RepayResult result) {
        return result.getRepayStagePlanList().stream().filter(plan -> result.getPlanNos().contains(plan.getStageNo())).mapToInt(RepayResult.RepayStagePlan::getStageRepayAmount).sum();
    }

    private List<RepayApplySubmitReq.StagePlanItem> buildStagePlanItemList(StageOrder stageOrder, RepayResult result) {
        List<RepayApplySubmitReq.StagePlanItem> stagePlanItems = new ArrayList<>();
        List<RepayResult.RepayStagePlan> repayStagePlanList = result.getRepayStagePlanList().stream().filter(sp -> result.getPlanNos().contains(sp.getStageNo())).collect(toList());
        for (RepayResult.RepayStagePlan plan : repayStagePlanList) {
            stagePlanItems.add(RepayApplySubmitReq.StagePlanItem.builder()
                    .stageOrderNo(stageOrder.getStageOrderNo())
                    .orderNo(stageOrder.getStageOrderNo())
                    .amount(plan.getStageRepayAmount())
                    .stageNo(plan.getStageNo())
                    .stagePlanNo(getStagePlanNo(stageOrder.getStageOrderNo(), plan.getStageNo()))
                    .build());
        }
        return stagePlanItems;
    }

    private String getStagePlanNo(String stageOrderNo, Integer stageNo) {
        StagePlan stagePlan = stagePlanService.getStagePlan(stageOrderNo, stageNo);
        if (stagePlan != null) {
            return stagePlan.getStagePlanNo();
        }
        return null;
    }

    private List<RepayApplySubmitReq.PayItem> buildPayItemList(RepayResult result) {
        //.payType(PayType.ZHONGYUAN_PAY)
        return Lists.newArrayList(RepayApplySubmitReq.PayItem.builder()
                .payInstrumentNo(result.getRepayNo())
                .payType(PayType.ZHONGYUAN_PAY)
                .payAmount(result.getRepayAmount().intValue())
                .build());
    }

    private Map<String, String> buildRepayInfoMap(StageOrder stageOrder, RepayResult result) {
        Map<String, String> extInfoMap = new HashMap<>();
        List<StagePlanRepayComponent> components = new ArrayList<>();
        for (RepayResult.RepayStagePlan plan : result.getRepayStagePlanList()) {
            RepayComponentInfo principal = RepayComponentInfo.builder().componentsEnum(ComponentsEnum.PRINCIPAL).repayAmount(plan.getStageRepayPrinciple()).totalAmount(plan.getRepaidPrinciple() != null ? plan.getRepaidPrinciple().intValue() : 0).build();
            RepayComponentInfo fee = RepayComponentInfo.builder().componentsEnum(ComponentsEnum.FEE).repayAmount(plan.getStageRepayInterest()).totalAmount(plan.getRepaidInterest() != null ? plan.getRepaidInterest().intValue() : 0).build();
            RepayComponentInfo interest = RepayComponentInfo.builder().componentsEnum(ComponentsEnum.INTEREST).repayAmount(plan.getStageRepayPenalty()).totalAmount(plan.getRepaidPenalty() != null ? plan.getRepaidPenalty().intValue() : 0).build();
            RepayComponentInfo compoundInterest = RepayComponentInfo.builder().componentsEnum(ComponentsEnum.COMPOUND_INTEREST).repayAmount(0).totalAmount(0).build();
            RepayComponentInfo warrantyFee = RepayComponentInfo.builder().componentsEnum(ComponentsEnum.WARRANTY_FEE).repayAmount(0).totalAmount(0).build();
            RepayComponentInfo amount = RepayComponentInfo.builder().componentsEnum(ComponentsEnum.AMOUNT).repayAmount(plan.getStageRepayAmount()).totalAmount(plan.getRepaidTotalAmt() != null ? plan.getRepaidTotalAmt().intValue() : 0).build();
            components.add(StagePlanRepayComponent.builder()
                    .stageNo(plan.getStageNo())
                    .stageOrderNo(stageOrder.getStageOrderNo())
                    .repayComponentInfoList(Lists.newArrayList(principal, fee, interest, compoundInterest, warrantyFee, amount))
                    .build());
        }
        extInfoMap.put("stagePlanComponentList", JSONObject.toJSONString(components));
        return extInfoMap;
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
