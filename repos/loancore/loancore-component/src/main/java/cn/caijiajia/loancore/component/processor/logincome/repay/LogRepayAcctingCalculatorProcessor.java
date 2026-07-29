package cn.caijiajia.loancore.component.processor.logincome.repay;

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
import cn.caijiajia.loancore.component.service.cutday.AcctingService;
import cn.caijiajia.loancore.component.service.loancode.LoanCodeServiceUtil;
import cn.caijiajia.loancore.dal.dao.domain.LoanDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanExtDO;
import cn.caijiajia.loancore.dal.dao.domain.TermDO;
import cn.caijiajia.loancore.dal.dao.domain.TermExtDO;
import cn.caijiajia.loancore.function.util.BigDecimalUtil;
import cn.caijiajia.loancore.function.util.ClsCollectionUtil;
import cn.caijiajia.loancore.function.util.IntegerUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 还款补计提计算
 *
 * @description: LogRepayAcctingCalculatorProcessor
 * @author: zfl
 * @create: 2026-01-18 17:42
 **/
@Component
public class LogRepayAcctingCalculatorProcessor extends BaseCommonProcessor<LogIncomeContext> {

    @Autowired
    private AcctingService acctingService;
    @Autowired
    private RepayMapperProxy repayMapperProxy;

    @Override
    protected ExecuteStatus doProcess(LogIncomeContext context) {
        LoanDO preLoanDO = context.getPreLoanDO();
        List<TermLogDTO> termLogDTOS = context.getTermLog();
        List<TermDO> preTermDOList = context.getPreTermDOList();
        List<TermExtDO> preTermExtDOList = context.getPreTermExtDOList();
        LoanBO preLoanBO = LoanQueryMapper.INSTANCE.convertLoan(preLoanDO);
        LoanBO postLoanBO = LoanQueryMapper.INSTANCE.convertLoan(preLoanDO);

        Map<String, TermExtDO> termExtDOMap = ClsCollectionUtil.toMap(preTermExtDOList, TermExtDO::getTermId);

        // 构建上期分期BO列表（快照）
        List<TermBO> preTermBoList = CollectionUtils.isEmpty(context.getTermBoList()) ? preTermDOList.stream()
                .map(preTerm -> LoanQueryMapper.INSTANCE.convertTerm(preTerm, termExtDOMap.get(preTerm.getTermId())))
                .collect(Collectors.toList()) : context.getTermBoList();
        // 复制上期数据
        List<TermBO> postTermBoList = repayMapperProxy.copyFromTermBO(preTermBoList);
        context.setTermBoList(postTermBoList);
        // 获取当期
        TermDO thisTerm = acctingService.getThisTerm(preTermDOList, context.getBusinessDate());
        Map<Integer, TermBO> preTermBOMap = ClsCollectionUtil.toMap(preTermBoList, TermBO::getTermNo);
        Map<Integer, TermBO> postTermBoMap = ClsCollectionUtil.toMap(postTermBoList, TermBO::getTermNo);
        // 对每个分期进行调整
        termLogDTOS.forEach(
                termLogDTO -> {
                    TermBO postTermBo = postTermBoMap.get(termLogDTO.getTermNo());
                    // 更新还款金额
                    int postPaidInt = BigDecimalUtil.intValue(termLogDTO.getPostPaidInt());
                    repayAcctingCalculator(context.getLoanExtDO(),preTermBOMap.get(postTermBo.getTermNo()), postTermBo,
                            thisTerm, postPaidInt, Objects.equals(termLogDTO.getPostUnpaidInt(), BigDecimal.ZERO));
                }
        );
        // 构建LoanChangeBO
        LoanChangeBO loanChangeBO = LoanCodeServiceUtil.buildLoanChangeBO(preLoanBO, postLoanBO, preTermBoList, postTermBoList);
        context.setLoanChangeBO(loanChangeBO);
        return ExecuteStatus.CONTINUE;
    }

    /**
     * 还款计提计算
     *
     * @param preLoanExtDO 上期扩展信息
     * @param postTermBo   分期计划
     * @param thisTerm     当期
     * @param postPaidInt  本期总还款利息
     * @param payoffFlag   是否结清标识
     */
    public void repayAcctingCalculator(LoanExtDO preLoanExtDO, TermBO preTermBO,
                                       TermBO postTermBo, TermDO thisTerm, int postPaidInt,
                                       boolean payoffFlag) {
        // 已出账后计提不计算
        if (preTermBO.getOutAccount() == Indicator.Y) {
            return;
        }
        // 如果计提利息小于还款利息，则补计提
        if (IntegerUtil.minus(postPaidInt, postTermBo.getAcctingInterest()) > 0) {
            int changeAcctingAmt = IntegerUtil.minus(postPaidInt, postTermBo.getAcctingInterest());
            postTermBo.setAcctingInterest(IntegerUtil.sum(postTermBo.getAcctingInterest(), changeAcctingAmt));
            postTermBo.setUnAcctingInterest(IntegerUtil.minus(postTermBo.getUnAcctingInterest(), changeAcctingAmt));
        }
        // 如果是当期还款切当期结清，息差清0
        if (thisTerm != null && Objects.equals(thisTerm.getTermNo(), postTermBo.getTermNo())
                && payoffFlag && preLoanExtDO.getExtension() != null) {
            preLoanExtDO.getExtension().setAcctingAccuracyAmt(BigDecimal.ZERO);
        }
    }
}
