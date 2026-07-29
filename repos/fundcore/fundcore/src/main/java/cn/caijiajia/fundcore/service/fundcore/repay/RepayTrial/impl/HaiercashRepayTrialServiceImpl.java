package cn.caijiajia.fundcore.service.fundcore.repay.RepayTrial.impl;

import cn.caijiajia.bankgateway.common.req.CommonRepayTrialReq;
import cn.caijiajia.bankgateway.common.resp.CommonRepayTrialResp;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.ObtainTypeEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.impl.ObtainDataFlowService;
import cn.caijiajia.fundcore.service.fundcore.repay.RepayTrial.DefaultRepayTrialService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Created by huangshimin on 2022-01-07.
 */
@Slf4j
@Service
@SupportBank(BankEnum.HAIERCASH)
public class HaiercashRepayTrialServiceImpl implements DefaultRepayTrialService {

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;


    @Autowired
    protected ObtainDataFlowService obtainDataFlowService;

    // 还款类型
    private static final String REPAY_TYPE = "repayType";
    // 还款期次
    private static final String REPAY_STAGE_LIST = "repayStageList";


    @Override
    public CommonRepayTrialResp getPaymentQuery(CommonRepayTrialReq commonRepayTrialReq) {
        CommonRepayTrialResp commonRepayTrialResp = CommonRepayTrialResp.builder()
                .orderNo(commonRepayTrialReq.getOrderNo())
                .bank(commonRepayTrialReq.getBank())
                .build();

        String orderNo = commonRepayTrialReq.getOrderNo();
        List<Integer> stageNoList = commonRepayTrialReq.getStageNoList();
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(orderNo);
        List<StagePlan> stagePlans = stagePlanService.getStagePlans(orderNo, stageNoList);
        stagePlans.sort(Comparator.comparingInt(StagePlan::getStageNo));


        // 结清调用资方的还款计划试算返回应还金额
        RepayTransBo repayTransBo = RepayTransBo.builder()
                .bank(commonRepayTrialReq.getBank())
                .loanNo(order.getLoanReceiptNo())
                .amount(commonRepayTrialReq.getTrialAmount())
                .orderNo(orderNo)
                .build();

        JSONObject dataJson = new JSONObject();
        dataJson.putAll(obtainDataFlowService.obtainDate(commonRepayTrialReq.getBank(), ObtainTypeEnum.REPAY_TRAIL, repayTransBo));

        dataJson.put(REPAY_TYPE, "REPAY_SETTLE");
        dataJson.put(REPAY_STAGE_LIST, stageNoList);

        repayTransBo.setDataJson(dataJson);

        RepayTrialResp repayTrialResp = fundGatewayAdaptor.sendMsg(repayTransBo.getBank(), TransCodeEnum.REPAY_TRIAL, JSONObject.toJSONString(repayTransBo), RepayTrialResp.class);
        if (repayTrialResp == null || !StatusEnum.SUCCESS.equals(repayTrialResp.getStatus())) {
            throw new CjjClientException(ErrorResponse.REPAY_ERROR_CODE, ErrorResponse.REPAY_ERROR_MSG);
        }

        commonRepayTrialResp.setBalanceItemList(buildRepayTrialResp(repayTrialResp, commonRepayTrialReq, stagePlans));
        commonRepayTrialResp.setRepayAmount(repayTrialResp.getTrialAmount().intValue());

        return commonRepayTrialResp;
    }

    private List<CommonRepayTrialResp.BalanceItemPlan> buildRepayTrialResp(RepayTrialResp repayTrialResp, CommonRepayTrialReq commonRepayTrialReq, List<StagePlan> localPlans) {
        List<CommonRepayTrialResp.BalanceItemPlan> balanceItemList = Lists.newArrayList();
        commonRepayTrialReq.getStageNoList().sort(Integer::compareTo);

        localPlans.sort(Comparator.comparingInt(StagePlan::getStageNo).reversed());

        Integer trialAmount = repayTrialResp.getTrialAmount().intValue();

        for (StagePlan localPlan : localPlans) {
            // 这边采取倒叙，拿还款总额依次减每期本金
            if (!Collections.min(commonRepayTrialReq.getStageNoList()).equals(localPlan.getStageNo())) {
                trialAmount -= localPlan.getPrincipal();

                buildBalanceItemPlan(localPlan.getPrincipal(), 0, 0, 0, 0, localPlan.getPrincipal(), balanceItemList, localPlan.getStageNo());

            } else {
                Integer minStagePrincipal = trialAmount - repayTrialResp.getEarlySettleFee().intValue() - repayTrialResp.getInterest().intValue() - repayTrialResp.getCompoundInterest().intValue();
                buildBalanceItemPlan(minStagePrincipal, repayTrialResp.getEarlySettleFee().intValue(), repayTrialResp.getInterest().intValue(), repayTrialResp.getCompoundInterest().intValue(), 0, trialAmount, balanceItemList, localPlan.getStageNo());
            }
        }
        return balanceItemList;
    }

    /**
     * @param principal
     * @param fee
     * @param interest
     * @param compoundInterest
     * @param penaltyFee
     * @param amount
     * @param balanceItemList
     */
    private void buildBalanceItemPlan(Integer principal, Integer fee, Integer interest, Integer compoundInterest, Integer penaltyFee, Integer amount, List<CommonRepayTrialResp.BalanceItemPlan> balanceItemList, Integer stageNo) {
        List<CommonRepayTrialResp.BalanceItem> balanceItems = Lists.newArrayList(new CommonRepayTrialResp.BalanceItem(ComponentsEnum.PRINCIPAL.toString(), principal),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.FEE.toString(), interest),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.INTEREST.toString(), penaltyFee),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.COMPOUND_INTEREST.toString(), 0),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.WARRANTY_FEE.toString(), 0),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.LATE_FEE.toString(), 0),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.MERCHANT_FEE.toString(), 0),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.EARLY_SETTLE_FEE.toString(), fee),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.AMOUNT.toString(), amount));

        List<CommonRepayTrialResp.BalanceItem> currentItems = Lists.newArrayList(new CommonRepayTrialResp.BalanceItem(ComponentsEnum.PRINCIPAL.toString(), principal),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.FEE.toString(), interest),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.INTEREST.toString(), penaltyFee),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.COMPOUND_INTEREST.toString(), 0),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.WARRANTY_FEE.toString(), 0),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.LATE_FEE.toString(), 0),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.MERCHANT_FEE.toString(), 0),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.EARLY_SETTLE_FEE.toString(), fee),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.AMOUNT.toString(), amount));


        balanceItemList.add(CommonRepayTrialResp.BalanceItemPlan.builder()
                .stage(stageNo)
                .balanceItems(balanceItems)
                .currentItems(currentItems)
                .build());
    }
}
