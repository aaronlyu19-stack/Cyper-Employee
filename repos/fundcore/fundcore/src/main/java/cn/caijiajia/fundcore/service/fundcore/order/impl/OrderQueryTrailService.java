package cn.caijiajia.fundcore.service.fundcore.order.impl;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.repay.trial.CommonRepayTrialService;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.alibaba.fastjson.JSONArray;

import javax.annotation.Resource;
import java.util.Comparator;
import java.util.List;

/**
 * @author 胡彪
 * @date 2019-11-20
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.MIBANK)
public class OrderQueryTrailService extends CommonOrderQueryService {

    @Autowired
    private CommonRepayTrialService commonRepayTrialService;

    @Resource
    private CreditInfoService creditInfoService;
    
    @Autowired
    private Configs configs;
    
    @Autowired
    private OrderQueryService orderQueryService;

    @Override
    protected BankStageOrderBo buildBankStageOrderBo(StageOrder stageOrder, RepayPlanStoreResult repayPlanStoreResult) {
    	JSONArray codeLists = configs.getCodeList().getJSONArray(stageOrder.getFund());
    	if(codeLists!= null && codeLists.contains(repayPlanStoreResult.getRetCode())){
    		return orderQueryService.buildBankStageOrderBo(stageOrder);
        }
        String bankAccountNo = creditInfoService.obtainFundOpenId(CreditInfoCondition.builder()
                .uid(stageOrder.getUid())
                .bank(stageOrder.getFund()).assetId(stageOrder.getAssetId()).build());

        boolean settleUpFlag = false;
        if (repayPlanStoreResult.getSettleUp() != null && repayPlanStoreResult.getSettleUp()) {
            settleUpFlag = true;
        }
        RepayTransBo repayTransBo = RepayTransBo.builder().bank(stageOrder.getFund()).loanNo(stageOrder.getLoanReceiptNo())
                .bankAccountNo(bankAccountNo).orderNo(stageOrder.getStageOrderNo()).totalStage(stageOrder.getTotalStage())
                .uid(stageOrder.getUid()).settle(true).build();
        RepayTrialResp repayTrialResp = commonRepayTrialService.repayTrialV2(repayTransBo);
        int earlySettleFee = repayTrialResp.getEarlySettleFee() == null ? 0 : repayTrialResp.getEarlySettleFee().intValue();


        List<StagePlan> localPlans = stagePlanService.getStagePlanByStageOrderNo(stageOrder.getStageOrderNo());
        List<RepayPlanStoreResult.RepayPlan> fundPlans = repayPlanStoreResult.getPlans();
        fundPlans.sort(Comparator.comparingInt(RepayPlanStoreResult.RepayPlan::getStageNo));
        return BankStageOrderBo.builder()
                .orderNo(stageOrder.getStageOrderNo())
                .loanReceiptNo(stageOrder.getLoanReceiptNo())
                .accountNo(stageOrder.getAccountNo())
                .uid(stageOrder.getUid())
                .bank(stageOrder.getFund())
                .lendCardNo(stageOrder.getLendCardNo())
                .bankStatus(settleUpFlag ? StagePlanStatusEnum.PAY_OFF.toString() : stageOrder.getFundStatus())
                .earlySettleFee(earlySettleFee) //提前结清手续费
                .amount(repayTrialResp.getTrialAmount() == null ? 0 : repayTrialResp.getTrialAmount().intValue() - earlySettleFee)
                .principal(stageOrder.getAmount()) //应还款总本金
                .hbStatus(settleUpFlag ? StagePlanStatusEnum.PAY_OFF.toString() : stageOrder.getFundStatus())
                .totalStage(stageOrder.getTotalStage()) //总期数
                .createdAt(stageOrder.getCreatedAt()) //订单创建时间
                .stagePlans(buildBankStagePlanBos(localPlans, fundPlans,stageOrder)) //还呗展示的还款计划
                .assetId(stageOrder.getAssetId())
                .businessType(stageOrder.getBizType())
                .guaranteeFeePointcut(stageOrder.getGuaranteeFeePointcut())
                .build();
    }
}
