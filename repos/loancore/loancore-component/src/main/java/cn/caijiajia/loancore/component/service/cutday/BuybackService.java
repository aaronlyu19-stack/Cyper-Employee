package cn.caijiajia.loancore.component.service.cutday;

import cn.caijiajia.loancore.common.req.DeductInfo;
import cn.caijiajia.loancore.common.resp.RepayTrialResp;
import cn.caijiajia.loancore.common.type.*;
import cn.caijiajia.loancore.common.util.SimpleUUIDUtils;
import cn.caijiajia.loancore.component.bo.buyback.BuybackIncomeBO;
import cn.caijiajia.loancore.component.bo.cutday.BuybackBO;
import cn.caijiajia.loancore.component.bo.cutday.BuybackConfig;
import cn.caijiajia.loancore.component.bo.repay.DeductBO;
import cn.caijiajia.loancore.component.bo.repay.RepayBO;
import cn.caijiajia.loancore.component.bo.repay.RepayLoanBO;
import cn.caijiajia.loancore.component.bo.repay.RepayTermBO;
import cn.caijiajia.loancore.component.mapper.RepayMapper;
import cn.caijiajia.loancore.component.processor.repay.context.RepayIncomeContextV2;
import cn.caijiajia.loancore.component.service.deduct.DeductService;
import cn.caijiajia.loancore.component.service.repay.RepayService;
import cn.caijiajia.loancore.dal.dao.domain.TermDO;
import cn.caijiajia.loancore.function.util.LocalDateUtil;
import com.google.common.collect.Lists;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 回购业务处理类
 */
@Component
@Setter
public class BuybackService {

    @Autowired
    private RepayService repayService;
    @Autowired
    private DeductService deductService;
    @Autowired
    private CompensateService compensateService;

    /**
     * 回购处理
     * @param buybackBO 回购参数
     */
    public void buyback(BuybackIncomeBO buybackBO) {
        // 待回购分期
        List<TermDO> buybackTermDOS = buybackBO.getTermDOList().stream()
                .filter(buybackTerm -> BuybackStatus.P == buybackTerm.getBuyback() && !buybackTerm.getTermStatus().isEnd())
                .filter(termDO -> Indicator.isFalse(termDO.getPayFlag()))
                .collect(Collectors.toList());
        if (buybackTermDOS.isEmpty()) {
            return;
        }
        String serialNo = SimpleUUIDUtils.generator();
        // 回购试算
        RepayBO repayTrialBO = buildRepayTrialBO(buybackBO, buybackTermDOS);
        RepayTrialResp repayTrialResp = repayService.repayTrial(repayTrialBO);
        int unpaidAmt = repayTrialResp.getRepayAmount();
        DeductInfo deductInfo = buildBuybackDeductInfo(buybackBO, serialNo, unpaidAmt);
        // 回购扣款
        deductService.deductIncome(buildDeductBO(buybackBO, deductInfo));
        // 回购入账
        RepayIncomeContextV2 contextV2 = repayService.commonRepayIncome(buildRepayBO(buybackBO, deductInfo, serialNo, repayTrialResp));
        // 回购消息
        compensateService.compensateMessage(serialNo, buybackBO.getLoanDO(), contextV2.getRepayIncomeLoanMap());
    }

    private RepayBO buildRepayTrialBO(BuybackIncomeBO buybackBO, List<TermDO> buybackTermDOS) {
        RepayBO repayBO = new RepayBO();
        repayBO.setTrial(Indicator.Y);
        repayBO.setUid(buybackBO.getLoanDO().getUid());
        repayBO.setRepayDay(buybackBO.getBizDate());
        repayBO.setInputAmount(Indicator.N);
        repayBO.setDeductType(DeductType.BUYBACK_REPAY);
        repayBO.setRepayLoanList(Lists.newArrayList(buildRepayLoanBO(buybackBO, buybackTermDOS)));
        return repayBO;
    }

    private static DeductBO buildDeductBO(BuybackIncomeBO buybackBO, DeductInfo deductInfo) {
        return new DeductBO()
                .setUid(buybackBO.getLoanDO().getUid())
                .setBuybackDeduct(Indicator.Y)
                .setLoanDO(buybackBO.getLoanDO())
                .setLoanCodeConfigMap(buybackBO.getLoanCodeConfigMap())
                .setDeductInfoList(Lists.newArrayList(deductInfo));
    }

    private DeductInfo buildBuybackDeductInfo(BuybackIncomeBO buybackBO, String serialNo, int unpaidAmt) {
        DeductInfo deductInfo = new DeductInfo();
        deductInfo.setDeductSuccessTime(LocalDateUtil.toDate(LocalDateUtil.nowWithTargetDate(buybackBO.getBizDate())));
        deductInfo.setDeductChannel(buybackBO.getLoanDO().getGuarPartnerCd());
        deductInfo.setDeductAmount(unpaidAmt);
        deductInfo.setDeductBizSerialNo(serialNo);
        deductInfo.setDeductWayEnum(DeductWayEnum.BUYBACK_DEDUCT);
        deductInfo.setOrder(1);
        return deductInfo;
    }

    private RepayBO buildRepayBO(BuybackIncomeBO buybackBO, DeductInfo deductInfo, String serialNo, RepayTrialResp repayTrialResp) {
        RepayBO repayBO = new RepayBO();
        repayBO.setLoanEventEnum(LoanEventEnum.BUYBACK);
        repayBO.setTrial(Indicator.N);
        repayBO.setInterfaceType(RepayBO.RepayInterfaceType.INCOME);
        repayBO.setRepaySerialNo(serialNo);
        repayBO.setUid(buybackBO.getLoanDO().getUid());
        repayBO.setRepayDay(buybackBO.getBizDate());
        repayBO.setInputAmount(Indicator.Y);
        repayBO.setDeductType(DeductType.BUYBACK_REPAY);
        repayBO.setRepayAmount(repayTrialResp.getRepayAmount());
        repayBO.setRepayDeductList(Lists.newArrayList(RepayMapper.INSTANCE.convertRepayDeduct(deductInfo)));
        repayBO.setRepayLoanList(buildRepayLoanBO(repayTrialResp));
        return repayBO;
    }

    private RepayLoanBO buildRepayLoanBO(BuybackIncomeBO buybackBO, List<TermDO> buybackTermDOS) {
        RepayLoanBO repayLoanBO = new RepayLoanBO();
        repayLoanBO.setBillNo(buybackBO.getLoanDO().getBillNo());
        List<RepayTermBO> repayTermList = buybackTermDOS.stream().map(termDO -> {
            RepayTermBO repayTermBO = new RepayTermBO();
            repayTermBO.setTermNo(termDO.getTermNo());
            repayTermBO.setTermId(termDO.getTermId());
            return repayTermBO;
        }).collect(Collectors.toList());
        repayLoanBO.setRepayTermList(repayTermList);
        return repayLoanBO;
    }

    private List<RepayLoanBO> buildRepayLoanBO(RepayTrialResp repayTrialResp) {
        return repayTrialResp.getRepayTrialLoanList().stream().map(repayTrialLoan -> {
            RepayLoanBO repayLoanBO = new RepayLoanBO();
            repayLoanBO.setBillNo(repayTrialLoan.getBillNo());
            List<RepayTermBO> repayTermList = repayTrialLoan.getRepayTrialTermList().stream().map(trialTermBO -> {
                RepayTermBO repayTermBO = new RepayTermBO();
                repayTermBO.setRepaySceneEnum(RepaySceneEnum.valueOf(trialTermBO.getRepayScene()));
                repayTermBO.setTermNo(trialTermBO.getTermNo());
                repayTermBO.setTermId(trialTermBO.getTermId());
                return repayTermBO;
            }).collect(Collectors.toList());
            repayLoanBO.setRepayTermList(repayTermList);
            return repayLoanBO;
        }).collect(Collectors.toList());
    }

    /**
     * 回购预处理，待回购数据打标
     * @param buybackBO buybackBO
     */
    public void prepareBuyback(BuybackBO buybackBO) {
        BuybackConfig buybackConfig = buybackBO.getBuybackConfig();
        if (buybackConfig == null || Indicator.isFalse(buybackConfig.getSupportBuyback())) {
            return;
        }
        if (buybackBO.getLoanDO().getOverdueDays() < buybackConfig.getBuybackDays()) {
            return;
        }
        // 待回购数据打标
        buybackBO.getTermDOList().stream()
                .filter(termDO -> !termDO.getTermStatus().isEnd())
                .filter(termDO -> Indicator.isFalse(termDO.getPayFlag()))
                .forEach(termDO -> termDO.setBuyback(BuybackStatus.P));
    }
}
