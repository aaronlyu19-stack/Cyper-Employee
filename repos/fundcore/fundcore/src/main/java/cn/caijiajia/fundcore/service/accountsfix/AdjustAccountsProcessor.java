package cn.caijiajia.fundcore.service.accountsfix;

import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.accountsfix.biz.AdjustAccountsReq;
import cn.caijiajia.bankgateway.common.resp.accountsfix.BaseAccountsFixResp;
import cn.caijiajia.fundcore.bo.clearing.ClearingExtraComponentBo;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.constant.CommonRespCode;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.CommTransRespCode;
import cn.caijiajia.fundcore.enums.RejectPhaseEnum;
import cn.caijiajia.fundcore.enums.RepayModeEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayPlanStatusEnum;
import cn.caijiajia.fundcore.service.fundcore.clearing.ClearingRepayRepository;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCommonHelper;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.util.IntegerMathUtil;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Joiner;
import com.google.common.collect.Range;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * @desc ：冲销 账务修复
 * @auth ：majc
 * @date ：2024/3/4
 **/
@Slf4j
@Component
public class AdjustAccountsProcessor {

    @Autowired
    private RepayPlanService repayPlanService;
    @Autowired
    private ClearingRepayRepository clearingRepayRepository;
    @Autowired
    private TransLogService transLogService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private StagePlanService stagePlanService;

    @Transactional(rollbackFor = Exception.class)
    public BaseAccountsFixResp process(AdjustAccountsReq req) {
        TransLog transLog = transLogService.selectTransLogByBizSerial(req.getBizSerial());
        TransLog reIncomeTransLog = StringUtils.isNotBlank(req.getReIncomeSerial()) ? transLogService.selectTransLogByBizSerial(req.getReIncomeSerial()) : null;
        List<String> errorMsg = checkData(transLog, reIncomeTransLog, req);
        if (CollectionUtils.isNotEmpty(errorMsg)) {
            return new BaseAccountsFixResp(CommonRespCode.PARAM_ERROR.getCode(), Joiner.on(";").join(errorMsg));
        }
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(transLog.getStageOrderNo());
        try {
            Range<Integer> range = Range.closed(transLog.getBeginStage(), transLog.getEndStage());
            List<RepayPlanItemBo> repayPlanItemBos = repayPlanService.listRepayPlan(stageOrder.getStageOrderNo(), stageOrder.getFund());
            for (RepayPlanItemBo oldItemBo : repayPlanItemBos) {
                if (range.contains(oldItemBo.getStageNo())) {
                    // 举例扣款 100
                    // 冲销 payment 入账  100 - 0
                    RepayPlanItemBo changeItemBo = writeOffPayment(oldItemBo);
                    // 转资方扣款 0 - 100
                    adjustFundDeduct(changeItemBo, oldItemBo, req, transLog);
                }
            }

            updateStageOrder(stageOrder, transLog);
            updateTransLog(req, transLog, reIncomeTransLog);

        } catch (Exception e) {
            log.warn("WriteOffAccountsProcessor,异常:{}", JSONObject.toJSONString(req), e);
            throw e;
        }
        return new BaseAccountsFixResp();
    }

    private void adjustFundDeduct(RepayPlanItemBo changeItemBo, RepayPlanItemBo oldItemBo, AdjustAccountsReq req, TransLog transLog) {
        RepayPlanItemBo secondChangeItemBo = new RepayPlanItemBo();
        BeanUtils.copyProperties(oldItemBo, secondChangeItemBo);
        ClearingExtraComponentBo clearingExtraComponentBo = ClearingCommonHelper.getClearingExtraComponentBo(secondChangeItemBo.getExtraComponent());

        if (changeItemBo.getStageNo().equals(transLog.getBeginStage())) {
            clearingExtraComponentBo.setBankAmount(req.getBankAmount());
            clearingExtraComponentBo.setRepaidBankAmount(req.getBankAmount());
            clearingExtraComponentBo.setShuheAmount(req.getShuheAmount());
            clearingExtraComponentBo.setRepaidShuHeAmount(req.getShuheAmount());
        }
        clearingExtraComponentBo.setDeductChannel(changeItemBo.getFund());
        secondChangeItemBo.setExtraComponent(JSONObject.toJSONString(clearingExtraComponentBo));
        secondChangeItemBo.setRepayMode(RepayModeEnum.ONLINE.name());
        secondChangeItemBo.setFundRepaidTime(transLog.getMerchDate());
        secondChangeItemBo.setFundStatus(ClearingRepayPlanStatusEnum.ALL_REPAY.getCode());

        clearingRepayRepository.updateRepayPlanByDueAdjust(secondChangeItemBo, changeItemBo);

        updateStagePlan(secondChangeItemBo);

    }

    private void updateStagePlan(RepayPlanItemBo fixRepayPlanBo) {
        StagePlan stagePlan = stagePlanService.getStagePlanByStage(fixRepayPlanBo.getStageOrderNo(), fixRepayPlanBo.getStageNo());
        StagePlan changeStagePlan = new StagePlan();
        changeStagePlan.setId(stagePlan.getId());
        changeStagePlan.setFundRepaidTime(fixRepayPlanBo.getFundRepaidTime());
        JSONObject jsonObject = StringUtils.isNotBlank(stagePlan.getExtraParam()) ? JSONObject.parseObject(stagePlan.getExtraParam()) : new JSONObject();
        jsonObject.putAll(JSONObject.parseObject(fixRepayPlanBo.getExtraComponent()));
        changeStagePlan.setExtraParam(jsonObject.toJSONString());
        changeStagePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.name());

        stagePlanService.updateByPrimaryKeySelective(changeStagePlan);
    }


    private void updateTransLog(AdjustAccountsReq req, TransLog transLog, TransLog reIncomeTransLog) {
        transLogService.updateTransLogSuccess(transLog.getBizSerial(), req.getReason());
        if (reIncomeTransLog != null && TransResultStatus.SUCCESS.name().equals(reIncomeTransLog.getResult())) {
            transLogService.updateTransLogFail(req.getReIncomeSerial(), req.getReason(), CommTransRespCode.ACCOUNTS_ADJUST_ERROR.getCode(), RejectPhaseEnum.REPAY_FAILED_OUT.name());
        }

    }

    private void updateStageOrder(StageOrder stageOrder, TransLog transLog) {
        if (!stageOrder.getTotalStage().equals(transLog.getEndStage())) {
            return;
        }

        StageOrder changeOrder = new StageOrder();
        changeOrder.setStageOrderNo(stageOrder.getStageOrderNo());
        changeOrder.setId(stageOrder.getId());
        changeOrder.setFundStatus(StageOrderStatus.PAY_OFF.name());
        changeOrder.setFundRepayTime(transLog.getMerchDate());
        stageOrderService.updateByPrimaryKeySelective(changeOrder);

    }

    private List<String> checkData(TransLog transLog, TransLog reIncomeTransLog, AdjustAccountsReq req) {
        List<String> errorMsg = new ArrayList<>();
        if (transLog == null) {
            errorMsg.add(String.format("%s,没有对应的交易记录", req.getBizSerial()));
            return errorMsg;
        }
        if (transLog.getResult().equals(TransResultStatus.SUCCESS.name())) {
            errorMsg.add(String.format("%s,资方扣款状态已为成功不能调账", req.getBizSerial()));
        }
        if (!transLog.getTransType().equals(TransType.REPAY.name())) {
            errorMsg.add(String.format("%s,该流水不为还款不能调账", req.getBizSerial()));
        }
        if (reIncomeTransLog == null || !TransResultStatus.SUCCESS.name().equals(reIncomeTransLog.getResult())) {
            return errorMsg;
        }
        if (!reIncomeTransLog.getStageOrderNo().equals(transLog.getStageOrderNo())) {
            errorMsg.add("RE扣款流水和资方流水订单号不相等");
        }
        return errorMsg;
    }


    private RepayPlanItemBo writeOffPayment(RepayPlanItemBo oldItemBo) {
        RepayPlanItemBo changeItemBo = new RepayPlanItemBo();

        ClearingExtraComponentBo clearingExtraComponentBo = ClearingCommonHelper.getClearingExtraComponentBo(oldItemBo.getExtraComponent());
        BeanUtils.copyProperties(oldItemBo, changeItemBo);
        if (Optional.ofNullable(changeItemBo.getActualRepaidTotalAmount()).orElse(0) > 0 && !oldItemBo.getFund().equals(clearingExtraComponentBo.getDeductChannel())) {
            changeItemBo.setDuePrincipal(changeItemBo.getOrigDuePrincipal());
            changeItemBo.setDueInterest(changeItemBo.getOrigDueInterest());
            changeItemBo.setDuePenalty(0);
            changeItemBo.setDueCharge(0);
            changeItemBo.setDueBreachOverdue(0);
            changeItemBo.setDueBreachEarlySettle(0);
            changeItemBo.setDueReduAmount(0);
            changeItemBo.setDueFee(0);
            changeItemBo.setDueTotalAmount(IntegerMathUtil.add(changeItemBo.getDuePrincipal(), changeItemBo.getDueInterest()));

            // 实结
            changeItemBo.setActualRepaidPrincipal(0);
            changeItemBo.setActualRepaidInterest(0);
            changeItemBo.setActualRepaidPenalty(0);
            changeItemBo.setActualRepaidCharge(0);
            changeItemBo.setActualRepaidBreachOverdue(0);
            changeItemBo.setActualRepaidBreachEarlySettle(0);
            changeItemBo.setActualRepaidFee(0);
            changeItemBo.setActualRepaidTotalAmount(0);
            // 更新对应未还信息
            changeItemBo.setUnpaidPrincipal(IntegerMathUtil.minus(changeItemBo.getDuePrincipal(), changeItemBo.getActualRepaidPrincipal()));
            changeItemBo.setUnpaidInterest(IntegerMathUtil.minus(changeItemBo.getDueInterest(), changeItemBo.getActualRepaidInterest()));
            changeItemBo.setUnpaidPenalty(IntegerMathUtil.minus(changeItemBo.getDuePenalty(), changeItemBo.getActualRepaidPenalty()));
            changeItemBo.setUnpaidBreachOverdue(IntegerMathUtil.minus(changeItemBo.getDueBreachOverdue(), changeItemBo.getActualRepaidBreachOverdue()));
            changeItemBo.setUnpaidBreachEarlySettle(IntegerMathUtil.minus(changeItemBo.getDueBreachEarlySettle(), changeItemBo.getActualRepaidBreachEarlySettle()));
            changeItemBo.setUnpaidFee(IntegerMathUtil.minus(changeItemBo.getDueFee(), changeItemBo.getActualRepaidFee()));
            changeItemBo.setUnpaidCharge(IntegerMathUtil.minus(changeItemBo.getDueCharge(), changeItemBo.getActualRepaidCharge()));
            changeItemBo.setUnpaidReduAmount(changeItemBo.getDueReduAmount());
            int unpaidTotalAmount = IntegerMathUtil.minus(IntegerMathUtil.add(changeItemBo.getUnpaidPrincipal(), changeItemBo.getUnpaidPenalty(), changeItemBo.getUnpaidInterest(), changeItemBo.getUnpaidBreachOverdue(),
                    changeItemBo.getUnpaidBreachEarlySettle(), changeItemBo.getUnpaidFee(), changeItemBo.getUnpaidCharge()), changeItemBo.getDueReduAmount());
            changeItemBo.setUnpaidTotalAmount(unpaidTotalAmount);
            clearingRepayRepository.updateRepayPlanByDueAdjust(changeItemBo, oldItemBo);
        }
        return changeItemBo;
    }

}
