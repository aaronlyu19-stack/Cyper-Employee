package cn.sunline.cls.own.service.tfc.repay.account;

import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.*;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @Author: Xia Yu
 * @Description: 还款入账数据非负检查
 * @Date:Create: in 2023/8/11 15:56
 */
public class TFCRepayNegativeCheckFilter extends AbstractProcessFilter<ClsTxnContext<RepayIncomeReq, RepayIncomeResp>> {
    private Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private LoanCoreAppConfig loanCoreAppConfig;
    @Override
    public ExecuteStatus process(ClsTxnContext<RepayIncomeReq, RepayIncomeResp> context) {
        if (isSwitchOn()){
            // 还款计划非负校验
            this.checkNotNegative(context.getReqInfo());
        }
        return ExecuteStatus.CONTINUE;
    }

    public void checkNotNegative(RepayIncomeReq req) {
        // 还款入账请求总扣款金额非负校验
        if (lessThanZero(req.getTotalAmount()))
            RespCode.E_001.exception("还款入账请求总扣款金额非负校验失败");
        // 扣款入账明细非负校验
        this.checkRepayIncomeBos(req.getRepayIncomeBos());

    }

    private void checkRepayIncomeBos(List<IncomeBo> repayIncomeBos) {
        if (!CollectionUtils.isEmpty(repayIncomeBos)){
            for (IncomeBo repayIncomeBo : repayIncomeBos) {
                if (lessThanZero(repayIncomeBo.getAmount()))
                    RespCode.E_001.exception("扣款入账明细入账金额非负校验失败");
                if (!CollectionUtils.isEmpty(repayIncomeBo.getIncomeOrderTrialList())) {
                    this.checkIncomeOrderTrialList(repayIncomeBo.getIncomeOrderTrialList());
                }
            }
        }
    }

    private void checkIncomeOrderTrialList(List<IncomeOrderTrial> repaymentDetail) {
        for (IncomeOrderTrial incomeOrderTrial : repaymentDetail) {
            if (lessThanZero(incomeOrderTrial.getAmount()) || lessThanZero(incomeOrderTrial.getRepayAmount())
                    || lessThanZero(incomeOrderTrial.getLeftAmount()) || lessThanZero(incomeOrderTrial.getEarlySettleAmount()))
                RespCode.E_001.exception("扣款入账明细入账金额非负校验失败");
            // 入账分期明细非负检查
            if (!CollectionUtils.isEmpty(incomeOrderTrial.getIncomePlanTrialList())) {
                for (IncomePlanTrial incomePlanTrial : incomeOrderTrial.getIncomePlanTrialList()) {
                    if (lessThanZero(incomePlanTrial.getAmount()) || lessThanZero(incomePlanTrial.getRepayAmount()) || lessThanZero(incomePlanTrial.getLeftAmount()))
                        RespCode.E_001.exception("扣款入账分期明细入账金额非负校验失败");
                    // 余额成分入账分期明细校验
                    if (MapUtils.isNotEmpty(incomePlanTrial.getAdjustAmountInfoMap())) {
                        this.checkAdjustAmountInfoMap(incomePlanTrial.getAdjustAmountInfoMap());
                    }
                }
            }


        }
    }

    private void checkAdjustAmountInfoMap(Map<String, AdjustAmountInfoBo> adjustAmountInfoMap) {
        if (MapUtils.isNotEmpty(adjustAmountInfoMap)) {
            List<AdjustAmountInfoBo> adjustAmountInfoBos = adjustAmountInfoMap.keySet().stream().map(adjustAmountInfoMap::get).collect(Collectors.toList());
            if (adjustAmountInfoBos.stream().anyMatch(this::checkAdjustAmountInfo))
                RespCode.E_001.exception("扣款入账分期明细非负校验失败");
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

    private boolean isSwitchOn() {
        boolean isSwitchOn = false;
        if (Objects.nonNull(loanCoreAppConfig.getWithdrawConfig())){
            isSwitchOn = loanCoreAppConfig.getWithdrawConfig().isCheckNegativeSwitch();
        }
        return isSwitchOn;
    }
}
