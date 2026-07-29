package cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.entrance.prefilter;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigFundRepayRule;
import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundconfig.common.workshop.constant.PushRuleEnum;
import cn.caijiajia.fundcore.bo.standincomenotify.StandIncomeNotifyContext;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.enums.BankPlanStatusEnum;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.enums.standincomenotify.StandIncomeSceneType;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.resource.ResourceMappingTool;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.sunline.feignclient.constants.SubBnpTypeEnum;
import cn.sunline.feignclient.model.tnq.LoanSubBnpNewItemFeign;
import cn.sunline.feignclient.model.tnq.bill.LoanTermNewItemFeignV2;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * @author liuhai
 * @Date : 2025/4/16
 */
@Slf4j
@Service
public class StandIncomePrincipalInterestWarrantOnePreFilter implements StandIncomeNotifyPreFilter{
    @Autowired
    private ResourceMappingTool resourceMappingTool;
    @Override
    public List<StandIncomeNotifyContext.StageIncomePlanBo> filter(StandIncomeNotifyContext context) {
        context.getSceneType().add(StandIncomeSceneType.PRINCIPAL_INTEREST_PAY_OFF);

        List<StandIncomeNotifyContext.StageIncomePlanBo> stageIncomePlanBos = new ArrayList<>();
        for (IncomeNotify.NotifyPlan notifyPlan : context.getIncomeNotify().getNotifyPlans()) {
            if (filterNormalPayOffPlan(notifyPlan)) {
                stageIncomePlanBos.add(StandIncomeNotifyContext.StageIncomePlanBo.builder()
                        .stageNo(notifyPlan.getStageNo())
                        .notifyPlan(notifyPlan)
                        .incomeSceneType(StandIncomeSceneType.NORMAL_PAY_OFF)
                        .build());
                continue;
            }
            if (filterPriIntWPayOffPlan(notifyPlan,context.getStageOrder())) {
                stageIncomePlanBos.add(StandIncomeNotifyContext.StageIncomePlanBo.builder()
                        .stageNo(notifyPlan.getStageNo())
                        .notifyPlan(notifyPlan)
                        .incomeSceneType(StandIncomeSceneType.PRINCIPAL_INTEREST_GUARANTEE_FEE_1_PAY_OFF)
                        .build());
            }
        }
        return stageIncomePlanBos;
    }

    @Override
    public boolean support(StandIncomeNotifyContext context) {
        if (context.isFundConfigCheckFlag()) {
            // 灰度内，资方本息结清推送资方入账
            FundConfigFundRepayRule fundConfigFundRepayRule = context.getFundConfigFundRepayRule();
            String pushWhenFundSettle = fundConfigFundRepayRule.getFundIncomePushRuleModule().getPushWhenFundSettle();
            return PushRuleEnum.PUSH_WHEN_FUND_PIG1_SETTLE.name().equals(pushWhenFundSettle);
        }
        List<String> checkItems = context.getCheckItems();
        return checkItems.contains(RepayCheckEnum.PRINCIPAL_INTEREST_PAY_OFF_PUSH_FUND.name());

    }

    @Override
    public PreFilterScene scene() {
        return PreFilterScene.PRINCIPAL_INTEREST_GUARANTEE_FEE_1_PAY_OFF;
    }

    /**
     * 过滤本息保1结清的分期
     * @param notifyPlan
     * @return
     */
    private boolean filterPriIntWPayOffPlan(IncomeNotify.NotifyPlan notifyPlan, StageOrder stageOrder) {
        int upPaidgurrantyFee1=1;
        List<LoanTermNewItemFeignV2> termList = resourceMappingTool.getTermList(stageOrder.getUid(), stageOrder.getStageOrderNo());
        Optional<LoanTermNewItemFeignV2> matchingTerm = termList.stream()
                .filter(term -> term.getTermNo().equals(String.valueOf(notifyPlan.getStageNo())))
                .findFirst();
        if (matchingTerm.isPresent()) {
            upPaidgurrantyFee1 = getBnpUnpaidAmt_D(SubBnpTypeEnum.GUARANTEE_FEE_IN, matchingTerm.get());  //保1
        }
        return (notifyPlan.getLeftPrinciple() == 0 && notifyPlan.getLeftFee() == 0
                && (notifyPlan.getPrinciple() > 0 || notifyPlan.getFee() > 0
                || notifyPlan.getFeeFree() > 0 || notifyPlan.getWarrantyFee() > 0 || notifyPlan.getWarrantyFee() > 0)) && upPaidgurrantyFee1 == 0;
    }

    /**
     * 获取loancore 剩余未还担保费
     *
     * @param bnpType
     * @param term
     * @return
     */
    private Integer getBnpUnpaidAmt_D(SubBnpTypeEnum bnpType, LoanTermNewItemFeignV2 term) {
        return Optional.ofNullable(getBnp_D(bnpType.toString(), term))
                .map(LoanSubBnpNewItemFeign::getUnpaidAmt)
                .orElse(1);
    }

    /**
     * 获取loancore 原始担保费
     *
     * @param bnpType
     * @param term
     * @return
     */
    private LoanSubBnpNewItemFeign getBnp_D(String bnpType, LoanTermNewItemFeignV2 term) {
        if (term == null || CollectionUtils.isEmpty(term.getBnpList())) {
            return null;
        }
        return term.getSubBnpList().stream()
                .filter(bnp -> bnp.getBnpType().equals(bnpType))
                .findFirst()
                .orElse(null);

    }

}
