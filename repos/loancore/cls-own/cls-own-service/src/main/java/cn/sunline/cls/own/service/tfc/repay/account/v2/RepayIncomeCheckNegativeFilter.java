package cn.sunline.cls.own.service.tfc.repay.account.v2;

import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import cn.sunline.cls.base.service.context.repay.ClsRepayContext;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.AdjustAmountInfoBo;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.IncomeOrderTrial;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.IncomePlanTrial;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.v2.*;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @Author: Xia Yu
 * @Description: 还款入账数据非负检查
 * @Date:Create: in 2023/8/11 17:41
 */
public class RepayIncomeCheckNegativeFilter extends AbstractProcessFilter<ClsRepayContext<RepayIncomeV2Req, RepayIncomeV2Resp>> {
    @Autowired
    private LoanCoreAppConfig loanCoreAppConfig;
    @Override
    public ExecuteStatus process(ClsRepayContext<RepayIncomeV2Req, RepayIncomeV2Resp> context) {
        if (isSwitchOn()){
            // 还款参数非负校验
            this.checkNotNegative(context.getReqInfo());
        }
        return ExecuteStatus.CONTINUE;
    }

    private boolean isSwitchOn() {
        boolean isSwitchOn = false;
        if (Objects.nonNull(loanCoreAppConfig.getWithdrawConfig())){
            isSwitchOn = loanCoreAppConfig.getWithdrawConfig().isCheckNegativeSwitch();
        }
        return isSwitchOn;
    }

    public void checkNotNegative(RepayIncomeV2Req req) {
        // 还款后订单终态信息非负校验
        if (MapUtils.isNotEmpty(req.getRepaymentLoanResults())) {
            this.checkRepaymentLoanResults(req.getRepaymentLoanResults(), req);
        }
        // 扣款入账明细(试算前)非负校验
        if (CollectionUtils.isNotEmpty(req.getIncomeDetails())) {
            this.checkIncomeDetails(req.getIncomeDetails(), req);
        }
        // 扣款入账明细(试算后)非负校验
        if (CollectionUtils.isNotEmpty(req.getRepaymentDetails())) {
            this.checkRepaymentDetails(req.getRepaymentDetails(), req);
        }

    }

    private void checkIncomeDetails(List<IncomeDetail> incomeDetails, RepayIncomeV2Req req) {
        if (incomeDetails.stream().anyMatch(e -> this.lessThanZero(e.getRepayAmount())))
            RespCode.E_001.exception(String.format("流水号:%s,扣款入账明细(试算前)非负校验失败", req.getOrigExtBizOrderId()));
    }

    private void checkRepaymentLoanResults(Map<String, RepaymentLoanResult> repaymentLoanResults, RepayIncomeV2Req req) {
        if (MapUtils.isNotEmpty(repaymentLoanResults)) {
            List<RepaymentLoanResult> loanResults = repaymentLoanResults.keySet().stream().map(repaymentLoanResults::get).collect(Collectors.toList());
            boolean anyMatch;
            anyMatch = loanResults.stream().anyMatch(e -> (lessThanZero(e.getOrderLimitAmt())|| lessThanZero(e.getRefundAmount())));
            if (anyMatch) {
                RespCode.E_001.exception(String.format("流水号:%s,还款后订单终态信息非负校验失败", req.getOrigExtBizOrderId()));
            }
        }
    }

    private void checkRepaymentDetails(List<RepaymentDetail> repaymentDetails, RepayIncomeV2Req req) {
        for (RepaymentDetail repaymentDetail : repaymentDetails) {
            if (CollectionUtils.isNotEmpty(repaymentDetail.getRepaymentOrderInfos())) {
                for (IncomeOrderTrial incomeOrderTrial : repaymentDetail.getRepaymentOrderInfos()) {
                    if (lessThanZero(incomeOrderTrial.getAmount()) || lessThanZero(incomeOrderTrial.getRepayAmount())
                            || lessThanZero(incomeOrderTrial.getLeftAmount()) || lessThanZero(incomeOrderTrial.getEarlySettleAmount()))
                        RespCode.E_001.exception(String.format("流水号:%s,还款入账试算入账明细订单金额非负校验失败", req.getOrigExtBizOrderId()));
                    // 入账分期明细非负检查
                    if (CollectionUtils.isNotEmpty(incomeOrderTrial.getIncomePlanTrialList())) {
                        for (IncomePlanTrial incomePlanTrial : incomeOrderTrial.getIncomePlanTrialList()) {
                            if (lessThanZero(incomePlanTrial.getAmount()) || lessThanZero(incomePlanTrial.getRepayAmount()) || lessThanZero(incomePlanTrial.getLeftAmount()))
                                RespCode.E_001.exception(String.format("流水号:%s,还款入账试算分期明细非负检查失败", req.getOrigExtBizOrderId()));
                            // 余额成分入账分期明细校验
                            if (MapUtils.isNotEmpty(incomePlanTrial.getAdjustAmountInfoMap())) {
                                this.checkAdjustAmountInfoMap(incomePlanTrial.getAdjustAmountInfoMap(), req);
                            }
                        }
                    }


                }
            }
        }
    }

    private void checkAdjustAmountInfoMap(Map<String, AdjustAmountInfoBo> adjustAmountInfoMap, RepayIncomeV2Req req) {
        if (MapUtils.isNotEmpty(adjustAmountInfoMap)) {
            List<AdjustAmountInfoBo> adjustAmountInfoBos = adjustAmountInfoMap.keySet().stream().map(adjustAmountInfoMap::get).collect(Collectors.toList());
            if (adjustAmountInfoBos.stream().anyMatch(this::checkAdjustAmountInfo))
                RespCode.E_001.exception(String.format("流水号:%s,还款试算余额成分入账分期明细非负检查失败", req.getOrigExtBizOrderId()));
        }
    }

    private boolean checkAdjustAmountInfo(AdjustAmountInfoBo adjustAmountInfoBo) {
        ArrayList<BigDecimal> bigDecimals = Lists.newArrayList();
        bigDecimals.add(adjustAmountInfoBo.getRepayValue());
        bigDecimals.add(adjustAmountInfoBo.getPreValue());
        bigDecimals.add(adjustAmountInfoBo.getPostValue());
        bigDecimals.add(adjustAmountInfoBo.getPreLeftValue());
        bigDecimals.add(adjustAmountInfoBo.getPostLeftValue());
        return bigDecimals.stream().anyMatch(this::lessThanZero);
    }

    private boolean lessThanZero(BigDecimal value) {
        if (value == null) {
            return false;
        }
        return value.compareTo(BigDecimal.ZERO) < 0;
    }

    private boolean lessThanZero(Integer value) {
        if (value == null) {
            return false;
        }
        return value < 0;
    }

}
