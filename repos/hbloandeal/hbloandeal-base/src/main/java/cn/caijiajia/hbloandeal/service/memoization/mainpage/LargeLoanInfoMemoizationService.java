package cn.caijiajia.hbloandeal.service.memoization.mainpage;

import cn.caijiajia.hbloandeal.bo.BizTypeCode;
import cn.caijiajia.hbloandeal.bo.largeloan.LargeLoanBank;
import cn.caijiajia.hbloandeal.bo.largeloan.LargeLoanCardTypeConst;
import cn.caijiajia.hbloandeal.bo.largeloan.LargeLoanChannelInfo;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.service.memoization.AbstractMemoizationService;
import cn.caijiajia.hbloandeal.service.memoization.applycenter.IsInHugeLoanWhiteListMemoizationService;
import cn.caijiajia.hbloandeal.service.raisecredit.RaiseCreditService;
import cn.caijiajia.lendengine.common.bo.BizTypeLimit;
import cn.caijiajia.lendengine.common.bo.LimitComponent;
import lombok.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Created by Terry on 2019/5/6.
 */
@Slf4j
@Service
public class LargeLoanInfoMemoizationService extends AbstractMemoizationService<LargeLoanInfoMemoizationService.Param, LargeLoanChannelInfo> {

    @Autowired
    private RaiseCreditService raiseCreditService;
    @Autowired
    private IsInHugeLoanWhiteListMemoizationService isInHugeLoanWhiteListMemoizationService;

    @Autowired
    private Configs configs;

    @Override
    protected LargeLoanChannelInfo calculation(Param param) {
        String uid = param.getUid();
        BizTypeLimit largeLoanLimit = param.getLargeLoanLimit();
        LargeLoanChannelInfo largeLoanInfo = null;
        if (configs.getLightLoanConfig() == 1) {
            LargeLoanBank largeLoanBank = LargeLoanBank.builder().bank("ZYCFC").assetId("ZYCFC_WF").build();
            try {
                largeLoanInfo = raiseCreditService.getUserCreditLimitForLargeLoan(uid, largeLoanBank);
            } catch (Exception e) {
                log.warn("查询rc获取额度失败，进入降级逻辑", e);
                return LargeLoanChannelInfo.builder().cardType(LargeLoanCardTypeConst.DOWNGRADING).build();
            }
            if (largeLoanInfo != null && "SUCCESS".equals(largeLoanInfo.getCreditStatus())) {
                if (largeLoanLimit != null && largeLoanLimit.getLightLimit() != null && largeLoanLimit.getLightLimit().getLimit() != null && largeLoanLimit.getLightLimit().getLimit() > 0) {
                    largeLoanInfo.setBizType(BizTypeCode.LARGE_LOAN);
                    largeLoanInfo.setCardType(LargeLoanCardTypeConst.LARGE_LOAN_SECONDARY);
                    return largeLoanInfo;
                }
            }
        }

        if (largeLoanLimit != null && largeLoanLimit.getHeavyLimit() != null && largeLoanLimit.getHeavyLimit().getLimit() != null && largeLoanLimit.getHeavyLimit().getLimit() > 0) {
            LimitComponent limitComponent = largeLoanLimit.getTotalLimit();
            if (limitComponent.getLimit() != null && limitComponent.getLimit() > 0) {
                return LargeLoanChannelInfo.builder()
                        .bizType(BizTypeCode.HUGE_LOAN)
                        .cardType(LargeLoanCardTypeConst.HUGE_LOAN_SECONDARY)
                        .creditLimit(limitComponent.getLimit())
                        .availableLimit(limitComponent.getAvailableLimit()).build();
            }
        }
        if (isInHugeLoanWhiteListMemoizationService.get(uid)) {
            return LargeLoanChannelInfo.builder().cardType(LargeLoanCardTypeConst.HUGE_LOAN_RECOMMEND).build();
        }
        if (configs.getLightLoanConfig() == 1) {
            if (largeLoanInfo != null && "PROCESSING".equals(largeLoanInfo.getCreditStatus())) {
                largeLoanInfo.setCardType(LargeLoanCardTypeConst.AUTO_AUDITING);
                return largeLoanInfo;
            }
        }

        return null;
    }

    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @ToString
    @EqualsAndHashCode
    public static class Param {
        private String uid;
        private BizTypeLimit largeLoanLimit;
    }
}

