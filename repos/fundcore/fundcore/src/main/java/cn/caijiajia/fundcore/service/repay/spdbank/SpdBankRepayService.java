package cn.caijiajia.fundcore.service.repay.spdbank;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.repay.bank.SpdBankRepayNotifyBo;
import cn.caijiajia.fundcore.constant.RepayExtParamConstant;
import cn.caijiajia.fundcore.domain.RepayDetailLogWithBLOBs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.common.RepayDetailLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.IntegerMathUtil;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.RepayTypeEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.*;

import static cn.caijiajia.fundcore.constant.RepayExtParamConstant.SDP_REPAY_NOTIFY_REPAY_FLOW;

/**
 * @author : majunchi
 * create at:  2022/11/9  3:34 下午
 * @description: 浦发还款服务类
 */
@Slf4j
@Component
public class SpdBankRepayService {

    @Autowired
    private RepayPlanService repayPlanService;

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Autowired
    private RepayDetailLogService repayDetailLogService;

    @Autowired
    private StageOrderService stageOrderService;

    public RepayResult buildRepayResultNotify(RepayTransBo repayTransBo) {
        RepayTypeEnum repayMode = Objects.equals(BankEnum.SPDBANK.name(), repayTransBo.getDeductChannel()) ? RepayTypeEnum.ONLINE : RepayTypeEnum.OFFLINE;

        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(repayTransBo.getOrderNo());
        List<Integer> stageNos = repayTransBo.getStageNoList();
        List<RepayPlanItemBo> repayPlanItemBos = repayPlanService.listRepayPlanByOrderNo(stageOrder.getStageOrderNo(), stageNos);
        JSONObject jsonObject = repayTransBo.getDataJson() == null ? new JSONObject() : repayTransBo.getDataJson();
        List<RepayDetailLogWithBLOBs> repayDetailLogs = repayDetailLogService.queryRepayDetailsWithBLOBS(repayTransBo.getOrderNo(), stageNos);
        SpdBankRepayNotifyBo repayNotifyBo = SpdBankRepayNotifyBo.builder().build();
        repayNotifyBo.setRpyReqNo(repayTransBo.getRepayApplyNo());
        repayNotifyBo.setLoanReqNo("SPDBANK_" + stageOrder.getStageOrderNo());
        repayNotifyBo.setReceiptNo(stageOrder.getTransSerial());
        // 宝付
        if ("BAOFOOPAY".equals(repayTransBo.getDeductChannel())) {
            repayNotifyBo.setRpyChannel("00");
        }
        // 通联
        if ("ALLINPAY".equals(repayTransBo.getDeductChannel())) {
            repayNotifyBo.setRpyChannel("01");
        }
        repayNotifyBo.setRpyType("01");
        Map<String, String> repayExtParam = repayTransBo.getRepayExtParam();
        repayNotifyBo.setTerm(stageNos.get(0).toString());

        if (Optional.ofNullable(repayTransBo.getIsMargin()).orElse(false)) {
            repayNotifyBo.setRpyCustTotalAmt("0");
            repayNotifyBo.setRpyCustPrincipal("0");
            repayNotifyBo.setRpyCustInterest("0");
            repayNotifyBo.setRpyCustPrinPenalInterest("0");
            repayNotifyBo.setRpyCustInterPenalInterest("0");
            repayNotifyBo.setRpyCustOtherAmt("0");
            repayNotifyBo.setRpyCustGuaranteeFee("0");
            repayNotifyBo.setRpyCustGuaranteePenalFee("0");
            repayNotifyBo.setRpyCustReductAmt("0");
        } else {
            repayNotifyBo.setRpyCustTotalAmt(fen2Yuan(getAmount(repayDetailLogs)));
            repayNotifyBo.setRpyCustPrincipal(fen2Yuan(getPrinciple(repayDetailLogs)));
            repayNotifyBo.setRpyCustInterest(fen2Yuan(getInterest(repayDetailLogs)));
            repayNotifyBo.setRpyCustPrinPenalInterest(fen2Yuan(getFee(repayDetailLogs)));
            repayNotifyBo.setRpyCustInterPenalInterest("0");
            repayNotifyBo.setRpyCustOtherAmt(fen2Yuan(getMerchantFee(repayDetailLogs) + getPrepaymentFee(repayDetailLogs)));
            if (RepayTypeEnum.ONLINE.equals(repayMode)) {
                repayNotifyBo.setRpyCustGuaranteeFee(fen2Yuan(getWarrantyFee(repayDetailLogs)));
            } else {
                repayNotifyBo.setRpyCustGuaranteeFee("0");
                repayNotifyBo.setRpyChannel("03");
            }
            repayNotifyBo.setRpyCustGuaranteePenalFee("0");
            repayNotifyBo.setRpyCustReductAmt(fen2Yuan(getFree(repayDetailLogs)));
        }
        RepayResult successResult = repayTransBo.getRepayResult();

        // 逾期还款
        if (TransCodeEnum.REPAY_TRIAL_V2.name().equals(repayExtParam.get(RepayExtParamConstant.SDP_TRIAL_FLAG))) {
            buildOveDueNotifyBo(repayTransBo, repayNotifyBo, repayPlanItemBos);
        } else
            // 提前结清
            if (TransCodeEnum.REPAY_TRIAL.name().equals(repayExtParam.get(RepayExtParamConstant.SDP_TRIAL_FLAG))) {
                buildAdvanceNotifyBo(repayTransBo, repayNotifyBo, repayPlanItemBos);
            } else {
                buildNormalNotifyBo(repayTransBo, repayNotifyBo, repayPlanItemBos);
            }
        Date fundRepayTime = Optional.ofNullable(successResult.getRepayTime()).orElse(new Date());
        repayNotifyBo.setRpyPostDate(DateUtils.dateToString(fundRepayTime, DateStyle.YYYY_MM_DD));
        jsonObject.put(SDP_REPAY_NOTIFY_REPAY_FLOW, repayNotifyBo);
        repayTransBo.setDataJson(jsonObject);
        return fundGatewayAdaptor.sendMsg(repayTransBo.getBank(), TransCodeEnum.REPAY_RESULT_NOTIFY, JSONObject.toJSONString(repayTransBo), RepayResult.class);

    }

    private void buildNormalNotifyBo(RepayTransBo repayTransBo, SpdBankRepayNotifyBo repayNotifyBo, List<RepayPlanItemBo> repayPlanItemBos) {
        repayNotifyBo.setRpyTotalAmt(fen2Yuan(repayPlanItemBos.stream().mapToInt(RepayPlanItemBo::getDueTotalAmount).sum()));
        repayNotifyBo.setRpyPrincipal(fen2Yuan(repayPlanItemBos.stream().mapToInt(RepayPlanItemBo::getDuePrincipal).sum()));
        repayNotifyBo.setRpyInterest(fen2Yuan(repayPlanItemBos.stream().mapToInt(RepayPlanItemBo::getDueInterest).sum()));
        repayNotifyBo.setRpyPrinPenalInterest("0");
        repayNotifyBo.setRpyInterPenalInterest("0");
        repayNotifyBo.setRpyOtherAmt("0");

    }

    private void buildAdvanceNotifyBo(RepayTransBo repayTransBo, SpdBankRepayNotifyBo repayNotifyBo, List<RepayPlanItemBo> repayPlanItemBos) {
        repayNotifyBo.setRpyType("02");
        RepayTrialResp repayTrialResp = repayTransBo.getRepayTrialResp();
        repayNotifyBo.setRpyTotalAmt(fen2Yuan(repayTrialResp.getTrialAmount()));
        repayNotifyBo.setRpyPrincipal(fen2Yuan(repayTrialResp.getPrincipal()));
        repayNotifyBo.setRpyInterest(fen2Yuan(repayTrialResp.getInterest()));
        repayNotifyBo.setRpyPrinPenalInterest("0");
        repayNotifyBo.setRpyInterPenalInterest("0");
        repayNotifyBo.setRpyOtherAmt(fen2Yuan(repayTrialResp.getAdvanceRepayFee()));

    }

    private void buildOveDueNotifyBo(RepayTransBo repayTransBo, SpdBankRepayNotifyBo repayNotifyBo, List<RepayPlanItemBo> repayPlanItemBos) {
        RepayTrialResp repayTrialResp = repayTransBo.getRepayTrialResp();
        repayNotifyBo.setRpyTotalAmt(fen2Yuan(repayTrialResp.getTrialAmount()));
        repayNotifyBo.setRpyPrincipal(fen2Yuan(repayTrialResp.getPrincipal()));
        repayNotifyBo.setRpyInterest(fen2Yuan(repayTrialResp.getInterest()));
        repayNotifyBo.setRpyPrinPenalInterest(fen2Yuan(repayTrialResp.getPenaltyInterest()));
        repayNotifyBo.setRpyInterPenalInterest("0");
        repayNotifyBo.setRpyOtherAmt("0");
        repayNotifyBo.setRpyType("03");
        if (repayTransBo.getIsMargin()) {
            repayNotifyBo.setRpyType("04");
            repayNotifyBo.setRpyChannel("03");
        }
    }


    private Integer getFree(List<RepayDetailLogWithBLOBs> repayDetailLogList) {
        return repayDetailLogList.stream().map(repayDetailLogWithBLOBs -> {
            String rsvTxt1 = repayDetailLogWithBLOBs.getRsvTxt1();
            if (StringUtils.isNotEmpty(rsvTxt1)) {
                IncomeNotify.NotifyPlan notifyPlan = JSONObject.toJavaObject(JSONObject.parseObject(rsvTxt1), IncomeNotify.NotifyPlan.class);
                return IntegerMathUtil.add(notifyPlan.getFeeFree(), notifyPlan.getWarrantyFeeFree(), notifyPlan.getInterestFree()
                        , notifyPlan.getPenaltyFree(), notifyPlan.getServiceChargeFree(), notifyPlan.getPrepaymentFeeFree(), notifyPlan.getOtherFree());
            }
            return 0;
        }).reduce(Integer::sum).orElse(0);
    }


    private Integer getFee(List<RepayDetailLogWithBLOBs> repayDetailLogList) {
        return repayDetailLogList.stream().map(detailLog -> Optional.ofNullable(detailLog.getFee()).orElse(0)).reduce(Integer::sum).orElse(0);
    }

    private Integer getPrepaymentFee(List<RepayDetailLogWithBLOBs> repayDetailLogList) {
        return repayDetailLogList.stream().map(detailLog -> Optional.ofNullable(detailLog.getPrepaymentFee()).orElse(0)).reduce(Integer::sum).orElse(0);
    }

    private Integer getMerchantFee(List<RepayDetailLogWithBLOBs> repayDetailLogList) {
        return repayDetailLogList.stream().map(detailLog -> Optional.ofNullable(detailLog.getMerchantFee()).orElse(0)).reduce(Integer::sum).orElse(0);
    }

    private Integer getWarrantyFee(List<RepayDetailLogWithBLOBs> repayDetailLogList) {
        return repayDetailLogList.stream().map(detailLog -> Optional.ofNullable(detailLog.getWarrantyFee()).orElse(0)).reduce(Integer::sum).orElse(0);
    }

    private Integer getInterest(List<RepayDetailLogWithBLOBs> repayDetailLogList) {
        return repayDetailLogList.stream().map(detailLog -> Optional.ofNullable(detailLog.getInterest()).orElse(0)).reduce(Integer::sum).orElse(0);
    }

    private Integer getPrinciple(List<RepayDetailLogWithBLOBs> repayDetailLogList) {
        return repayDetailLogList.stream().map(detailLog -> Optional.ofNullable(detailLog.getPrinciple()).orElse(0)).reduce(Integer::sum).orElse(0);
    }

    private Integer getAmount(List<RepayDetailLogWithBLOBs> repayDetailLogList) {
        return repayDetailLogList.stream().map(detailLog -> Optional.ofNullable(detailLog.getRepayAmount()).orElse(0)).reduce(Integer::sum).orElse(0);
    }

    private String fen2Yuan(Integer amt) {
        return MoneyUtil.fen2Yuan(amt).toPlainString();
    }

    private String fen2Yuan(BigDecimal amt) {
        return MoneyUtil.fen2Yuan(amt).toPlainString();
    }

}
