package cn.caijiajia.fundcore.service.standard.benefit.handler;

import cn.caijiajia.bankgateway.common.req.CommonRepayTrialReq;
import cn.caijiajia.bankgateway.common.resp.CommonRepayTrialResp;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.repay.BatchDeductAmountItemBo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCheckHelper;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.standard.benefit.assembler.BenefitPlanAmountItemAssembler;
import cn.caijiajia.fundcore.service.standard.benefit.assembler.BenefitPlanAmountItemAssemblerFactory;
import cn.caijiajia.fundcore.util.CommDefaultValUtil;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;


@Slf4j
@Service
public class BaseFundStandardBenefitIncomeHandler implements FundStandardBenefitIncomeHandler {
    @Autowired
    protected ClearingCheckHelper clearingCheckHelper;
    @Autowired
    protected TransLogService transLogService;
    @Autowired
    protected BenefitPlanAmountItemAssemblerFactory benefitPlanAmountItemAssemblerFactory;
    @Autowired
    protected StageOrderService stageOrderService;

    @Override
    public void recordRepayDetail(RepayTransBo repayTransBo) {

    }


    @Override
    public TransLog checkStandRepayIncome(CommonRepayTrialReq commonRepayTrialReq) {
        try {
            if (commonRepayTrialReq.getExt() == null || !commonRepayTrialReq.getExt().containsKey("repayBizSerial")) {
                return null;
            }
            String repayBizSerial = commonRepayTrialReq.getExt().get("repayBizSerial").toString();
            if (!clearingCheckHelper.ifStandardBenefitNotifyBanks(commonRepayTrialReq.getBank())) {
                return null;
            }

            TransLog transLog = transLogService.selectTransLogByBizSerial(repayBizSerial);
            RepayResult repayResult = JSONObject.parseObject(transLog.getRespInfo(), RepayResult.class);
            List<RepayResult.RepayStagePlan> repayStagePlanList = repayResult.getRepayStagePlanList();
            if (CollectionUtils.isNotEmpty(repayStagePlanList)) {
                return transLog;
            }
        } catch (Exception e) {
            log.warn("BaseFundStandardBenefitIncomeHandler,CommonRepayTrial异常,{}", JSONObject.toJSONString(commonRepayTrialReq), e);
        }
        return null;
    }


    @Override
    public CommonRepayTrialResp buildRepayIncome(CommonRepayTrialReq commonRepayTrialReq,TransLog transLog) {
        RepayResult repayResult = JSONObject.parseObject(transLog.getRespInfo(), RepayResult.class);
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(transLog.getStageOrderNo());

        BenefitPlanAmountItemAssembler assembler = benefitPlanAmountItemAssemblerFactory.findAssembler(repayResult);
        List<BatchDeductAmountItemBo> batchDeductAmountItemBoList = assembler.assembleAmountItem(stageOrder, repayResult);
        Integer repayAmount = batchDeductAmountItemBoList.stream().map(v -> Optional.ofNullable(v.getActualAmountItem().getTotalAmount()).orElse(0)).reduce(Integer::sum).orElse(0);

        if (!repayAmount.equals(transLog.getAmount())) {
            log.info("流水{},入账金额{},扣款金额:{}", transLog.getBizSerial(), repayAmount, transLog.getAmount());
            throw new CjjClientException(ErrorResponse.REPAY_ERROR_CODE, "入账金额校验失败！");
        }
        List<CommonRepayTrialResp.BalanceItemPlan> balanceItemList = buildBalanceItemList(batchDeductAmountItemBoList);
        return CommonRepayTrialResp.builder()
                .orderNo(commonRepayTrialReq.getOrderNo())
                .repayAmount(repayAmount)
                .bank(commonRepayTrialReq.getBank())
                .balanceItemList(balanceItemList)
                .build();
    }

    private List<CommonRepayTrialResp.BalanceItemPlan> buildBalanceItemList(List<BatchDeductAmountItemBo> batchDeductAmountItemBoList) {

        return batchDeductAmountItemBoList.stream().map( v ->
                    CommonRepayTrialResp.BalanceItemPlan.builder()
                    .stage(v.getStageNo())
                    .balanceItems(buildTransInfoBalanceItem(v.getActualAmountItem()))
                    .currentItems(buildTransInfoBalanceItem(v.getDueAmountItem()))
                    .build()
                )
                .collect(Collectors.toList());
    }

    private List<CommonRepayTrialResp.BalanceItem> buildTransInfoBalanceItem(BatchDeductAmountItemBo.AmountItemBo actualAmountItem) {
        List<CommonRepayTrialResp.BalanceItem> balanceItems = Lists.newArrayList();
        //本金
        CommonRepayTrialResp.BalanceItem principalItem = new CommonRepayTrialResp.BalanceItem(ComponentsEnum.PRINCIPAL.toString(), CommDefaultValUtil.defaultInt(actualAmountItem.getPrincipal()));
        //利息
        CommonRepayTrialResp.BalanceItem feeItem = new CommonRepayTrialResp.BalanceItem(ComponentsEnum.FEE.toString(),  CommDefaultValUtil.defaultInt(actualAmountItem.getInterest()));
        //罚息
        CommonRepayTrialResp.BalanceItem interestItem = new CommonRepayTrialResp.BalanceItem(ComponentsEnum.INTEREST.toString(), CommDefaultValUtil.defaultInt(actualAmountItem.getPenalty()));
        //复利
        CommonRepayTrialResp.BalanceItem compoundItem = new CommonRepayTrialResp.BalanceItem(ComponentsEnum.COMPOUND_INTEREST.toString(), 0);
        //保费
        CommonRepayTrialResp.BalanceItem warrantyItem = new CommonRepayTrialResp.BalanceItem(ComponentsEnum.WARRANTY_FEE.toString(), CommDefaultValUtil.defaultInt(actualAmountItem.getCharge()));

        CommonRepayTrialResp.BalanceItem earlySettleFee = new CommonRepayTrialResp.BalanceItem(ComponentsEnum.EARLY_SETTLE_FEE.toString(), CommDefaultValUtil.defaultInt(actualAmountItem.getBreachEarlySettle()));
        //总额
        CommonRepayTrialResp.BalanceItem amountItem = new CommonRepayTrialResp.BalanceItem(ComponentsEnum.AMOUNT.toString(), CommDefaultValUtil.defaultInt(actualAmountItem.getTotalAmount()));

        balanceItems.addAll(Lists.newArrayList(principalItem, feeItem, interestItem, compoundItem, warrantyItem, earlySettleFee,amountItem));
        return balanceItems;
    }

    @Override
    public boolean support(String bank) {
        return false;
    }
}
