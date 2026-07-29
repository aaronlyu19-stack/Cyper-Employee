package cn.caijiajia.feecalculator.service.interest.impl;

import cn.caijiajia.bankgateway.common.resp.StageOrderTrialResp;
import cn.caijiajia.feecalculator.client.bankgateway.BankGateWayClient;
import cn.caijiajia.feecalculator.common.constant.ErrorCode;
import cn.caijiajia.feecalculator.common.req.LendTrialReq;
import cn.caijiajia.feecalculator.common.resp.LendTrialResp;
import cn.caijiajia.feecalculator.common.util.DateUtil;
import cn.caijiajia.feecalculator.service.interest.CalculationMethod;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.productconfig.common.constant.CalculationMethodEnum;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
@Deprecated
public class SyncWithBankService implements CalculationMethod {

    @Autowired
    private BankGateWayClient bankGateWayClient;

    @Override
    public List<LendTrialResp> getLendTrialList(LendTrialReq lendTrialReq) {
        if (lendTrialReq.getBankStageOrderBo() != null
                && lendTrialReq.getBankStageOrderBo().getStagePlans() != null) {
            //用传过来的数据，重新组装
            List<BankStagePlanBo> stagePlanBos = lendTrialReq.getBankStageOrderBo().getStagePlans();
            return buildLendTrialResp(stagePlanBos);
        } else {
            StageOrderTrialResp stageOrderTrialResp;
            try {
                stageOrderTrialResp = bankGateWayClient.queryStageOrderTrialInfo(lendTrialReq);
            }catch (Exception e){
                throw new CjjClientException(ErrorCode.ERR_CALL_LEND_TRIAL.getCode(),
                    ErrorCode.ERR_CALL_LEND_TRIAL.getValue(), e);
            }
            return buildLightAssetLendTrialResp(stageOrderTrialResp);
        }
    }

    @Override
    public CalculationMethodEnum fitMethodName() {
        return CalculationMethodEnum.SYNC_WITH_BANK;
    }


    private List<LendTrialResp> buildLightAssetLendTrialResp(StageOrderTrialResp stageOrderTrialResp) {
        List<StageOrderTrialResp.StagePlan> stagePlans = stageOrderTrialResp.getStagePlans();
        stagePlans.sort(Comparator.comparing(StageOrderTrialResp.StagePlan::getRepayDate));
        List<LendTrialResp> lendTrialResps = Lists.newArrayList();
        int stageNo = 1;
        for (StageOrderTrialResp.StagePlan stagePlan : stagePlans) {
            LendTrialResp lendTrialResp = LendTrialResp.builder()
                    .totalAmt(stagePlan.getAmount())
                    .fee(stagePlan.getInterest())
                    .repayDay(DateUtil.conver2Date(stagePlan.getRepayDate()))
                    .principal(stagePlan.getPrincipal())
                    .originalFee(stagePlan.getInterest())
                    .originalPrincipal(stagePlan.getPrincipal())
                    .warrantyFee(0)
                    .originalWarrantyFee(0)
                    .stage(stageNo++)
                    .build();
            if(CollectionUtils.isNotEmpty(stagePlan.getComponents())){
                stagePlan.getComponents().forEach(amountComponentBo -> {
                    if(ComponentsEnum.WARRANTY_FEE.toString().equals(amountComponentBo.getType())){
                        lendTrialResp.setOriginalWarrantyFee(amountComponentBo.getAmount());
                        lendTrialResp.setWarrantyFee(amountComponentBo.getAmount());
                    }
                });
            }
            lendTrialResp.setFeeRateDsp(stageOrderTrialResp.getFeeRateDsp());
            lendTrialResps.add(lendTrialResp);
        }
        return lendTrialResps;
    }

    private List<LendTrialResp> buildLendTrialResp(List<BankStagePlanBo> stagePlans) {
        List<LendTrialResp> lendTrialResps = Lists.newArrayList();

        for (BankStagePlanBo stagePlanBo : stagePlans) {
            LendTrialResp lendTrialResp = new LendTrialResp();
            lendTrialResp.setPrincipal(stagePlanBo.getPrincipal());
            lendTrialResp.setStage(stagePlanBo.getStageNo());
            lendTrialResp.setRepayDay(stagePlanBo.getRepayDate());
            lendTrialResp.setOriginalFee(stagePlanBo.getInterest());
            lendTrialResp.setFee(stagePlanBo.getInterest());
            lendTrialResp.setOriginalPrincipal(stagePlanBo.getPrincipal());
            lendTrialResps.add(lendTrialResp);

            if(CollectionUtils.isNotEmpty(stagePlanBo.getComponents())){
                List<BankStagePlanBo.BalanceItem> balanceItemList = stagePlanBo.getComponents();
                balanceItemList.forEach(balanceItem -> {
                    if(ComponentsEnum.WARRANTY_FEE.toString().equals(balanceItem.getType())){
                        lendTrialResp.setOriginalWarrantyFee(balanceItem.getAmount());
                        lendTrialResp.setWarrantyFee(balanceItem.getAmount());
                    }
                });
            }
        }

        return lendTrialResps;
    }
}
