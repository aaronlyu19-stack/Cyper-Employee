package cn.caijiajia.fundcore.service.debt.filter;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigFundRepayRule;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.fundrepay.FundIncomePushRuleModule;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.AssetIdConstant;
import cn.caijiajia.fundcore.service.debt.DebtOrderFilterHandler;
import cn.caijiajia.fundcore.service.debt.DebtTransferContext;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 信托截止日校验
 */
@Service
public class TrustEndDateFilterHandler implements DebtOrderFilterHandler {

    @Autowired
    private Configs configs;

    @Override
    public boolean supports(List<String> debtAssetIdList, String assetId) {
        return debtAssetIdList.contains(assetId);
    }

    @Override
    public boolean handle(DebtTransferContext context) {
        FundConfigFundRepayRule fundConfigFundRepayRule = context.getFundConfigFundRepayRule();

        // 获取信托截止推送日， 先从资金配置中心获取，如果没有配置，读取confplus配置的日期
        Date trustPushIncomeDeadline = null;
        FundIncomePushRuleModule ruleModule = Optional.ofNullable(fundConfigFundRepayRule)
                .map(FundConfigFundRepayRule::getFundIncomePushRuleModule)
                .orElse(null);
        if (ruleModule != null) {
            String deadlineStr = ruleModule.getTrustPushIncomeDeadline();
            if (deadlineStr != null) {
                trustPushIncomeDeadline = DateUtils.stringToDate(deadlineStr);
            }
        } else {
            Map<String, Map<String, String>> trustAssetIdEndTime = configs.getTrustAssetIdEndTime();
            if (trustAssetIdEndTime != null && trustAssetIdEndTime.containsKey(context.getStageOrder().getFund())) {
                Map<String, String> bankMap = trustAssetIdEndTime.get(context.getStageOrder().getFund());
                if (bankMap.containsKey(context.getStageOrder().getAssetId())) {
                    String str = bankMap.get(context.getStageOrder().getAssetId());
                    trustPushIncomeDeadline = DateUtils.stringToDate(str, DateStyle.YYYY_MM_DD);
                }
            }
        }

        // 判断最后一期应还款日是否晚于截止推送日
        Date agreeRepayDate = null;
        List<RepayPlanItemBo> repayPlanItemBoList = context.getOriginRepayPlanItemBoList();
        if (!repayPlanItemBoList.isEmpty()) {
            RepayPlanItemBo maxStageItem = Collections.max(repayPlanItemBoList,
                    Comparator.comparing(RepayPlanItemBo::getStageNo));
            agreeRepayDate = maxStageItem.getAgreedRepayDate();
        }

        return DateUtils.compareDate(agreeRepayDate, trustPushIncomeDeadline) <= 0;
    }

    @Override
    public int getOrder() {
        return 10;
    }
}
