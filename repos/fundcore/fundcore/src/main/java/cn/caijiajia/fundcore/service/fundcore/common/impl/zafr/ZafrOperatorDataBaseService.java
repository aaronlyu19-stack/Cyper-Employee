package cn.caijiajia.fundcore.service.fundcore.common.impl.zafr;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bankgateway.common.constant.RepayChannelEnum;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.constant.TranType;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.credit.CreditLimitBo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.LoanIncomeInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.impl.OperatorDataBaseAdapter;
import cn.caijiajia.fundcore.service.fundcore.credit.availablelimit.SrcbankCreditLimitQueryService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Slf4j
@Service
public class ZafrOperatorDataBaseService extends OperatorDataBaseAdapter {

    @Autowired
    private LoanIncomeInfoService loanIncomeInfoServicel;

    @Autowired
    private SrcbankCreditLimitQueryService creditLimitQueryService;

    /**
     * 额度调整标识
     */
    private static final String IS_ADJUST_ACCOUNT = "iSAdjustAccount";


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void doAfterIncomeNotify(IncomeNotify incomeNotify) {
        List<Integer> planNos = Lists.transform(incomeNotify.getNotifyPlans(), IncomeNotify.NotifyPlan::getStageNo);
        Date repayTime = Optional.ofNullable(incomeNotify.getRepaymentDate()).orElseGet(() -> new Date());
        List<Integer> settleAdvancePlanNos = new ArrayList<>();
        boolean isPartRepay = isPartRepay(incomeNotify);
        // 更新还款状态
        StagePlanExample example = new StagePlanExample();
        example.createCriteria().andStageOrderNoEqualTo(incomeNotify.getStageOrderNo())
                .andStageNoIn(planNos)
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        StagePlan updateStagePlan = new StagePlan();
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(incomeNotify.getStageOrderNo());
        if (!isPartRepay) {
            updateStagePlan.setHbStatus(StagePlanStatusEnum.PAY_OFF.toString());

            updateStagePlan.setHbRepaidTime(repayTime);
            //判断是否是当期提前还款
            if (planNos.size() == 1 || (planNos.size() > 1 && !order.getTotalStage().equals(Collections.max(planNos)))) {
                List<StagePlan> stagePlanList = stagePlanService.getStagePlansWithBlobs(incomeNotify.getStageOrderNo(), planNos);
                for (StagePlan stagePlan : stagePlanList) {
                    //排除最后一期结清
                    if (!order.getTotalStage().equals(planNos.get(0)) && DateUtils.compareDate(stagePlan.getRepayDate(), incomeNotify.getRepaymentDate()) > 0) {
                        //提前还款，打标后续job推送,线下的需落通知明细
                        updateStagePlan.setHbPreStatus(RepayCheckEnum.REPAY_ADVANCE.name());
                        settleAdvancePlanNos.add(stagePlan.getStageNo());
                    }
                }
            }
            stagePlanService.updateStagePlanSelective(updateStagePlan, example);
        }
        //更新交易记录表
        insertTransLog(incomeNotify, order, settleAdvancePlanNos);

        // 如果还款计划全部结清，则订单结清
        Integer maxStageNo = planNos.stream().max(Integer::compareTo).get();
        if (maxStageNo.equals(order.getTotalStage()) && !isPartRepay) {
            StageOrder updateOrder = new StageOrder();
            updateOrder.setId(order.getId());
            updateOrder.setSettleUpAt(incomeNotify.getRepaymentDate());
            updateOrder.setHbStatus(StagePlanStatusEnum.PAY_OFF.toString());
            stageOrderService.updateByPrimaryKeySelective(updateOrder);
        }

        for (IncomeNotify.NotifyPlan notifyPlan : incomeNotify.getNotifyPlans()) {
            LoanIncomeInfoLog loanIncomeInfoLog = loanIncomeInfoServicel.queryIncomeInfoByOrderNoAndStageNoAndBizSerial(notifyPlan.getStageOrderNo(), notifyPlan.getStageNo(), incomeNotify.getBizSerial());
            if (loanIncomeInfoLog == null) {
                LoanIncomeInfoLog log = new LoanIncomeInfoLog();
                log.setAmount(notifyPlan.getRealRepayAmount());
                log.setBizSeiral(incomeNotify.getBizSerial());
                log.setStage(notifyPlan.getStageNo());
                log.setStageOrderNo(notifyPlan.getStageOrderNo());
                log.setBank(incomeNotify.getBank());
                log.setDeductChannel(incomeNotify.getDeductChannel());
                log.setAssetId(order.getAssetId());
                loanIncomeInfoServicel.insertSelective(log);
            }
        }

    }

    @Override
    public void doBeforeRepayCharge(ProcessContext context) {

    }

    @Override
    public void doAfterRepayChargeSuccess(ProcessContext context) {

    }

    private boolean isPartRepay(IncomeNotify incomeNotify) {
        if (incomeNotify.getNotifyPlans().size() == 1) {
            IncomeNotify.NotifyPlan notifyPlan = incomeNotify.getNotifyPlans().get(0);
            if (StagePlanStatusEnum.LENDING.toString().equals(notifyPlan.getStatus())) {
                return true;
            }
        }
        return false;
    }

    private void insertTransLog(IncomeNotify incomeNotify, StageOrder order, List<Integer> settleAdvancePlanNos) {
        List<Integer> planNos = new ArrayList<>();
        Integer repayAmt = 0;
        Integer advanceRepayAmt = 0;
        TransLog transLog = new TransLog();
        transLog.setTransSerial(incomeNotify.getBizSerial());
        transLog.setBizSerial(incomeNotify.getBizSerial());
        transLog.setUid(order.getUid());
        transLog.setStageOrderNo(incomeNotify.getStageOrderNo());
        transLog.setDeductChannel(RepayChannelEnum.PAYMENT.name());
        transLog.setBank(incomeNotify.getBank());
        transLog.setCardNo(incomeNotify.getCardNo());
        transLog.setTransType(TransType.OFFLINE_REPAY.name());//类型：线下还款
        transLog.setSubTransType(incomeNotify.getBank() + "_" + TranType.OFFLINE_REPAY.toString());
        transLog.setResult(TransResultStatus.UNKNOWN.toString());

        TransLog advanceTransLog = new TransLog();
        String bizSerial = UUID.randomUUID().toString();
        advanceTransLog.setTransSerial(bizSerial);
        advanceTransLog.setBizSerial(bizSerial);
        advanceTransLog.setUid(order.getUid());
        advanceTransLog.setStageOrderNo(incomeNotify.getStageOrderNo());
        advanceTransLog.setDeductChannel(RepayChannelEnum.PAYMENT.name());
        advanceTransLog.setBank(incomeNotify.getBank());
        advanceTransLog.setCardNo(incomeNotify.getCardNo());
        advanceTransLog.setTransType(RepayCheckEnum.REPAY_ADVANCE.toString());//类型：提前还款
        advanceTransLog.setSubTransType(incomeNotify.getBank() + "_" + RepayCheckEnum.REPAY_ADVANCE.toString());
        advanceTransLog.setResult(TransResultStatus.SUCCESS.toString());
        advanceTransLog.setRespInfo(JSONObject.toJSONString(incomeNotify));

        if (settleAdvancePlanNos.size() > 0) {
            for (IncomeNotify.NotifyPlan notifyPlan : incomeNotify.getNotifyPlans()) {
                if (!settleAdvancePlanNos.contains(notifyPlan.getStageNo())) {
                    repayAmt += notifyPlan.getTotalAmount();
                    planNos.add(notifyPlan.getStageNo());
                } else {
                    advanceRepayAmt += notifyPlan.getTotalAmount();
                }
            }

            if (CollectionUtils.isNotEmpty(planNos)) {
                transLog.setBeginStage(Collections.min(planNos));
                transLog.setEndStage(Collections.max(planNos));
                transLog.setAmount(repayAmt);
            }

            if (CollectionUtils.isNotEmpty(settleAdvancePlanNos)) {
                advanceTransLog.setBeginStage(Collections.min(settleAdvancePlanNos));
                advanceTransLog.setEndStage(Collections.max(settleAdvancePlanNos));
                advanceTransLog.setAmount(advanceRepayAmt);
                transLogService.insertTransLog(advanceTransLog);
            }
        } else {
            for (IncomeNotify.NotifyPlan notifyPlan : incomeNotify.getNotifyPlans()) {
                repayAmt += notifyPlan.getTotalAmount();
                planNos.add(notifyPlan.getStageNo());
            }

            transLog.setBeginStage(Collections.min(planNos));
            transLog.setEndStage(Collections.max(planNos));
            transLog.setAmount(repayAmt);
        }

        if (CollectionUtils.isNotEmpty(planNos)) {
            //更新translog
            transLogService.insertTransLog(transLog);
        }
    }

    @Override
    public void doAfterLendSuccess(ProcessContext context) {
        LendTransBo lendTransBo = (LendTransBo) context.getRequestParam();
        QuotaHandleResult quotaHandleResult = lendTransBo.getLendProcess().getLendResult();
        if (quotaHandleResult == null || MapUtils.isEmpty(quotaHandleResult.getLendExtParam())) {
            log.warn("ZafrOperatorDataBaseService doAfterLendSuccess adjust account data is null");
            return;
        }
        syncFundCreditLimit(lendTransBo.getLendForm().getUid(),
                lendTransBo.getLendForm().getBank(),
                quotaHandleResult.getLendExtParam(), lendTransBo.getAssetId());
    }

    @Override
    public void doAfterLendFail(ProcessContext context) {
        LendTransBo lendTransBo = (LendTransBo) context.getRequestParam();
        QuotaHandleResult quotaHandleResult = lendTransBo.getLendProcess().getLendResult();
        if (quotaHandleResult == null || MapUtils.isEmpty(quotaHandleResult.getLendExtParam())) {
            log.warn("ZafrOperatorDataBaseService doAfterLendFail adjust account data is null");
            return;
        }
        syncFundCreditLimit(lendTransBo.getLendForm().getUid(),
                lendTransBo.getLendForm().getBank(),
                quotaHandleResult.getLendExtParam(), lendTransBo.getAssetId());
    }

    /**
     * 同步资方可用额度、授信额度
     *
     * @param uid  用户uid
     * @param bank 资方bank
     */
    private void syncFundCreditLimit(String uid, String bank, Map<String, String> lendExtParam, String assetId) {
        if (StringUtils.isBlank(lendExtParam.get(IS_ADJUST_ACCOUNT))) {
            return;
        }
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                .uid(uid).bank(bank)
                .assetId(assetId).build());
        CreditLimitBo creditLimitBo = creditLimitQueryService.getCreditLimit(bank, uid, null, assetId);

        if (creditLimitBo != null) {
            creditInfoService.updateLimitByAccountant(creditInfo,
                    creditLimitBo.getCreditLimit() == null ? null : creditLimitBo.getCreditLimit().intValue(),
                    creditLimitBo.getCreditAvailableLimit() == null ? null : creditLimitBo.getCreditAvailableLimit().intValue());
        }
    }


    @Override
    public String getBank() {
        return BankEnum.ZAFR.name();
    }
}
