package cn.caijiajia.loancore.component.processor.logincome;

import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.common.type.LoanEventEnum;
import cn.caijiajia.loancore.common.type.LoanTypeEnum;
import cn.caijiajia.loancore.common.util.DateUtil;
import cn.caijiajia.loancore.component.bo.loancode.LoanCodeInputBO;
import cn.caijiajia.loancore.component.processor.BaseCommonProcessor;
import cn.caijiajia.loancore.component.service.loancode.LoanCodeGenerateService;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeDO;
import cn.caijiajia.loancore.function.util.ClsCollectionUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 数禾回灌账务码生成处理器
 *
 * @author wangzhicheng
 **/
@Component
public class LoanCodeGenerateProcessor extends BaseCommonProcessor<LogIncomeContext> {
    @Override
    protected ExecuteStatus doProcess(LogIncomeContext context) {
        // 构建账务码输入参数
        LoanCodeInputBO accountingCodeInput = buildLoanCodeInputBO(context);
        LoanCodeGenerateService accountingCodeService = new LoanCodeGenerateService();
        // 生成账务码
        List<LoanCodeDO> loanCodeDOS = accountingCodeService.loanCode(accountingCodeInput)
                .stream()
                .peek(loanCodeDO -> loanCodeDO.setLoanType(LoanTypeEnum.NORMAL.name()))
                .collect(Collectors.toList());

        // 还款事件：将扣款extraInfo透传到还款TC码
        if ((LoanEventEnum.REPAY.equals(context.getLoanEventEnum()) || LoanEventEnum.REPAY_REVERSE.equals(context.getLoanEventEnum()))
                && StringUtils.isNotBlank(context.getExtraInfo())) {
            loanCodeDOS.forEach(loanCodeDO ->
                    loanCodeDO.setExtraInfo(context.getExtraInfo()));
        }

        List<LoanCodeDO> allLoanCodes = ClsCollectionUtil.addAllIfNotNull(context.getLoanCodeDOS(), loanCodeDOS);
        context.setLoanCodeDOS(allLoanCodes);
        return ExecuteStatus.CONTINUE;
    }

    private LoanCodeInputBO buildLoanCodeInputBO(LogIncomeContext context) {
        LoanCodeInputBO accountingCodeInput = new LoanCodeInputBO();
        accountingCodeInput.setBizSerial(context.getAdjustId());
        accountingCodeInput.setUid(context.getUid());
        accountingCodeInput.setTransDate(DateUtil.toLocalDateTime(context.getLoanLog().getTransDate()));
        accountingCodeInput.setIncomeDate(LocalDateTime.now());
        accountingCodeInput.setLoanEventEnum(context.getLoanEventEnum());
        accountingCodeInput.setLoanEventMappingConfig(context.getLoanEventMappingConfigMap().get(context.getLoanEventEnum()));
        accountingCodeInput.setLoanCodeConfigMap(context.getLoanCodeConfigMap());
        // 账务事件变更明细
        accountingCodeInput.setLoanChangeBO(context.getLoanChangeBO());
        return accountingCodeInput;
    }
}
