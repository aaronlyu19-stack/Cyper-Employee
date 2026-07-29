package cn.caijiajia.loancore.component.processor.logincome.adjust;

import cn.caijiajia.loancore.common.dto.TermLogDTO;
import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.bo.common.LoanChangeBO;
import cn.caijiajia.loancore.component.bo.common.TermBO;
import cn.caijiajia.loancore.component.mapper.LoanQueryMapper;
import cn.caijiajia.loancore.component.mapper.RepayMapperProxy;
import cn.caijiajia.loancore.component.processor.BaseCommonProcessor;
import cn.caijiajia.loancore.component.processor.logincome.LogIncomeContext;
import cn.caijiajia.loancore.component.service.loancode.LoanCodeServiceUtil;
import cn.caijiajia.loancore.dal.dao.domain.LoanDO;
import cn.caijiajia.loancore.dal.dao.domain.TermDO;
import cn.caijiajia.loancore.dal.dao.domain.TermExtDO;
import cn.caijiajia.loancore.function.util.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @description: AdjustCalculatorProcessor
 * @author: zfl
 * @create: 2026-01-14 09:47
 **/
@Component
public class LogAdjustCalculatorProcessor extends BaseCommonProcessor<LogIncomeContext> {

    @Autowired
    private RepayMapperProxy repayMapperProxy;

    @Override
    protected ExecuteStatus doProcess(LogIncomeContext context) {
        List<TermLogDTO> termLogDTOS = context.getTermLog();
        LoanDO preLoanDO = context.getPreLoanDO();
        List<TermDO> preTermDOList = context.getPreTermDOList();
        List<TermExtDO> preTermExtDOList = context.getPreTermExtDOList();
        Map<String, TermExtDO> termExtDOMap = ClsCollectionUtil.toMap(preTermExtDOList, TermExtDO::getTermId);

        // 构建上期分期BO列表（快照）
        List<TermBO> preTermBoList = preTermDOList.stream()
                .map(preTerm -> LoanQueryMapper.INSTANCE.convertTerm(preTerm, termExtDOMap.get(preTerm.getTermId())))
                .collect(Collectors.toList());

        // 复制上期数据
        List<TermBO> postTermBoList = repayMapperProxy.copyFromTermBO(preTermBoList);
        context.setTermBoList(postTermBoList);

        Map<String, TermBO> termBoMap = ClsCollectionUtil.toMap(postTermBoList, TermBO::getTermId);

        // 对每个分期进行调整
        termLogDTOS.forEach(termLogDTO -> {
            TermBO postTermBo = termBoMap.get(termLogDTO.getTermId());
            if (postTermBo == null) {
                return;
            }
            // 更新调账金额
            int postAdjInt = BigDecimalUtil.intValue(termLogDTO.getPostAdjInt());
            adjust(termLogDTO, postTermBo, postAdjInt);
            // 更新返现金额
            postTermBo.setRebateInterest(DigitalUtils.plus(termLogDTO.getPostSchdTotalRebateInt(),IntegerUtil.null2Zero(termLogDTO.getSchdTotalRebateIntAdj())));
            postTermBo.setRebateGuaranteeFee(DigitalUtils.plus(termLogDTO.getPostSchdTotalRebateGuarFee(),IntegerUtil.null2Zero(termLogDTO.getSchdTotalRebateGuarFeeAdj())));

            // 获取利息调整金额
            int adjIntAdjust = BigDecimalUtil.intValue(termLogDTO.getAdjIntAdjust());
            acctingAdjustCalculator(postTermBo, adjIntAdjust);
        });

        LoanBO loanBO = LoanQueryMapper.INSTANCE.convertLoan(preLoanDO);
        // 构建LoanChangeBO
        LoanChangeBO loanChangeBO = LoanCodeServiceUtil.buildLoanChangeBO(loanBO, loanBO, preTermBoList, postTermBoList);
        context.setLoanChangeBO(loanChangeBO);
        return ExecuteStatus.CONTINUE;
    }

    private static void adjust(TermLogDTO termLogDTO, TermBO postTermBo, int postAdjInt) {
        // 本金调整
        postTermBo.setAdjustPrincipal(BigDecimalUtil.intValue(termLogDTO.getPostAdjPrin()));
        postTermBo.setPrincipal(IntegerUtil.minus(postTermBo.getPrincipal(),
                BigDecimalUtil.intValue(termLogDTO.getAdjPrinAdjust())));
        postTermBo.setUnpaidPrincipal(IntegerUtil.minus(postTermBo.getUnpaidPrincipal(),
                BigDecimalUtil.intValue(termLogDTO.getAdjPrinAdjust())));

        // 利息调整
        postTermBo.setAdjustInterest(postAdjInt);
        postTermBo.setInterest(IntegerUtil.minus(postTermBo.getInterest(),
                BigDecimalUtil.intValue(termLogDTO.getAdjIntAdjust())));
        postTermBo.setUnpaidInterest(IntegerUtil.minus(postTermBo.getUnpaidInterest(),
                BigDecimalUtil.intValue(termLogDTO.getAdjIntAdjust())));

        // 担保费调整
        postTermBo.setAdjustGuaranteeFee(BigDecimalUtil.intValue(termLogDTO.getPostAdjGuarFee()));
        postTermBo.setGuaranteeFee(IntegerUtil.minus(postTermBo.getGuaranteeFee(),
                BigDecimalUtil.intValue(termLogDTO.getAdjGuarFeeAdjust())));
        postTermBo.setUnpaidGuaranteeFee(IntegerUtil.minus(postTermBo.getUnpaidGuaranteeFee(),
                BigDecimalUtil.intValue(termLogDTO.getAdjGuarFeeAdjust())));

        // 罚息调整
        postTermBo.setAdjustPenalty(BigDecimalUtil.intValue(termLogDTO.getPostAdjPen()));
        postTermBo.setPenalty(IntegerUtil.minus(postTermBo.getPenalty(),
                BigDecimalUtil.intValue(termLogDTO.getAdjPenAdjust())));
        postTermBo.setUnpaidPenalty(IntegerUtil.minus(postTermBo.getUnpaidPenalty(),
                BigDecimalUtil.intValue(termLogDTO.getAdjPenAdjust())));

        // 提前结清手续费调整
        postTermBo.setAdjustPreFee(BigDecimalUtil.intValue(termLogDTO.getPostAdjPreFee()));
        postTermBo.setPreFee(IntegerUtil.minus(postTermBo.getPreFee(),
                BigDecimalUtil.intValue(termLogDTO.getAdjPreFeeAdjust())));
        postTermBo.setUnpaidPreFee(IntegerUtil.minus(postTermBo.getUnpaidPreFee(),
                BigDecimalUtil.intValue(termLogDTO.getAdjPreFeeAdjust())));

        // 违约金调整
        postTermBo.setAdjustLateFee(BigDecimalUtil.intValue(termLogDTO.getPostAdjLateFee()));
        postTermBo.setLateFee(IntegerUtil.minus(postTermBo.getLateFee(),
                BigDecimalUtil.intValue(termLogDTO.getAdjLateFeeAdjust())));
        postTermBo.setUnpaidLateFee(IntegerUtil.minus(postTermBo.getUnpaidLateFee(),
                BigDecimalUtil.intValue(termLogDTO.getAdjLateFeeAdjust())));
    }

    /**
     * 计提调账
     *
     * @param postTermBo   待调整对象
     * @param adjIntAdjust 利息调整金额
     */
    public void acctingAdjustCalculator(TermBO postTermBo, int adjIntAdjust) {
        // 出账后计提金额不在调整 利息调账金额=0，不调账
        if (postTermBo.getOutAccount() == Indicator.Y || adjIntAdjust == 0) {
            return;
        }
        // 获取未计提金额
        Integer unAcctingInterest = postTermBo.getUnAcctingInterest();
        // 获取计提金额
        Integer acctingInterest = postTermBo.getAcctingInterest();
        // 如果是调减 即adjIntAdjust>0,优先调整未计提金额， 未计提不足时调整已计提利息，如果已计提利息也不足，则报错
        if (adjIntAdjust > 0) {
            // 调减逻辑：优先调整未计提金额
            if (IntegerUtil.minus(unAcctingInterest, adjIntAdjust) >= 0) {
                // 未计提金额充足，直接调整未计提
                postTermBo.setAdjUnAcctingInt(IntegerUtil.sum(postTermBo.getAdjUnAcctingInt(), adjIntAdjust));
            } else {
                // 未计提不足，需要调整已计提
                int remainingAdjust = IntegerUtil.minus(adjIntAdjust, unAcctingInterest);
                postTermBo.setAdjUnAcctingInt(IntegerUtil.sum(postTermBo.getAdjUnAcctingInt(),unAcctingInterest));
                ExceptionUtils.checkArgument(acctingInterest >= remainingAdjust,
                        String.format("调减已计提金额不足,调账金额不合规,已计提待调整金额:%s,已计提金额:%s", remainingAdjust, acctingInterest));
                postTermBo.setAdjAcctingInt(IntegerUtil.sum(postTermBo.getAdjAcctingInt(), remainingAdjust));
            }
        }
        // 如果是调增即adjIntAdjust<0,优先调整已计提，如果已计提调整不足时，调整未计提调整
        else {
            // 调增逻辑：优先调整已计提
            int adjustAmount = -adjIntAdjust; // 转为正数处理
            if (IntegerUtil.minus(postTermBo.getAdjAcctingInt(), adjustAmount) >= 0) {
                // 已计提调整充足
                postTermBo.setAdjAcctingInt(IntegerUtil.minus(postTermBo.getAdjAcctingInt(), adjustAmount));
            } else {
                // 已计提不足，调整未计提
                int remainingAdjust = IntegerUtil.minus(adjustAmount, postTermBo.getAdjAcctingInt());
                ExceptionUtils.checkArgument(IntegerUtil.minus(postTermBo.getAdjUnAcctingInt(), remainingAdjust) >= 0,
                        String.format("调增未已计提调整金额不足,调账金额不合规,未计提待调整金额:%s,未计提调整金额:%s", remainingAdjust, acctingInterest));
                postTermBo.setAdjAcctingInt(0);
                postTermBo.setAdjUnAcctingInt(IntegerUtil.minus(postTermBo.getAdjUnAcctingInt(), remainingAdjust));
            }
        }
    }
}
