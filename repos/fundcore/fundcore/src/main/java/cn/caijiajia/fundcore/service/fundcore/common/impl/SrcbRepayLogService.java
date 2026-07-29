package cn.caijiajia.fundcore.service.fundcore.common.impl;

import cn.caijiajia.bankgateway.common.constant.RepayChannelEnum;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.repay.HeavyAssetRepayExtraAmountBo;
import cn.caijiajia.fundcore.configuration.SrcBankConfigs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.ComponentsEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.RepayLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.credit.limit.CreditLimitService;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class SrcbRepayLogService extends RepayLogService {

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private SrcBankConfigs srcBankConfigs;

    @Autowired
    private CreditLimitService creditLimitService;
    @Autowired
    private FundStandardRepaySuccessServiceImpl fundStandardRepaySuccessService;


    @Override
    public void updateStagePlanFundStatus(RepayResult result, RepayTransBo repayTransBo) {
        if (Objects.equals(repayTransBo.getStandardRepay(), Boolean.TRUE)) {
            fundStandardRepaySuccessService.updateStagePlanFundStatus(result, repayTransBo);
            return;
        }
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(repayTransBo.getOrderNo());
        JSONObject ext = repayTransBo.getRepayReq().getExt();
        boolean ifAsset = ext != null && (RepayChannelEnum.SRCBANK.name().equals(ext.getString("channel")) || "DOCKING".equalsIgnoreCase(ext.getString("channel")));
        TransLog updateLog = new TransLog();

        if (result.getStatus() == StatusEnum.SUCCESS) {
            if (!srcBankConfigs.getOldAssetId().contains(order.getAssetId()) && ifAsset) {
                List<Integer> planNos = Optional.ofNullable(result.getPlanNos()).orElseGet(repayTransBo::getStageNoList);
                Date repayTime = Optional.ofNullable(result.getRepayTime()).orElse(new Date());

                // 更新还款计划
                updateSuccessStagePlan(result, repayTransBo, repayTime);

                // 如果还款计划全部结清，则订单结清
                Integer maxStageNo = planNos.stream().max(Integer::compareTo).get();
                if (maxStageNo.equals(repayTransBo.getRepayReq().getStagePlans().get(0).getTotalStage())) {
                    updatePayOffStageOrder(order, repayTime);
                }

                updateLog.setAmount(repayTransBo.getRepayResult().getRepayAmount().intValue());
            } else {
                BigDecimal trialAmount = repayTransBo.getRepayTrialResp().getTrialAmount();
                if (trialAmount.compareTo(BigDecimal.ZERO) == 0
                        && repayTransBo.getRepayResult().getRepayAmount() != null
                        && repayTransBo.getRepayResult().getRepayAmount() > 0) {
                    trialAmount = new BigDecimal(repayTransBo.getRepayResult().getRepayAmount());
                }
                updateLog.setAmount(MoneyUtil.yuan2Fen(trialAmount));
            }

            // 发布还款成功事件
            // 还款成功后 通过事件刷新可用额度
            creditLimitService.updateCreditLimitByEventListener(repayTransBo.getBank(), repayTransBo.getUid(), "SrcbRepayLogService", repayTransBo.getAssetId());

            updateLog.setResult(TransResultStatus.SUCCESS.toString());
            updateLog.setSerialNo(repayTransBo.getRepayApplyNo());

        } else {
            updateLog.setResult(TransResultStatus.FAILED.toString());
            updateLog.setSerialNo(repayTransBo.getRepayApplyNo());
        }

        Optional.ofNullable(result.getRetCode()).ifPresent(retCode -> updateLog.setRespCode(result.getRetCode()));
        Optional.ofNullable(result.getRetMsg()).ifPresent(retMsg -> {
            updateLog.setRespInfo(JSONObject.toJSONString(result));
            updateLog.setMessage(retMsg.length() > 45 ? retMsg.substring(0, 44) : retMsg);
        });
        updateLog.setMerchDate(new Date());
        transLogService.updateTransLogByBizSerial(updateLog, repayTransBo.getBizSerial());
    }

    private void updatePayOffStageOrder(StageOrder order, Date repayTime) {
        StageOrder updateOrder = new StageOrder();
        updateOrder.setId(order.getId());
        updateOrder.setSettleUpAt(repayTime);
        updateOrder.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
        updateOrder.setFundRepayTime(repayTime);
        stageOrderService.updateByPrimaryKeySelective(updateOrder);
    }

    /**
     * 更新stageplan 相关字段（fundStatus、fundRepaidTime）
     *
     * @param result
     * @param repayTransBo
     * @param repayTime
     */
    private void updateSuccessStagePlan(RepayResult result, RepayTransBo repayTransBo, Date repayTime) {
        String orderNo = Optional.ofNullable(result.getOrderNo()).orElseGet(() -> repayTransBo.getRepayReq().getOrderNo());
        List<Integer> planNos = Optional.ofNullable(result.getPlanNos()).orElseGet(repayTransBo::getStageNoList);

        StagePlanExample example = new StagePlanExample();
        example.createCriteria().andStageOrderNoEqualTo(orderNo).andStageNoIn(planNos).andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        StagePlan updateStagePlan = new StagePlan();
        updateStagePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
        updateStagePlan.setFundRepaidTime(repayTime);
        stagePlanService.updateStagePlanSelective(updateStagePlan, example);

        int stageNo = Collections.min(planNos);
        // 保存extraParam
        StagePlanExample extraExample = new StagePlanExample();
        extraExample.createCriteria().andStageOrderNoEqualTo(repayTransBo.getOrderNo())
                .andStageNoEqualTo(stageNo).andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        Integer principal = 0, fee = 0, interest = 0;
        if (!CollectionUtils.isEmpty(result.getComponents())) {
            Map<String, Integer> componentMap = result.getComponents().stream().collect(Collectors.toMap(BankStagePlanBo.BalanceItem::getType,BankStagePlanBo.BalanceItem::getAmount));
            principal = Optional.ofNullable(componentMap.get(ComponentsEnum.PRINCIPAL.name())).orElse(0);
            fee = Optional.ofNullable(componentMap.get(ComponentsEnum.FEE.name())).orElse(0);
            interest = Optional.ofNullable(componentMap.get(ComponentsEnum.INTEREST.name())).orElse(0);
        }
        Integer bankAmount = principal + fee + interest;
        HeavyAssetRepayExtraAmountBo heavyAssetRepayExtraAmountBo = new HeavyAssetRepayExtraAmountBo();
        heavyAssetRepayExtraAmountBo.setBankAmount(bankAmount.longValue());
        heavyAssetRepayExtraAmountBo.setShuheAmount(result.getRepayAmount() - bankAmount);
        StagePlan updateExtraStagePlan = new StagePlan();
        updateExtraStagePlan.setExtraParam(JSON.toJSONString(heavyAssetRepayExtraAmountBo));
        stagePlanService.updateStagePlanSelective(updateExtraStagePlan, extraExample);

    }

    @Override
    public String getBank() {
        return BankEnum.SRCBANK.toString();
    }

}
