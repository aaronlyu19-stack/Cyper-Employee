package cn.caijiajia.loancore.component.processor.logincome.tag;

import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.common.type.LoanEventEnum;
import cn.caijiajia.loancore.common.type.LoanTypeEnum;
import cn.caijiajia.loancore.common.util.DateUtil;
import cn.caijiajia.loancore.component.bo.loancode.LoanCodeInputBO;
import cn.caijiajia.loancore.component.bo.loancode.LoanEventMappingConfig;
import cn.caijiajia.loancore.component.processor.BaseCommonProcessor;
import cn.caijiajia.loancore.component.processor.logincome.LogIncomeContext;
import cn.caijiajia.loancore.component.service.loancode.LoanCodeGenerateService;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeDO;
import cn.caijiajia.loancore.function.util.ClsCollectionUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 打标回灌 - TC码生成处理器
 * <p>
 * 基于LoanChangeBO（含标签变更）生成打标事件的账务码
 *
 * @author zfl
 * @date 2026-02-10
 */
@Slf4j
@Component
public class TagLoanCodeGenerateProcessor extends BaseCommonProcessor<LogIncomeContext> {

    @Override
    protected ExecuteStatus doProcess(LogIncomeContext context) {
        LoanCodeInputBO inputBO = buildLoanCodeInputBO(context);
        LoanCodeGenerateService loanCodeGenerateService = new LoanCodeGenerateService();

        List<LoanCodeDO> loanCodeDOS = loanCodeGenerateService.loanCode(inputBO)
                .stream()
                .peek(loanCodeDO -> loanCodeDO.setLoanType(LoanTypeEnum.NORMAL.name()))
                .collect(Collectors.toList());

        List<LoanCodeDO> allLoanCodes = ClsCollectionUtil.addAllIfNotNull(
                context.getLoanCodeDOS(), loanCodeDOS);
        context.setLoanCodeDOS(allLoanCodes);
        return ExecuteStatus.CONTINUE;
    }

    private LoanCodeInputBO buildLoanCodeInputBO(LogIncomeContext context) {
        Map<LoanEventEnum, LoanEventMappingConfig> mappingConfigMap =
                context.getLoanEventMappingConfigMap();
        LoanEventMappingConfig mappingConfig = mappingConfigMap.get(LoanEventEnum.TAG);

        return LoanCodeInputBO.builder()
                .bizSerial(context.getAdjustId())
                .uid(context.getUid())
                .transDate(DateUtil.toLocalDateTime(context.getLoanLog().getTransDate()))
                .incomeDate(LocalDateTime.now())
                .loanEventEnum(LoanEventEnum.TAG)
                .loanChangeBO(context.getLoanChangeBO())
                .loanCodeConfigMap(context.getLoanCodeConfigMap())
                .loanEventMappingConfig(mappingConfig)
                .build();
    }
}
