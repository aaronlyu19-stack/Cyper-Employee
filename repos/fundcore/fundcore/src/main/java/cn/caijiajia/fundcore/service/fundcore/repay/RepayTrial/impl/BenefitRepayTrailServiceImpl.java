package cn.caijiajia.fundcore.service.fundcore.repay.RepayTrial.impl;

import cn.caijiajia.bankgateway.common.req.CommonRepayTrialReq;
import cn.caijiajia.bankgateway.common.resp.CommonRepayTrialResp;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.service.CommConfigConvertor;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.impl.ObtainDataFlowService;
import cn.caijiajia.fundcore.service.fundcore.repay.RepayTrial.DefaultRepayTrialService;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 标准化分润资方还款分账
 *
 * @author yuboyang
 * @date 2023/3/8
 */
@Service
@Slf4j
public class BenefitRepayTrailServiceImpl implements DefaultRepayTrialService {

    @Autowired
    private RepayPlanService repayPlanService;

    @Autowired
    protected ObtainDataFlowService obtainDataFlowService;

    @Autowired
    protected TransLogService transLogService;
    @Autowired
    private CommConfigConvertor commConfigConvertor;


    public Boolean preCheck(CommonRepayTrialReq commonRepayTrialReq) {
        return checkIsStandardBenefit(commonRepayTrialReq);
    }

    public Boolean checkIsStandardBenefit(CommonRepayTrialReq commonRepayTrialReq) {
        try {
            if (commonRepayTrialReq.getExt() != null && commonRepayTrialReq.getExt().containsKey("repayBizSerial")) {
                String repayBizSerial = commonRepayTrialReq.getExt().get("repayBizSerial").toString();
                TransLog transLogSuccessByBizSerial = transLogService.getWithBLOBsSuccessByBizSerial(repayBizSerial);
                if (!commConfigConvertor.ifBenefit(commonRepayTrialReq.getBank())) {
                    return false;
                }
                RepayResult repayResult = JSONObject.parseObject(transLogSuccessByBizSerial.getRespInfo(), RepayResult.class);
                Map<String, String> repayExts = repayResult.getRepayExts();
                return repayExts.containsKey("standardBenefit");
            }
            return false;
        } catch (Exception e) {
            log.info("试算入账异常,{}", commonRepayTrialReq, e);
            return false;
        }
    }


    @Override
    public CommonRepayTrialResp getPaymentQuery(CommonRepayTrialReq commonRepayTrialReq) {

        return getRepayInfoResp(commonRepayTrialReq);

    }

    private CommonRepayTrialResp getRepayInfoResp(CommonRepayTrialReq commonRepayTrialReq) {
        String repayBizSerial = commonRepayTrialReq.getExt().get("repayBizSerial").toString();
        TransLog transLogSuccessByBizSerial = transLogService.getWithBLOBsSuccessByBizSerial(repayBizSerial);

        if (transLogSuccessByBizSerial != null) {
            RepayResult repayResult = JSONObject.parseObject(transLogSuccessByBizSerial.getRespInfo(), RepayResult.class);
            //实还成分
            List<RepayResult.RepayStagePlan> repayStagePlanList = repayResult.getRepayStagePlanList();
            //实还总金额
            Integer amount = repayStagePlanList.stream().mapToInt(RepayResult.RepayStagePlan::getStageRepayAmount).sum();
            CommonRepayTrialResp commonRepayTrialResp = CommonRepayTrialResp.builder()
                    .orderNo(commonRepayTrialReq.getOrderNo())
                    .bank(commonRepayTrialReq.getBank())
                    .build();
            commonRepayTrialResp.setBalanceItemList(buildRepayTrialResp(repayStagePlanList, transLogSuccessByBizSerial));
            commonRepayTrialResp.setRepayAmount(amount);
            return commonRepayTrialResp;

        }
        throw new CjjClientException(ErrorResponse.REPAY_ERROR_CODE, ErrorResponse.REPAY_ERROR_MSG);
    }

    private List<CommonRepayTrialResp.BalanceItemPlan> buildRepayTrialResp(List<RepayResult.RepayStagePlan> repayStagePlans, TransLog transLogSuccessByBizSerial) {
        //本地还款计划
        List<RepayPlanItemBo> repayPlanItemBos = repayPlanService.listRepayPlan(transLogSuccessByBizSerial.getStageOrderNo(), transLogSuccessByBizSerial.getBank());
        Map<Integer, RepayPlanItemBo> repayPlanItemBoMap = repayPlanItemBos.stream().collect(Collectors.toMap(RepayPlanItemBo::getStageNo, Function.identity()));
        List<CommonRepayTrialResp.BalanceItemPlan> result = new ArrayList<>();

        for (RepayResult.RepayStagePlan repayStagePlan : repayStagePlans) {

            CommonRepayTrialResp.BalanceItemPlan build = CommonRepayTrialResp.BalanceItemPlan.builder()
                    .stage(repayStagePlan.getStageNo())
                    //实还
                    .balanceItems(buildActBalanceItems(repayStagePlan))
                    //应还
                    .currentItems(buildDueBalanceItems(repayPlanItemBoMap.get(repayStagePlan.getStageNo())))
                    .build();

            result.add(build);
        }
        return result;

    }


    //应还
    private List<CommonRepayTrialResp.BalanceItem> buildDueBalanceItems(RepayPlanItemBo repayPlanItemBo) {
        return Lists.newArrayList(new CommonRepayTrialResp.BalanceItem(ComponentsEnum.PRINCIPAL.toString(), checkOrDefault(repayPlanItemBo.getDuePrincipal())),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.FEE.toString(), checkOrDefault(repayPlanItemBo.getDueInterest())),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.INTEREST.toString(), checkOrDefault(repayPlanItemBo.getDuePenalty())),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.COMPOUND_INTEREST.toString(), 0),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.WARRANTY_FEE.toString(), checkOrDefault(repayPlanItemBo.getDueCharge())),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.LATE_FEE.toString(), 0),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.MERCHANT_FEE.toString(), 0),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.EARLY_SETTLE_FEE.toString(), checkOrDefault(repayPlanItemBo.getDueBreachEarlySettle())),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.AMOUNT.toString(), checkOrDefault(repayPlanItemBo.getDueTotalAmount())));
    }

    //实还
    private List<CommonRepayTrialResp.BalanceItem> buildActBalanceItems(RepayResult.RepayStagePlan repayStagePlan) {
        return Lists.newArrayList(new CommonRepayTrialResp.BalanceItem(ComponentsEnum.PRINCIPAL.toString(), checkOrDefault(repayStagePlan.getStageRepayPrinciple())),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.FEE.toString(), checkOrDefault(repayStagePlan.getStageRepayInterest())),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.INTEREST.toString(), checkOrDefault(repayStagePlan.getStageRepayPenalty())),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.COMPOUND_INTEREST.toString(), 0),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.WARRANTY_FEE.toString(), checkOrDefault(repayStagePlan.getStagePremium())),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.LATE_FEE.toString(), 0),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.MERCHANT_FEE.toString(), 0),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.EARLY_SETTLE_FEE.toString(), checkOrDefault(repayStagePlan.getStageRepayFee())),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.AMOUNT.toString(), checkOrDefault(repayStagePlan.getStageRepayAmount())));
    }

    private static Integer checkOrDefault(Integer val) {
        return Optional.ofNullable(val).orElse(0);
    }
}

