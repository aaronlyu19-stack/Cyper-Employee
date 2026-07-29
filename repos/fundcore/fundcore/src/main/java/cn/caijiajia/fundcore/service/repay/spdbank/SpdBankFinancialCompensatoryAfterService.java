package cn.caijiajia.fundcore.service.repay.spdbank;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.repay.bank.SpdBankRepayNotifyBo;
import cn.caijiajia.fundcore.domain.RepayDetailLogWithBLOBs;
import cn.caijiajia.fundcore.domain.RepayPlanExample;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayPlanStatusEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.common.RepayDetailLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.IntegerMathUtil;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.RepayTypeEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static cn.caijiajia.fundcore.constant.RepayExtParamConstant.SDP_REPAY_NOTIFY_REPAY_FLOW;

/**
 * @author : majunchi
 * create at:  2022/11/9  3:34 下午
 * @description: 浦发进出口贷后文件
 */
@Slf4j
@Component
public class SpdBankFinancialCompensatoryAfterService {

    @Autowired
    private RepayPlanService repayPlanService;

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Autowired
    private RepayDetailLogService repayDetailLogService;

    @Autowired
    private StageOrderService stageOrderService;

    public void loanAfter(Date execDate) {
        RepayPlanExample repayPlanExample = new RepayPlanExample();
        repayPlanExample.createCriteria()
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal())
                .andHbRepaidTimeBetween(new DateTime(execDate).withTimeAtStartOfDay().toDate(),
                        new DateTime(execDate).plusDays(1).withTimeAtStartOfDay().plusSeconds(-1).toDate())
                .andHbStatusEqualTo(ClearingRepayPlanStatusEnum.ALL_REPAY.getCode())
                .andActualLabelEqualTo(ClearingRepayLabelEnum.COMPENSATORY.getCode());

        List<RepayPlanItemBo> repayPlanItemBos = repayPlanService.listBlobByExample(repayPlanExample);
        for (RepayPlanItemBo itemBo : repayPlanItemBos) {
            repayResultNotify(itemBo);
        }
    }

    public void repayResultNotify(RepayPlanItemBo repayPlanItemBo) {
        RepayTypeEnum repayMode = RepayTypeEnum.OFFLINE;
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(repayPlanItemBo.getStageOrderNo());
        List<RepayDetailLogWithBLOBs> repayDetailLogs = repayDetailLogService.queryRepayDetailsWithBLOBS(stageOrder.getStageOrderNo(), Arrays.asList(repayPlanItemBo.getStageNo()));
        SpdBankRepayNotifyBo repayNotifyBo = SpdBankRepayNotifyBo.builder().build();
        repayNotifyBo.setRpyReqNo(repayDetailLogs.get(0).getIncomeSerial() + "_" + repayPlanItemBo.getStageNo());
        repayNotifyBo.setLoanReqNo("SPDBANK_" + stageOrder.getStageOrderNo());
        repayNotifyBo.setReceiptNo(stageOrder.getTransSerial());
        repayNotifyBo.setRpyType("01");
        repayNotifyBo.setTerm(repayPlanItemBo.getStageNo().toString());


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

        repayNotifyBo.setRpyTotalAmt(fen2Yuan(repayPlanItemBo.getActualRepaidTotalAmount()));
        repayNotifyBo.setRpyPrincipal(fen2Yuan(repayPlanItemBo.getActualRepaidPrincipal()));
        repayNotifyBo.setRpyInterest(fen2Yuan(repayPlanItemBo.getActualRepaidInterest()));
        repayNotifyBo.setRpyPrinPenalInterest(fen2Yuan(repayPlanItemBo.getActualRepaidPenalty()));
        repayNotifyBo.setRpyInterPenalInterest("0");
        repayNotifyBo.setRpyOtherAmt("0");
        repayNotifyBo.setRpyType("03");
        // 06：代偿后按期还款
        repayNotifyBo.setRpyType("06");
        repayNotifyBo.setRpyChannel("03");
        repayNotifyBo.setRpyPostDate(DateUtils.dateToString(repayPlanItemBo.getFundRepaidTime(), DateStyle.YYYY_MM_DD));
        RepayTransBo repayTransBo = new RepayTransBo();
        JSONObject jsonObject = repayTransBo.getDataJson() == null ? new JSONObject() : repayTransBo.getDataJson();
        jsonObject.put(SDP_REPAY_NOTIFY_REPAY_FLOW, repayNotifyBo);
        repayTransBo.setDataJson(jsonObject);
        repayTransBo.setBank(repayPlanItemBo.getFund());

        fundGatewayAdaptor.sendMsg(repayTransBo.getBank(), TransCodeEnum.REPAY_RESULT_NOTIFY, JSONObject.toJSONString(repayTransBo), RepayResult.class);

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
