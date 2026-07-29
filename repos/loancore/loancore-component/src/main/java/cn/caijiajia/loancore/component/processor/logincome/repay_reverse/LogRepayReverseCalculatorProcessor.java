package cn.caijiajia.loancore.component.processor.logincome.repay_reverse;

import cn.caijiajia.loancore.common.dto.TermLogDTO;
import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.common.type.TermStatus;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.bo.common.LoanChangeBO;
import cn.caijiajia.loancore.component.bo.common.TermBO;
import cn.caijiajia.loancore.component.bo.loancode.LoanCodeExtraInfoBO;
import cn.caijiajia.loancore.component.mapper.LoanQueryMapper;
import cn.caijiajia.loancore.component.mapper.RepayMapperProxy;
import cn.caijiajia.loancore.component.processor.BaseCommonProcessor;
import cn.caijiajia.loancore.component.processor.logincome.LogIncomeContext;
import cn.caijiajia.loancore.component.service.loancode.LoanCodeServiceUtil;
import cn.caijiajia.loancore.component.util.LoanAmtReflectionUtil;
import cn.caijiajia.loancore.dal.dao.domain.LoanDO;
import cn.caijiajia.loancore.dal.dao.domain.TermDO;
import cn.caijiajia.loancore.dal.dao.domain.TermExtDO;
import cn.caijiajia.loancore.function.util.BigDecimalUtil;
import cn.caijiajia.loancore.function.util.ClsCollectionUtil;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 还款冲销计算处理器
 * <p>
 * 功能：处理还款冲销的核心计算逻辑
 * 1. 根据回灌数据更新LoanBo/TermBo（已还金额冲销）
 * 2. 重算出账状态：如果冲销前分期状态为结清(S/A)且冲销后出账状态为未出账(N)，
 * 则需要更新计提金额为已还利息值
 * 3. 生成还款冲销LoanChangeBO
 *
 * @author zfl
 * @date 2026-02-08
 */
@Slf4j
@Component
public class LogRepayReverseCalculatorProcessor extends BaseCommonProcessor<LogIncomeContext> {

    @Autowired
    private RepayMapperProxy repayMapperProxy;

    @Override
    protected ExecuteStatus doProcess(LogIncomeContext context) {
        List<TermLogDTO> termLogDTOS = context.getTermLog();
        LoanDO preLoanDO = context.getPreLoanDO();
        List<TermDO> preTermDOList = context.getPreTermDOList();
        List<TermExtDO> preTermExtDOList = context.getPreTermExtDOList();
        Map<String, TermExtDO> termExtDOMap = ClsCollectionUtil.toMap(preTermExtDOList, TermExtDO::getTermId);

        // 1. 构建上期分期BO列表（快照）
        List<TermBO> preTermBoList = preTermDOList.stream()
                .map(preTerm -> LoanQueryMapper.INSTANCE.convertTerm(preTerm, termExtDOMap.get(preTerm.getTermId())))
                .collect(Collectors.toList());

        // 复制上期数据作为post
        List<TermBO> postTermBoList = repayMapperProxy.copyFromTermBO(preTermBoList);
        context.setTermBoList(postTermBoList);

        LoanBO preLoanBO = LoanQueryMapper.INSTANCE.convertLoan(preLoanDO);
        LoanBO postLoanBO = LoanQueryMapper.INSTANCE.convertLoan(preLoanDO);

        Map<String, TermBO> postTermBoMap = ClsCollectionUtil.toMap(postTermBoList, TermBO::getTermId);

        // 2. 根据回灌数据更新TermBO（冲销已还金额）
        for (TermLogDTO termLogDTO : termLogDTOS) {
            TermBO postTermBo = postTermBoMap.get(termLogDTO.getTermId());
            if (postTermBo == null) {
                continue;
            }
            // 更新已还金额（冲销 = 减少已还）
            reverseRepayAmounts(postTermBo, termLogDTO);

            // 3. 重算出账状态和计提逻辑
            recalculateOutAccountAndAccting(postTermBo, termLogDTO, context.getBusinessDate());
        }

        // 4. 构建还款冲销LoanChangeBO
        LoanChangeBO loanChangeBO = LoanCodeServiceUtil.buildLoanChangeBO(
                preLoanBO, postLoanBO, preTermBoList, postTermBoList);
        context.setLoanChangeBO(loanChangeBO);
        // 5.原扣款流水号放到扩展信息里
        String incomeSerial = context.getLoanLog().getInComeserial();
        LoanCodeExtraInfoBO loanCodeExtraInfoBO = new LoanCodeExtraInfoBO();
        loanCodeExtraInfoBO.setOriBizSerial(incomeSerial);
        context.setExtraInfo(JSON.toJSONString(loanCodeExtraInfoBO));
        return ExecuteStatus.CONTINUE;
    }

    /**
     * 冲销已还金额
     * 还款冲销 = 将已还金额从post值回退到pre值（即减少已还，增加未还）
     */
    private void reverseRepayAmounts(TermBO postTermBo, TermLogDTO termLogDTO) {
        // 已还本金
        postTermBo.setPaidPrincipal(BigDecimalUtil.intValue(termLogDTO.getPostPaidPrin()));
        postTermBo.setUnpaidPrincipal(BigDecimalUtil.intValue(termLogDTO.getPostUnpaidPrin()));

        // 已还利息
        postTermBo.setPaidInterest(BigDecimalUtil.intValue(termLogDTO.getPostPaidInt()));
        postTermBo.setUnpaidInterest(BigDecimalUtil.intValue(termLogDTO.getPostUnpaidInt()));

        // 已还担保费
        postTermBo.setPaidGuaranteeFee(BigDecimalUtil.intValue(termLogDTO.getPostPaidGuaranteeFee()));
        postTermBo.setUnpaidGuaranteeFee(BigDecimalUtil.intValue(termLogDTO.getPostUnpaidGuarFee()));

        // 已还罚息
        postTermBo.setPaidPenalty(BigDecimalUtil.intValue(termLogDTO.getPostPaidPen()));
        postTermBo.setUnpaidPenalty(BigDecimalUtil.intValue(termLogDTO.getPostUnpaidPen()));

        // 已还提前结清手续费
        postTermBo.setPaidPreFee(BigDecimalUtil.intValue(termLogDTO.getPostPaidPreFee()));
        postTermBo.setUnpaidPreFee(BigDecimalUtil.intValue(termLogDTO.getPostUnpaidPreFee()));

        // 已还滞纳金
        postTermBo.setPaidLateFee(BigDecimalUtil.intValue(termLogDTO.getPostPaidLateFee()));
        postTermBo.setUnpaidLateFee(BigDecimalUtil.intValue(termLogDTO.getPostUnpaidLateFee()));
    }

    /**
     * 重算出账状态和计提逻辑
     * 规则：如果冲销前分期状态为结清状态(S/A)，且冲销后出账状态为未出账(N)，
     * 则需要更新计提金额为已还利息值
     */
    private void recalculateOutAccountAndAccting(TermBO postTermBo, TermLogDTO termLogDTO, LocalDate bizDate) {
        // 判断冲销前分期状态是否为结清状态
        TermStatus preTermStatus = TermStatus.valueOf(termLogDTO.getPreTermStatus());
        boolean preIsSettled = preTermStatus.isEnd();

        // 判断冲销后出账状态是否为未出账

        boolean postIsOutAccount = calcOutAccountStatus(postTermBo, bizDate);
        postTermBo.setOutAccount(postIsOutAccount ? Indicator.Y : Indicator.N);
        if (preIsSettled && !postIsOutAccount) {
            // 冲销前结清 + 冲销后未出账 => 更新计提金额为应还利息值
            int schdTotalInt = BigDecimalUtil.intValue(termLogDTO.getPostSchdTotalInt());
            postTermBo.setAcctingInterest(schdTotalInt);
        }
    }

    /**
     * 计算是否已出账
     *
     * @param termBO 分期
     * @return 是否已出账
     */
    private boolean calcOutAccountStatus(TermBO termBO, LocalDate bizDate) {
        return bizDate.isAfter(termBO.getPmtDueDate()) || LoanAmtReflectionUtil.totalUnpaidAmt(termBO) <= 0;
    }
}
