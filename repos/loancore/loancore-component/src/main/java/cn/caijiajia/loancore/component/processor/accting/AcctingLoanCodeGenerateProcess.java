package cn.caijiajia.loancore.component.processor.accting;

import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.common.type.LoanEventEnum;
import cn.caijiajia.loancore.common.type.LoanTypeEnum;
import cn.caijiajia.loancore.component.bo.loancode.LoanCodeInputBO;
import cn.caijiajia.loancore.component.processor.BaseCommonProcessor;
import cn.caijiajia.loancore.component.service.loancode.LoanCodeGenerateService;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeDO;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 计提账务码生成处理器
 * @description: AcctingLoanCodeGenerateProcess
 * @author: zfl
 * @create: 2026-01-04 14:51
 **/
@Component
public class AcctingLoanCodeGenerateProcess extends BaseCommonProcessor<AcctingIncomeContext> {

    @Override
    protected ExecuteStatus doProcess(AcctingIncomeContext context) {

        // 构建账务码输入参数
        LoanCodeGenerateService accountingCodeService = new LoanCodeGenerateService();
        LoanCodeInputBO accountingCodeInput = buildLoanCodeInputBO(context);
        // 生成账务码
        List<LoanCodeDO> loanCodeDOS = accountingCodeService.loanCode(accountingCodeInput)
                .stream()
                .peek(loanCodeDO -> loanCodeDO.setLoanType(LoanTypeEnum.NORMAL.name()))
                .collect(Collectors.toList());
        context.setLoanCodeDOS(loanCodeDOS);
        return ExecuteStatus.CONTINUE;
    }

    private LoanCodeInputBO buildLoanCodeInputBO(AcctingIncomeContext context) {
        LoanEventEnum loanEventEnum = LoanEventEnum.ACCTING;
        LoanCodeInputBO accountingCodeInput = new LoanCodeInputBO();
        accountingCodeInput.setBizSerial(context.getBizSerial());
        accountingCodeInput.setUid(context.getLoanDO().getUid());
        accountingCodeInput.setTransDate(context.getBusinessDateTime());
        accountingCodeInput.setIncomeDate(LocalDateTime.now());
        accountingCodeInput.setLoanEventEnum(loanEventEnum);
        accountingCodeInput.setLoanEventMappingConfig(context.getLoanEventMappingConfig());
        accountingCodeInput.setLoanCodeConfigMap(context.getLoanCodeConfigMap());
        // 账务事件变更明细
        accountingCodeInput.setLoanChangeBO(context.getLoanChangeBO());
        return accountingCodeInput;
    }
}
