package cn.caijiajia.repayengineapi.api;

import cn.caijiajia.loancore.common.type.TermComponentType;
import cn.caijiajia.repayengine.common.api.req.RepayTrialApiReq;
import cn.caijiajia.repayengine.common.api.resp.RepayTrialApiResp;
import cn.caijiajia.repayengineapi.bo.RepayApplyStagePlanItem;
import cn.caijiajia.repayengineapi.integration.LoanCoreClientService;
import cn.caijiajia.repayengineapi.integration.bo.PlanComponentInfo;
import cn.caijiajia.repayengineapi.integration.bo.RepayTrialReqBo;
import cn.caijiajia.repayengineapi.integration.bo.RepayTrialRespBo;
import cn.caijiajia.repayengineapi.utils.RepayMapping;
import org.apache.commons.compress.utils.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 还款试算
 * @description: 还款试算
 * @author: wuqingwu
 * @create: 2024/09/26 17:44
 */
@Service
public class RepayTrialApiService {

    @Autowired
    private LoanCoreClientService loanCoreClientService;

    /**
     * 还款试算
     * @param repayTrialApiReq 试算请求对象
     * @return 试算结果
     */
    public RepayTrialApiResp repayTrial(RepayTrialApiReq repayTrialApiReq) {

        //发起试算
        List<RepayTrialRespBo> repayTrialRespBoList = loanCoreClientService.repayTrial(RepayTrialReqBo.builder()
                .bizSerial(repayTrialApiReq.getBizSerial())
                .repayAmount(repayTrialApiReq.getRepayAmount())
                .repayDay(repayTrialApiReq.getRepayDate() == null ? new Date() : repayTrialApiReq.getRepayDate())
                .uid(repayTrialApiReq.getUid())
                .inputAmount(repayTrialApiReq.getInputAmount())
                .stagePlanItemList(buildStagePlan(repayTrialApiReq.getTrialOrderList()))
                .build());
        //试算响应
        return RepayTrialApiResp.builder()
                .repayAmount(repayTrialRespBoList.stream().mapToInt(RepayTrialRespBo::getRepayAmount).sum())
                .trialOrderList(buildTrialOrder(repayTrialRespBoList))
                .build();
    }

    /**
     * 构建试算订单结果
     * @param repayTrialRespBoList 试算结果
     * @return 试算订单结果
     */
    private List<RepayTrialApiResp.TrialOrder> buildTrialOrder(List<RepayTrialRespBo> repayTrialRespBoList) {
        return repayTrialRespBoList.stream().map(repayTrialRespBo -> {
            //分期明细
            List<RepayTrialApiResp.TrialPlan> trialPlanList = buildTrialPlan(repayTrialRespBo.getStagePlanTrialResultList());
            //子订单明细
            List<RepayTrialApiResp.SubOrder> subOrderList = RepayMapping.INSTANCE.convertSubOrders(repayTrialRespBo.getSubOrderResultList());
            return RepayTrialApiResp.TrialOrder.builder()
                    .orderNo(repayTrialRespBo.getStageOrderNo())
                    .orderRepayAmount(repayTrialRespBo.getRepayAmount())
                    .trialPlanList(trialPlanList)
                    .subOrderList(subOrderList)
                    .repayPrincipal(trialPlanList.stream().mapToInt(RepayTrialApiResp.TrialPlan::getRepayPrincipal).sum())
                    .repayInterest(trialPlanList.stream().mapToInt(RepayTrialApiResp.TrialPlan::getRepayInterest).sum())
                    .repayGuaranteeFee(trialPlanList.stream().mapToInt(RepayTrialApiResp.TrialPlan::getRepayGuaranteeFee).sum())
                    .repayPen(trialPlanList.stream().mapToInt(RepayTrialApiResp.TrialPlan::getRepayPen).sum())
                    .repayPreFee(trialPlanList.stream().mapToInt(RepayTrialApiResp.TrialPlan::getRepayPreFee).sum())
                    .repayLateFee(trialPlanList.stream().mapToInt(RepayTrialApiResp.TrialPlan::getRepayLateFee).sum())
                    .repayCompFee(trialPlanList.stream().mapToInt(RepayTrialApiResp.TrialPlan::getRepayCompFee).sum())
                    .scheduledPrincipal(trialPlanList.stream().mapToInt(RepayTrialApiResp.TrialPlan::getScheduledPrincipal).sum())
                    .scheduledInterest(trialPlanList.stream().mapToInt(RepayTrialApiResp.TrialPlan::getScheduledInterest).sum())
                    .scheduledGuaranteeFee(trialPlanList.stream().mapToInt(RepayTrialApiResp.TrialPlan::getScheduledGuaranteeFee).sum())
                    .scheduledPen(trialPlanList.stream().mapToInt(RepayTrialApiResp.TrialPlan::getScheduledPen).sum())
                    .scheduledLateFee(trialPlanList.stream().mapToInt(RepayTrialApiResp.TrialPlan::getScheduledLateFee).sum())
                    .scheduledPreFee(trialPlanList.stream().mapToInt(RepayTrialApiResp.TrialPlan::getScheduledPreFee).sum())
                    .scheduledCompFee(trialPlanList.stream().mapToInt(RepayTrialApiResp.TrialPlan::getScheduledCompFee).sum())
                    .build();
        }).collect(Collectors.toList());
    }

    /**
     * 构建试算分期结果
     * @param stagePlanTrialResultList 试算结果
     * @return 试算分期结果
     */
    private List<RepayTrialApiResp.TrialPlan> buildTrialPlan(List<RepayTrialRespBo.StagePlanTrialResult> stagePlanTrialResultList) {
        return stagePlanTrialResultList.stream().map(stagePlanTrialResult -> {
            return RepayTrialApiResp.TrialPlan.builder()
                    .planRepayAmount(stagePlanTrialResult.getRepayAmount())
                    .planNo(stagePlanTrialResult.getStagePlanNo())
                    .stageNo(stagePlanTrialResult.getStageNo())
                    .repayPrincipal(calRepayAmt(TermComponentType.PRINCIPAL,stagePlanTrialResult.getPlanComponentList()))
                    .repayInterest(calRepayAmt(TermComponentType.INTEREST,stagePlanTrialResult.getPlanComponentList()))
                    .repayGuaranteeFee(calRepayAmt(TermComponentType.GUARANTEE_FEE,stagePlanTrialResult.getPlanComponentList()))
                    .repayPen(calRepayAmt(TermComponentType.PENALTY,stagePlanTrialResult.getPlanComponentList()))
                    .repayPreFee(calRepayAmt(TermComponentType.ADV_SETTLE_FEE,stagePlanTrialResult.getPlanComponentList()))
                    .repayLateFee(calRepayAmt(TermComponentType.LATE_FEE,stagePlanTrialResult.getPlanComponentList()))
                    .repayCompFee(calRepayAmt(TermComponentType.COMPOUND,stagePlanTrialResult.getPlanComponentList()))
                    .scheduledPrincipal(calScheduledAmt(TermComponentType.PRINCIPAL,stagePlanTrialResult.getPlanComponentList()))
                    .scheduledInterest(calScheduledAmt(TermComponentType.INTEREST,stagePlanTrialResult.getPlanComponentList()))
                    .scheduledGuaranteeFee(calScheduledAmt(TermComponentType.GUARANTEE_FEE,stagePlanTrialResult.getPlanComponentList()))
                    .scheduledPen(calScheduledAmt(TermComponentType.PENALTY,stagePlanTrialResult.getPlanComponentList()))
                    .scheduledLateFee(calScheduledAmt(TermComponentType.LATE_FEE,stagePlanTrialResult.getPlanComponentList()))
                    .scheduledPreFee(calScheduledAmt(TermComponentType.ADV_SETTLE_FEE,stagePlanTrialResult.getPlanComponentList()))
                    .scheduledCompFee(calScheduledAmt(TermComponentType.COMPOUND,stagePlanTrialResult.getPlanComponentList()))
                    .build();
        }).collect(Collectors.toList());
    }

    /**
     * 计算本次还款金额
     * @param componentType 成分
     * @param planComponentList 成分集合
     * @return 指定成分金额
     */
    private Integer calRepayAmt(TermComponentType componentType, List<PlanComponentInfo> planComponentList) {
        return planComponentList.stream().filter(item -> item.getComponentsEnum() == componentType && item.getRepayAmount() != null).mapToInt(PlanComponentInfo::getRepayAmount).sum();
    }
    /**
     * 计算应还金额
     * @param componentType 成分
     * @param planComponentList 成分集合
     * @return 指定成分金额
     */
    private Integer calScheduledAmt(TermComponentType componentType, List<PlanComponentInfo> planComponentList) {
        return planComponentList.stream().filter(item -> item.getComponentsEnum() == componentType && item.getScheduledAmount() != null).mapToInt(PlanComponentInfo::getScheduledAmount).sum();
    }

    /**
     * 构建试算请求分期
     * @param trialOrderList 订单明细
     * @return 试算分期明细
     */
    private List<RepayApplyStagePlanItem> buildStagePlan(List<RepayTrialApiReq.TrialOrder> trialOrderList) {
        List<RepayApplyStagePlanItem> stagePlanItemList = Lists.newArrayList();
           trialOrderList.forEach(trialOrder -> {
              trialOrder.getPlanNoList().forEach(planNo -> {
                  stagePlanItemList.add(RepayApplyStagePlanItem.builder()
                          .stagePlanNo(planNo)
                          .stageOrderNo(trialOrder.getOrderNo())
                          .build());
              });
        });
        return stagePlanItemList;
    }
}
