package cn.caijiajia.loancore.component.processor.adapter.repay;

import cn.caijiajia.loancore.common.type.RepaySceneEnum;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.bo.common.TermBO;
import cn.caijiajia.loancore.component.bo.repay.*;
import cn.caijiajia.loancore.component.service.repay.income.IPackageRepayIncomeService;
import cn.caijiajia.loancore.component.service.repay.income.RepayIncomeFactory;
import cn.caijiajia.loancore.component.service.repay.trial.RepayIncomeImplType;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/9/24 4:06 PM
 */
@Component
@Slf4j
public class RepayIncomeAdapter {

    @Autowired
    private RepayIncomeFactory repayIncomeFactory;

    /**
     * 应结金额计算-资金账件入账
     *
     * @param repayIncomeByDeductBO 金额入账业务对象
     */
    public void schdActualIncome(RepayIncomeByDeductBO repayIncomeByDeductBO) {
        RepayDeductBO deductBO = repayIncomeByDeductBO.getDeductBO();
        int repayAmount = deductBO.getDeductAmount();
        //优先处理还款回灌 根据回灌金额入账 扣款还款金额
        List<RepayLoanBO> repayRechargeLoanBOList = repayIncomeByDeductBO.getRepayRechargeLoanBOList();
        if(CollectionUtils.isNotEmpty(repayRechargeLoanBOList)) {
            PackageRepayIncomeBO rechargeIncomeBO = buildMultipleRepayIncome(repayIncomeByDeductBO.getLoanMap(),
                    repayIncomeByDeductBO.getTermsMap(), repayIncomeByDeductBO.getRepayConfigMap(), repayRechargeLoanBOList, repayAmount);
            IPackageRepayIncomeService rechargeService = repayIncomeFactory.getRepayIncomeService(RepayIncomeImplType.RECHARGE_SCHD_ACTUAL);
            repayAmount = rechargeService.repayIncome(rechargeIncomeBO);
        }
        if (repayAmount <= 0) {
            return;
        }
        throw new UnsupportedOperationException("应结入账暂不支持非回灌模式");
    }

    /**
     * 基于扣款单执行入账逻辑,直接更新termBO
     *
     * @param repayIncomeByDeductBO 金额入账业务对象
     * @return 剩余金额
     */
    public int incomeByDeduct(RepayIncomeByDeductBO repayIncomeByDeductBO) {
        RepayDeductBO deductBO = repayIncomeByDeductBO.getDeductBO();
        int repayAmount = deductBO.getLeftDeductAmount();

        //优先处理还款回灌 根据回灌金额入账 扣款还款金额
        List<RepayLoanBO> repayRechargeLoanBOList = repayIncomeByDeductBO.getRepayRechargeLoanBOList();
        if(CollectionUtils.isNotEmpty(repayRechargeLoanBOList)) {
            PackageRepayIncomeBO rechargeIncomeBO = buildMultipleRepayIncome(repayIncomeByDeductBO.getLoanMap(),
                    repayIncomeByDeductBO.getTermsMap(), repayIncomeByDeductBO.getRepayConfigMap(), repayRechargeLoanBOList, repayAmount);
            IPackageRepayIncomeService rechargeService = repayIncomeFactory.getRepayIncomeService(RepayIncomeImplType.RECHARGE);
            repayAmount = rechargeService.repayIncome(rechargeIncomeBO);
        }
        if (repayAmount <= 0) {
            return repayAmount;
        }

        // 原始分期对象，按termId分组
        for (RepaySceneEnum sceneEnum : RepaySceneEnum.repaySceneSortList) {
            if (!repayIncomeByDeductBO.getRepaySceneEnumListMap().containsKey(sceneEnum)) {
                continue;
            }
            List<RepayLoanBO> repayLoanBOS = repayIncomeByDeductBO.getRepaySceneEnumListMap().get(sceneEnum);
            PackageRepayIncomeBO incomeBO = buildMultipleRepayIncome(repayIncomeByDeductBO.getLoanMap(),
                    repayIncomeByDeductBO.getTermsMap(), repayIncomeByDeductBO.getRepayConfigMap(), repayLoanBOS, repayAmount);
            IPackageRepayIncomeService packageIncomeService = repayIncomeFactory.getRepayIncomeService(getRepayIncomeType(sceneEnum));
            repayAmount = packageIncomeService.repayIncome(incomeBO);
            if (repayAmount <= 0) {
                break;
            }
        }
        if (repayAmount > 0) {// TODO 入账场景加监控？
            log.info("入账后，扣款单剩余金额，deductSerial:{},leftRepayAmount:{}", deductBO.getDeductBizSerialNo(), repayAmount);
        }
        return repayAmount;
    }

    private PackageRepayIncomeBO buildMultipleRepayIncome(Map<String, LoanBO> origLoanMap, Map<String, List<TermBO>> origTermsMap,
                                                          Map<String, RepayConfig> repayConfigMap,
                                                          List<RepayLoanBO> repayLoanBOS, int leftRepayAmount) {
        PackageRepayIncomeBO packageRepayIncomeBO = new PackageRepayIncomeBO();
        packageRepayIncomeBO.setLeftRepayAmt(leftRepayAmount);
        packageRepayIncomeBO.setRepayIncomeRuleMap(repayConfigMap);
        packageRepayIncomeBO.setRepayLoanBOList(repayLoanBOS);
        packageRepayIncomeBO.setLoanMap(origLoanMap);
        packageRepayIncomeBO.setTermMap(origTermsMap);
        return packageRepayIncomeBO;
    }

    private RepayIncomeImplType getRepayIncomeType(RepaySceneEnum sceneEnum) {
        if (RepaySceneEnum.extraIncomeSceneList.contains(sceneEnum)) {
            return RepayIncomeImplType.valueOf(sceneEnum.name());
        }
        return RepayIncomeImplType.NORMAL;
    }

}
