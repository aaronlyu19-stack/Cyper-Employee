package cn.caijiajia.fundcore.service.standard.notify.batch.xwbank;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.clearing.ClearingRepaySuccessContext;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.SplitAmountConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.enums.clearing.ClearingBizType;
import cn.caijiajia.fundcore.service.fundcore.clearing.handler.ClearingRepayHandlerFactory;
import cn.caijiajia.fundcore.service.fundcore.common.CreditChangeService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.credit.limit.CreditLimitService;
import cn.caijiajia.fundcore.service.fundcore.repay.message.xwbank.XwbankBatchDeductStageDetail;
import cn.caijiajia.fundcore.service.standard.bo.NotifyResultBo;
import cn.caijiajia.fundcore.service.standard.notify.batch.FundStandNotifyUpdateService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author liuchenglong
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.XWBANK)
public class XwbankBatchDeductUpdateServiceImpl implements FundStandNotifyUpdateService {

    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private CreditChangeService creditChangeService;
    @Autowired
    private CreditLimitService creditLimitService;
    @Autowired
    private ClearingRepayHandlerFactory clearingRepayHandlerFactory;
    @Autowired
    private StageOrderService stageOrderService;

    private static final String YES = "1";
    private static final String SETTLE_ADVANCE = "settleAdvance";

    private static final String OVERPAY = "overRepay";
    private static final int TWO = 2;


    @Override
    public boolean handleStagePlanAndPayPlan(NotifyResultBo notifyResult, StageOrder stageOrder) {
        boolean dealFlag = true;
        try {
            Map<String, String> repayExts = notifyResult.getRepayExts();
            String detailStr = repayExts.get("details");
            List<XwbankBatchDeductStageDetail> bankStageList = JSON.parseArray(detailStr, XwbankBatchDeductStageDetail.class);
            Date repayDate = notifyResult.getRepayTime() != null ? notifyResult.getRepayTime() : new Date();
            // 更新还款计划
            updateStagePlan(notifyResult, stageOrder, bankStageList, repayExts, repayDate);
            int maxStageNo = notifyResult.getRepayStagePlanList()
                    .stream().mapToInt(RepayResult.RepayStagePlan::getStageNo).max().orElse(0);
            if (stageOrder.getTotalStage() == maxStageNo) {
                // 含最后一期，则订单对资结清
                stageOrderService.updateLendingOrderFundStatusToPayOff(stageOrder.getStageOrderNo(), repayDate);
            }
            log.info("二清更新还款计划开始stageOrder:{}", notifyResult.getLoanNo());
            // 二清
            clearingRepayHandlerFactory.findHandler(ClearingBizType.REPAY_SUCCESS)
                    .handle(ClearingRepaySuccessContext.builder()
                            .repayTransBo(RepayTransBo.builder()
                                    .bank(stageOrder.getFund())
                                    .assetId(stageOrder.getAssetId())
                                    .orderNo(stageOrder.getStageOrderNo())
                                    .bizSerial(notifyResult.getTransLogBizSerial())
                                    .stageNoList(notifyResult.getPlanNos())
                                    .repayReq(RepayReq.builder().bizSerial(notifyResult.getTransLogBizSerial()).build())
                                    .repayTrialResp(getRepayTrialResp(bankStageList))
                                    .repayResult(notifyResult)
                                    .dataJson(new JSONObject().fluentPut("batchDeduct", true))
                                    .build())
                            .build());
            // 还款成功后 通过事件刷新可用额度
            creditLimitService.updateCreditLimitByEventListener(stageOrder.getFund(), stageOrder.getUid(),  "handleFundSuccess",stageOrder.getAssetId());
            // 调用资方额度接口，刷新额度并发送消息
            creditChangeService.syncCreditLimitByRepay(stageOrder.getUid(), stageOrder.getFund(),stageOrder.getAssetId());
        } catch (Exception e) {
            dealFlag = false;
            log.warn("{}还款计划更新失败，{},{}", notifyResult.getBank(), e.getMessage(), JSON.toJSONString(stageOrder.getStageOrderNo()));
        }
        return dealFlag;
    }

    private RepayTrialResp getRepayTrialResp(List<XwbankBatchDeductStageDetail> bankStageList) {
        RepayTrialResp repayTrialResp = RepayTrialResp.builder().build();
        if (CollectionUtils.isEmpty(bankStageList)) {
            return repayTrialResp;
        }
        bankStageList = bankStageList.stream().filter(Objects::nonNull).collect(Collectors.toList());
        Map<String, Object> extraParam = new HashMap<>(4);
        // 1.由于存在提前逾期结清的情况，bankStageList会变成两条数据，第一条为逾期数据，第二天为提前结清缩期数据；
        //   而最后repay_plan拓展参数只会落在逾期那期
        // 2.而单期还款和提前结清只会有一条数据；
        // 为了兼容以上两种情况，相关费用修改为多期之和
        extraParam.put("platformGuaranteeFeeAmnt", bankStageList.stream()
                .mapToInt(bankStage -> yuan2FenInt(bankStage.getParterFee()))
                .sum());
        extraParam.put("overGuaranteeFeeAmnt", bankStageList.stream()
                .mapToInt(bankStage -> yuan2FenInt(bankStage.getParnerOverPayFee()))
                .sum());
        repayTrialResp.setExtraParam(extraParam);
        repayTrialResp.setTrialAmount(new BigDecimal(bankStageList.stream()
                .mapToInt(bankStage -> yuan2FenInt(bankStage.getTotalAmount()))
                .sum()));
        return repayTrialResp;
    }

    private void updateStagePlan(NotifyResultBo notifyResult, StageOrder stageOrder,
                                 List<XwbankBatchDeductStageDetail> bankStageList,
                                 Map<String, String> repayExts, Date repayDate) {
        List<RepayResult.RepayStagePlan> repayStagePlanList = notifyResult.getRepayStagePlanList()
                .stream().sorted(Comparator.comparing(RepayResult.RepayStagePlan::getStageNo))
                .collect(Collectors.toList());
        if (Objects.equals(repayExts.get(SETTLE_ADVANCE), YES)) {
            // 提前结清
            XwbankBatchDeductStageDetail bankStage = bankStageList.get(0);
            updateStagePlanForSettleAdvance(repayStagePlanList, stageOrder, repayDate, bankStage);
            return;
        }
        if (Objects.equals(repayExts.get(OVERPAY), YES) && bankStageList.size() == TWO) {
            // 逾期提前结清：逾期还款，且资方给的分期数据为2条
            // 资方所给分期：第一条为单期的逾期数据，期数为对应当当期的期数；第二条是提前结清的缩期数据，期数不是真实期数
            RepayResult.RepayStagePlan overRepayStagePlan = repayStagePlanList.get(0);
            int overRepayStageNo = overRepayStagePlan.getStageNo();
            updateStagePlanForNormal(overRepayStagePlan, stageOrder, repayDate, bankStageList.get(0));
            List<RepayResult.RepayStagePlan> settleAdvanceStagePlanList = repayStagePlanList.stream()
                    .filter(v -> !Objects.equals(v.getStageNo(), overRepayStageNo)).collect(Collectors.toList());
            updateStagePlanForSettleAdvance(settleAdvanceStagePlanList, stageOrder, repayDate, bankStageList.get(1));
            return;
        }
        // 逾期还款，正常还款
        Map<String, XwbankBatchDeductStageDetail> bankStageMap = bankStageList.stream()
                .collect(Collectors.toMap(XwbankBatchDeductStageDetail::getTenorNo, Function.identity()));
        repayStagePlanList.forEach(stagePlan -> {
            XwbankBatchDeductStageDetail bankStage = bankStageMap.get(String.valueOf(stagePlan.getStageNo()));
            updateStagePlanForNormal(stagePlan, stageOrder, repayDate, bankStage);
        });
    }

    private void updateStagePlanForSettleAdvance(List<RepayResult.RepayStagePlan> repayStagePlanList,
                                                 StageOrder stageOrder, Date repayDate,
                                                 XwbankBatchDeductStageDetail bankStage) {
        for (int i = 0; i < repayStagePlanList.size(); i++) {
            RepayResult.RepayStagePlan stagePlan = repayStagePlanList.get(i);
            StagePlanExample example = getLendingStagePlanExample(stageOrder.getStageOrderNo(), stagePlan.getStageNo());
            StagePlan updateStagePlan = new StagePlan();
            updateStagePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
            updateStagePlan.setFundRepaidTime(repayDate);
            updateStagePlan.setActualAmount(stagePlan.getStageRepayAmount());

            if (i == 0) {
                // 首期设置settle start 和 拓展参数
                updateStagePlan.setIsSettleUpStart("settle start");
                updateStagePlan.setExtraParam(getExtParam(bankStage));
            }
            stagePlanService.updateStagePlanSelective(updateStagePlan, example);
        }
    }

    private void updateStagePlanForNormal(RepayResult.RepayStagePlan repayStagePlan,
                                          StageOrder stageOrder, Date repayDate,
                                          XwbankBatchDeductStageDetail bankStage) {
        StagePlanExample example = getLendingStagePlanExample(stageOrder.getStageOrderNo(), repayStagePlan.getStageNo());
        StagePlan updateStagePlan = new StagePlan();
        updateStagePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
        updateStagePlan.setFundRepaidTime(repayDate);
        updateStagePlan.setActualAmount(repayStagePlan.getStageRepayAmount());

        updateStagePlan.setExtraParam(getExtParam(bankStage));
        stagePlanService.updateStagePlanSelective(updateStagePlan, example);
    }

    private StagePlanExample getLendingStagePlanExample(String stageOrderNo, Integer stageNo) {
        StagePlanExample example = new StagePlanExample();
        example.createCriteria()
                .andStageOrderNoEqualTo(stageOrderNo)
                .andStageNoEqualTo(stageNo)
                .andFundStatusEqualTo(StagePlanStatusEnum.LENDING.name());
        return example;
    }

    private int yuan2FenInt(String yuan) {
        if (StringUtils.isBlank(yuan)) {
            return 0;
        }
        return new BigDecimal(yuan).movePointRight(2).intValue();
    }

    private String getExtParam(XwbankBatchDeductStageDetail bankStage) {
        if (Objects.isNull(bankStage)) {
            return null;
        }
        // shuheAmount（保费） = 还款平台费用 + 还款平台罚费
        int shuheAmount = yuan2FenInt(bankStage.getParterFee()) + yuan2FenInt(bankStage.getParnerOverPayFee());
        // bankAmount = 还款总额 - shuheAmount
        int bankAmount = yuan2FenInt(bankStage.getTotalAmount()) - shuheAmount;
        JSONObject jsonObject = new JSONObject();
        jsonObject.put(SplitAmountConstant.BANK_AMOUNT, bankAmount);
        jsonObject.put(SplitAmountConstant.SHUHE_AMOUNT, shuheAmount);
        return jsonObject.toJSONString();
    }
}
