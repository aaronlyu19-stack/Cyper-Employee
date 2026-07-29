package cn.caijiajia.fundcore.service.fundcore.repay.pay.impl;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.config.BankInfoConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.BankInfoConfigs;
import cn.caijiajia.fundcore.service.fundcore.repay.pay.IRepaySplitAccountService;
import cn.caijiajia.payment.common.req.MulShareInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

/**
 * 分账成分标准实现
 *
 * @author liuchenglong
 * @date 2023/12/13/10:37
 */
@Service
public class RepaySplitAccountStandardServiceImpl implements IRepaySplitAccountService {

    @Autowired
    private BankInfoConfigs bankInfoConfigs;

    @Override
    public List<Integer> repaySplitAmount(RepayReq repayReq) {
        return new ArrayList<>();
    }

    @Override
    public List<MulShareInfo> mulShareInfos(RepayTransBo repayTransBo) {
        Integer shareAmount = getShareAmount(repayTransBo);
        if (Objects.isNull(shareAmount)) {
            return new ArrayList<>();
        }
        String shareCode = Optional.ofNullable(bankInfoConfigs.getBankInfoConfig())
                .map(v -> v.get(repayTransBo.getBank()))
                .map(BankInfoConfig::getPaymentShareCode)
                .orElse(null);
        return Collections.singletonList(MulShareInfo.builder().shareCode(shareCode).shareAmount(shareAmount).build());
    }

    private Integer getShareAmount(RepayTransBo repayTransBo) {
        if (Objects.nonNull(repayTransBo.getShareAmount())) {
            return repayTransBo.getShareAmount().intValue();
        }
        RepayTrialResp repayTrialResp = repayTransBo.getRepayTrialResp();
        Integer trialAmount = Optional.ofNullable(repayTrialResp)
                .map(RepayTrialResp::getTrialAmount)
                .map(BigDecimal::intValue)
                .orElse(null);
        Integer repayTotal = Optional.ofNullable(repayTransBo.getRepayReq())
                .map(RepayReq::getRepayTotal)
                .orElse(null);
        if (Objects.isNull(repayTotal) || Objects.isNull(trialAmount)) {
            return null;
        }
        return repayTotal - trialAmount;
    }
}
